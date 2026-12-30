package com.github.pndv.typstrenderer.language

import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/** Checks the editor error for a block comment that is never closed, and its quick fix. */
class TypstUnclosedCommentTest : BasePlatformTestCase() {

    private fun errorTexts(text: String): List<Pair<Int, String>> {
        myFixture.configureByText("notes.typ", text)
        return myFixture.doHighlighting(HighlightSeverity.ERROR).map { it.startOffset to it.text }
    }

    private fun assertFixed(before: String, after: String) {
        myFixture.configureByText("notes.typ", before)
        myFixture.launchAction(myFixture.findSingleIntention("Close comment"))
        myFixture.checkResult(after)
        assertEmpty(myFixture.doHighlighting(HighlightSeverity.ERROR))
    }

    fun testOnlyTheOpeningMarkerIsReported() {
        assertEquals(listOf(6 to "/*"), errorTexts("Text.\n/* todo: fix\nmore text\n"))
    }

    fun testOuterMarkerIsReportedWhenOnlyTheNestedCommentIsClosed() {
        assertEquals(listOf(0 to "/*"), errorTexts("/* outer /* inner */ text"))
    }

    fun testClosedCommentsAndLookalikesAreNotReported() {
        val text = "/* a /* nested */ b */\n// line /* comment\n`raw /*`\n#let s = \"src/*\"\n"
        assertEmpty(errorTexts(text))
    }

    fun testFixClosesTheComment() {
        assertFixed("/*<caret> todo: fix", "/*<caret> todo: fix */")
    }

    fun testFixAddsNoSpaceAfterALineBreak() {
        assertFixed("/*<caret> text\n", "/*<caret> text\n*/")
    }

    fun testFixClosesEveryOpenLevel() {
        assertFixed("/*<caret> outer /* inner", "/*<caret> outer /* inner */*/")
    }

    fun testFixIsNotSwallowedByATrailingSlash() {
        assertFixed("/*<caret> path/", "/*<caret> path/ */")
    }
}
