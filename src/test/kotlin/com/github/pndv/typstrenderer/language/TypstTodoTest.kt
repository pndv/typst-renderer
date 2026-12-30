package com.github.pndv.typstrenderer.language

import com.intellij.codeInsight.daemon.impl.HighlightInfoType
import com.intellij.psi.search.PsiTodoSearchHelper
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Checks that TODO comments in `.typ` files reach the TODO index (the TODO tool window) and the
 * editor's TODO highlighting, using the IDE's default TODO patterns (`todo`, `fixme`,
 * case-insensitive).
 */
class TypstTodoTest : BasePlatformTestCase() {

    private val document = """
        = Title
        // TODO write the introduction
        Some text // fixme: wording
        /* todo: a block
           comment */
        `// todo inside raw`
        #let s = "// todo inside string"
        see https://example.org//todo
        // a plain comment
    """.trimIndent()

    /** Returns the text of each TODO item the search finds, in document order. */
    private fun todoTexts(): List<String> {
        val file = myFixture.configureByText("notes.typ", document)
        val text = file.text
        return PsiTodoSearchHelper.getInstance(project).findTodoItems(file)
            .sortedBy { it.textRange.startOffset }
            .map { text.substring(it.textRange.startOffset, it.textRange.endOffset) }
    }

    fun testTodoSearchFindsOnlyRealComments() {
        assertEquals(
            listOf("TODO write the introduction", "fixme: wording", "todo: a block"),
            todoTexts(),
        )
    }

    fun testTodoOnLastLineOfUnclosedBlockCommentKeepsItsFullText() { // An unclosed comment has no closing marker, so the end of its text must not be trimmed.
        val file = myFixture.configureByText("unclosed.typ", "= Notes\nSome text.\n/* todo: fix")
        val text = file.text
        val todos = PsiTodoSearchHelper.getInstance(project).findTodoItems(file)
            .map { text.substring(it.textRange.startOffset, it.textRange.endOffset) }

        assertEquals(listOf("todo: fix"), todos)
    }

    fun testTodoCountMatchesSearch() {
        val file = myFixture.configureByText("notes.typ", document)
        assertEquals(3, PsiTodoSearchHelper.getInstance(project).getTodoItemsCount(file))
    }

    fun testTodoCommentsAreHighlightedInTheEditor() {
        myFixture.configureByText("notes.typ", document)
        val text = myFixture.editor.document.text
        val highlighted = myFixture.doHighlighting()
            .filter { it.type == HighlightInfoType.TODO }
            .sortedBy { it.startOffset }
            .map { text.substring(it.startOffset, it.endOffset) }

        assertEquals(listOf("TODO write the introduction", "fixme: wording", "todo: a block"), highlighted)
    }
}
