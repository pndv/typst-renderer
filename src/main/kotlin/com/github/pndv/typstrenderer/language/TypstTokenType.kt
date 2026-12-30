package com.github.pndv.typstrenderer.language

import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet

/**
 * Token type for Typst text.
 *
 * The plugin relies on the tinymist LSP server for real syntax analysis, so the lexer only
 * distinguishes what the IDE itself needs: comments (for the TODO index and highlighting),
 * raw blocks and string literals (so that a `//` inside them is not mistaken for a comment),
 * and everything else as plain content.
 */
class TypstTokenType(debugName: String) : IElementType(debugName, TypstLanguage.INSTANCE)

object TypstTokenTypes {
    @JvmField
    val CONTENT = TypstTokenType("CONTENT")

    /** A `// ...` comment, up to but excluding the line break. */
    @JvmField
    val LINE_COMMENT = TypstTokenType("LINE_COMMENT")

    /** A `/* ... */` comment; Typst block comments nest. */
    @JvmField
    val BLOCK_COMMENT = TypstTokenType("BLOCK_COMMENT")

    /**
     * A block comment that is never closed, which Typst reads to the end of the file. Kept apart
     * from [BLOCK_COMMENT] so the TODO search does not trim a closing marker that is not there.
     */
    @JvmField
    val UNCLOSED_BLOCK_COMMENT = TypstTokenType("UNCLOSED_BLOCK_COMMENT")

    /** A raw (code) span or block delimited by backticks. */
    @JvmField
    val RAW = TypstTokenType("RAW")

    /** A double-quoted string literal. */
    @JvmField
    val STRING = TypstTokenType("STRING")

    @JvmField
    val COMMENTS: TokenSet = TokenSet.create(LINE_COMMENT, BLOCK_COMMENT, UNCLOSED_BLOCK_COMMENT)

    @JvmField
    val STRINGS: TokenSet = TokenSet.create(STRING)
}
