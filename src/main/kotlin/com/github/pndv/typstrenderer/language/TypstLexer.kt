package com.github.pndv.typstrenderer.language

import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType

/**
 * Lightweight lexer for Typst files.
 *
 * Real tokenisation and syntax analysis is done by the tinymist LSP server. This lexer recognises
 * only what the IDE needs on its own side:
 *
 * - **Comments** — `// ...` line comments and nested `/* ... */` block comments, emitted as
 *   [TypstTokenTypes.LINE_COMMENT] / [TypstTokenTypes.BLOCK_COMMENT] so that the TODO index and
 *   TODO highlighting can find them. A block comment that is never closed is emitted as
 *   [TypstTokenTypes.UNCLOSED_BLOCK_COMMENT] and runs to the end of the buffer.
 * - **Things that look like comments but are not** — raw spans/blocks in backticks, string
 *   literals, `http://` / `https://` links, and backslash escapes are emitted as whole tokens so a
 *   `//` inside them never starts a comment.
 * - **Everything else** is [TypstTokenTypes.CONTENT]: a run of word characters (letters, digits,
 *   underscore) or a run of whitespace forms one token, and every other character stands alone.
 *   This gives the editor fine-grained boundaries for the LSP semantic-token overlay.
 *
 * The lexer does not track markup/code/math modes, so string literals are recognised by a
 * heuristic: a `"` only opens a string when its closing `"` is on the same line. An unpaired quote
 * in prose therefore stays a single character instead of swallowing the rest of the file.
 *
 * Known limitations of that heuristic, accepted because TODOs are rarely written inside quotes and
 * the only effect is on the TODO list and its highlighting:
 *
 * - **Missed TODO** — a `//` between two quotes on one line of markup is read as part of a string,
 *   although Typst treats it as a comment: `He said "use this // todo: verify" yesterday.`
 * - **False TODO** — Typst strings may span lines, but the opening quote of such a string has no
 *   partner on its own line, so a `//` on a later line is read as a comment:
 *   ```
 *   #let note = "first line
 *   // todo: inside the string"
 *   ```
 *
 * Removing them would require tracking Typst's markup, code and maths modes.
 *
 * Every construct is a single token, so the lexer is stateless at token boundaries ([getState]
 * is always `0`) and the editor can restart it from any token start.
 */
class TypstLexer : LexerBase() {

    private var buffer: CharSequence = ""
    private var endOffset: Int = 0
    private var tokenStart: Int = 0
    private var tokenEnd: Int = 0
    private var tokenType: IElementType? = null

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.endOffset = endOffset
        this.tokenStart = startOffset
        locateToken()
    }

    override fun getState(): Int = 0

    override fun getTokenType(): IElementType? = tokenType

    override fun getTokenStart(): Int = tokenStart

    override fun getTokenEnd(): Int = tokenEnd

    override fun advance() {
        tokenStart = tokenEnd
        locateToken()
    }

    override fun getBufferSequence(): CharSequence = buffer

    override fun getBufferEnd(): Int = endOffset

    /** Sets [tokenEnd] and [tokenType] for the token that starts at [tokenStart]. */
    private fun locateToken() {
        val from = tokenStart
        if (from >= endOffset) {
            tokenEnd = endOffset
            tokenType = null
            return
        }

        val ch = buffer[from]
        val next = if (from + 1 < endOffset) buffer[from + 1] else NO_CHAR

        when {
            ch == '/' && next == '/' -> emit(lineCommentEnd(from), TypstTokenTypes.LINE_COMMENT)
            ch == '/' && next == '*' -> {
                val end = blockCommentEnd(from)
                if (end > 0) emit(end, TypstTokenTypes.BLOCK_COMMENT)
                else emit(endOffset, TypstTokenTypes.UNCLOSED_BLOCK_COMMENT)
            }
            ch == '`' -> emit(rawEnd(from), TypstTokenTypes.RAW)
            ch == '"' -> {
                val end = stringEnd(from)
                if (end > 0) emit(end, TypstTokenTypes.STRING) else emit(from + 1, TypstTokenTypes.CONTENT)
            }
            // An escape such as `\/` or `` \` `` is one token, so the escaped character can never
            // open a comment or a raw span.
            ch == '\\' && next != NO_CHAR && !next.isWhitespace() ->
                emit(from + 1 + Character.charCount(Character.codePointAt(buffer, from + 1)), TypstTokenTypes.CONTENT)
            ch.isLetterOrDigit() || ch == '_' -> {
                val wordEnd = runEnd(from) { it.isLetterOrDigit() || it == '_' }
                emit(linkEnd(from, wordEnd) ?: wordEnd, TypstTokenTypes.CONTENT)
            }
            ch.isWhitespace() -> emit(runEnd(from) { it.isWhitespace() }, TypstTokenTypes.CONTENT)
            else -> emit(from + 1, TypstTokenTypes.CONTENT)
        }
    }

    private fun emit(end: Int, type: IElementType) {
        tokenEnd = end
        tokenType = type
    }

    private inline fun runEnd(from: Int, predicate: (Char) -> Boolean): Int {
        var i = from + 1
        while (i < endOffset && predicate(buffer[i])) i++
        return i
    }

    /** A line comment runs up to, but not including, the line break. */
    private fun lineCommentEnd(from: Int): Int {
        var i = from + 2
        while (i < endOffset && buffer[i] != '\n' && buffer[i] != '\r') i++
        return i
    }

    /**
     * Returns the end of a block comment opening at [from], or `-1` when it is never closed (an
     * unclosed one runs to the end of the buffer). Block comments nest in Typst.
     */
    private fun blockCommentEnd(from: Int): Int {
        var depth = 1
        var i = from + 2
        while (i < endOffset) {
            val c = buffer[i]
            val n = if (i + 1 < endOffset) buffer[i + 1] else NO_CHAR
            when {
                c == '/' && n == '*' -> { depth++; i += 2 }
                c == '*' && n == '/' -> {
                    depth--
                    i += 2
                    if (depth == 0) return i
                }
                else -> i++
            }
        }
        return -1
    }

    /**
     * A raw span opens with a run of backticks and closes at the next run of the same length.
     * Exactly two backticks are an empty raw span. An unterminated span runs to the end of the
     * buffer, mirroring how Typst reads it.
     */
    private fun rawEnd(from: Int): Int {
        val fenceEnd = runEnd(from) { it == '`' }
        val fence = fenceEnd - from
        if (fence == 2) return fenceEnd

        var i = fenceEnd
        while (i < endOffset) {
            if (buffer[i] == '`') {
                val closeEnd = runEnd(i) { it == '`' }
                if (closeEnd - i >= fence) return i + fence
                i = closeEnd
            } else {
                i++
            }
        }
        return endOffset
    }

    /**
     * Returns the end of a string literal opening at [from], or `-1` when there is no closing
     * quote on the same line (see the class comment for why).
     */
    private fun stringEnd(from: Int): Int {
        var i = from + 1
        while (i < endOffset) {
            when (buffer[i]) {
                '"' -> return i + 1
                '\n', '\r' -> return -1
                '\\' -> i += 2
                else -> i++
            }
        }
        return -1
    }

    /**
     * When the word between [from] and [wordEnd] is `http` or `https` followed by `://`, returns
     * the end of the whole link, otherwise `null`. A link runs until whitespace or a character
     * that cannot be part of it, and keeps brackets balanced so that `[see https://x.org]` stops
     * before the closing `]`.
     */
    private fun linkEnd(from: Int, wordEnd: Int): Int? {
        val length = wordEnd - from
        if (length != 4 && length != 5) return null
        val scheme = buffer.subSequence(from, wordEnd).toString()
        if (scheme != "http" && scheme != "https") return null
        if (wordEnd + 3 > endOffset || buffer.subSequence(wordEnd, wordEnd + 3).toString() != "://") return null

        var depth = 0
        var i = wordEnd + 3
        while (i < endOffset) {
            val c = buffer[i]
            if (c.isWhitespace() || c in LINK_TERMINATORS) break
            when (c) {
                '(', '[', '{' -> depth++
                ')', ']', '}' -> {
                    if (depth == 0) break
                    depth--
                }
            }
            i++
        }
        return i
    }

    private companion object {
        const val NO_CHAR = '\u0000'
        const val LINK_TERMINATORS = "<>\"`"
    }
}
