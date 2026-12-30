package com.github.pndv.typstrenderer.language

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for [TypstLexer]'s token boundaries and token types.
 *
 * [TypstLexer] extends `LexerBase` and depends on nothing beyond [TypstTokenTypes],
 * so it can be driven directly from a plain JUnit test without a `BasePlatformTestCase`
 * fixture — `start`/`advance` are called the same way the editor highlighter calls them.
 *
 * Most tokens are plain content, and the first group of tests pins down *where the boundaries
 * fall* for it: runs of word characters and runs of whitespace each collapse into one token,
 * while every other character stands alone. The second group covers comments and the
 * constructs (raw, strings, links, escapes) whose `//` must not be read as a comment.
 */
class TypstLexerTest {

    /** Drives the lexer over [text] and returns the text of each token in order. */
    private fun tokenise(text: String): List<String> {
        val lexer = TypstLexer()
        lexer.start(text, 0, text.length, 0)
        val tokens = mutableListOf<String>()
        while (lexer.tokenType != null) {
            tokens += text.substring(lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        return tokens
    }

    @Test
    fun wordCharactersCollapseIntoOneToken() {
        assertEquals(listOf("heading_2", " ", "text"), tokenise("heading_2 text"))
    }

    @Test
    fun whitespaceRunCollapsesIntoOneToken() {
        assertEquals(listOf("a", "   ", "b"), tokenise("a   b"))
    }

    @Test
    fun whitespaceRunSpanningBlankLinesAndIndentIsOneToken() {
        assertEquals(listOf("a", "\n\n    ", "b"), tokenise("a\n\n    b"))
    }

    @Test
    fun symbolsRemainSingleCharacterTokens() { // Only word and whitespace runs are grouped; adjacent punctuation stays split so
        // that a future change to symbol grouping is a deliberate one, not a silent drift.
        assertEquals(listOf("#", "let", " ", "x", " ", "=", " ", "1"), tokenise("#let x = 1"))
        assertEquals(listOf("=", "=", "="), tokenise("==="))
    }

    @Test
    fun nonBreakingSpaceJoinsTheSurroundingWhitespaceRun() { // Kotlin's Char.isWhitespace() also covers the Unicode space separators, so a
        // non-breaking space inside a gap does not split the run in two. Built from its
        // code point rather than written literally, so the character stays visible here.
        val nbsp = Character.toString(0x00A0)

        assertEquals(listOf("a", " $nbsp ", "b"), tokenise("a $nbsp b"))
    }

    @Test
    fun tokensTileTheBufferWithoutGapsOrOverlaps() {
        val text = "= Title\n\n#let x = 1  // note\n\ttext, more.\n"
        val lexer = TypstLexer()
        lexer.start(text, 0, text.length, 0)

        var nextExpectedStart = 0
        while (lexer.tokenType != null) {
            assertEquals(nextExpectedStart, lexer.tokenStart)
            nextExpectedStart = lexer.tokenEnd
            lexer.advance()
        }
        assertEquals(text.length, nextExpectedStart)
    }

    @Test
    fun startingPartWayThroughAWhitespaceRunTokenisesTheRemainder() { // The editor highlighter re-lexes incrementally from an arbitrary token boundary.
        // The lexer carries no state, so a restart inside a run must still yield the
        // remainder of that run rather than a single character.
        val text = "a    b"
        val lexer = TypstLexer()
        lexer.start(text, 3, text.length, 0)

        assertEquals(3, lexer.tokenStart)
        assertEquals(5, lexer.tokenEnd)
        assertEquals(TypstTokenTypes.CONTENT, lexer.tokenType)
    }

    /** Drives the lexer over [text] and returns each token as `TYPE:text`. */
    private fun typedTokens(text: String): List<String> {
        val lexer = TypstLexer()
        lexer.start(text, 0, text.length, 0)
        val tokens = mutableListOf<String>()
        while (lexer.tokenType != null) {
            tokens += "${lexer.tokenType}:${text.substring(lexer.tokenStart, lexer.tokenEnd)}"
            lexer.advance()
        }
        return tokens
    }

    /** Returns only the tokens of [type] that the lexer finds in [text]. */
    private fun tokensOfType(text: String, type: Any): List<String> {
        val lexer = TypstLexer()
        lexer.start(text, 0, text.length, 0)
        val tokens = mutableListOf<String>()
        while (lexer.tokenType != null) {
            if (lexer.tokenType == type) tokens += text.substring(lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        return tokens
    }

    @Test
    fun lineCommentRunsToTheLineBreak() {
        assertEquals(
            listOf("CONTENT:a", "CONTENT: ", "LINE_COMMENT:// TODO tidy", "CONTENT:\n", "CONTENT:b"),
            typedTokens("a // TODO tidy\nb"),
        )
    }

    @Test
    fun lineCommentStopsBeforeCarriageReturn() {
        assertEquals(listOf("// x"), tokensOfType("// x\r\ny", TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun blockCommentsNest() {
        val text = "/* outer /* inner */ still outer */ after"
        assertEquals(listOf("/* outer /* inner */ still outer */"), tokensOfType(text, TypstTokenTypes.BLOCK_COMMENT))
    }

    @Test
    fun blockCommentSpansLines() {
        assertEquals(listOf("/* a\n todo b */"), tokensOfType("x /* a\n todo b */ y", TypstTokenTypes.BLOCK_COMMENT))
    }

    @Test
    fun unclosedBlockCommentRunsToTheEndWithItsOwnType() {
        val text = "x /* open /* nested */\nstill"
        assertEquals(listOf("/* open /* nested */\nstill"), tokensOfType(text, TypstTokenTypes.UNCLOSED_BLOCK_COMMENT))
        assertEquals(emptyList<String>(), tokensOfType(text, TypstTokenTypes.BLOCK_COMMENT))
    }

    @Test
    fun slashesInsideInlineRawAreNotAComment() {
        val text = "see `a // b` here"
        assertEquals(listOf("`a // b`"), tokensOfType(text, TypstTokenTypes.RAW))
        assertEquals(emptyList<String>(), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun rawBlockClosesOnlyAtAFenceOfTheSameLength() {
        val text = "```typ\n// todo inside `x` and ``y``\n```\n// todo outside"
        assertEquals(listOf("```typ\n// todo inside `x` and ``y``\n```"), tokensOfType(text, TypstTokenTypes.RAW))
        assertEquals(listOf("// todo outside"), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun twoBackticksAreAnEmptyRawSpan() {
        assertEquals(listOf("``"), tokensOfType("`` // c", TypstTokenTypes.RAW))
        assertEquals(listOf("// c"), tokensOfType("`` // c", TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun slashesInsideAStringAreNotAComment() {
        val text = "#let url = \"a // b\" // real"
        assertEquals(listOf("\"a // b\""), tokensOfType(text, TypstTokenTypes.STRING))
        assertEquals(listOf("// real"), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun escapedQuoteDoesNotCloseAString() {
        assertEquals(listOf("\"a \\\" // b\""), tokensOfType("\"a \\\" // b\"", TypstTokenTypes.STRING))
    }

    @Test
    fun unpairedQuoteStaysASingleCharacter() { // A lone quote in prose must not swallow the rest of the line, or the comment after it.
        val text = "a 5\" screen // todo"
        assertEquals(emptyList<String>(), tokensOfType(text, TypstTokenTypes.STRING))
        assertEquals(listOf("// todo"), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun linkIsNotAComment() {
        val text = "see https://example.org//path more // note"
        assertEquals(listOf("// note"), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
        assertTrue(tokenise(text).contains("https://example.org//path"))
    }

    @Test
    fun linkStopsBeforeAnUnbalancedClosingBracket() {
        assertTrue(tokenise("[see http://x.org/a(b)]").contains("http://x.org/a(b)"))
    }

    @Test
    fun wordHttpWithoutSchemeSeparatorIsAPlainWord() {
        assertEquals(listOf("http", " ", "x"), tokenise("http x"))
    }

    @Test
    fun escapedSlashDoesNotStartAComment() {
        assertEquals(emptyList<String>(), tokensOfType("a \\// b", TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun escapedBacktickDoesNotStartRaw() {
        val text = "a \\` b // c"
        assertEquals(emptyList<String>(), tokensOfType(text, TypstTokenTypes.RAW))
        assertEquals(listOf("// c"), tokensOfType(text, TypstTokenTypes.LINE_COMMENT))
    }

    @Test
    fun lexerStateIsAlwaysZero() { // Every construct is a single token, so a restart from any token start needs no carried state.
        val text = "/* a */ `b` \"c\" // d\ne"
        val lexer = TypstLexer()
        lexer.start(text, 0, text.length, 0)
        while (lexer.tokenType != null) {
            assertEquals(0, lexer.state)
            lexer.advance()
        }
    }

    @Test
    fun emptyBufferProducesNoTokens() {
        val lexer = TypstLexer()
        lexer.start("", 0, 0, 0)

        assertNull(lexer.tokenType)
        assertEquals(emptyList<String>(), tokenise(""))
    }
}
