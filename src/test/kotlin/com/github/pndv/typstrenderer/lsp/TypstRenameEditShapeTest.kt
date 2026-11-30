package com.github.pndv.typstrenderer.lsp

import org.eclipse.lsp4j.*
import org.eclipse.lsp4j.jsonrpc.messages.Either
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * [TextDocumentEdit.getEdits] holds `Either<TextEdit, SnippetTextEdit>`; the rename handler must turn
 * both kinds into plain text edits.
 */
class TypstRenameEditShapeTest {

    private val handler = TypstLspRenameHandler()
    private val range = Range(Position(0, 0), Position(0, 3))
    private val id = VersionedTextDocumentIdentifier("file:///a.typ", 0)

    @Test
    fun `reads edits wrapped in Either`() {
        val docEdit = TextDocumentEdit(id, listOf(Either.forLeft<TextEdit, SnippetTextEdit>(TextEdit(range, "bar"))))

        assertEquals(listOf(TextEdit(range, "bar")), handler.plainTextEdits(docEdit))
    }

    @Test
    fun `flattens snippet edits to their literal text`() {
        val snippet = SnippetTextEdit()
        snippet.range = range
        snippet.snippet = StringValue().apply { value = "bar" }
        val docEdit = TextDocumentEdit(id, listOf(Either.forRight<TextEdit, SnippetTextEdit>(snippet)))

        assertEquals(listOf(TextEdit(range, "bar")), handler.plainTextEdits(docEdit))
    }

    @Test
    fun `returns no edits for an empty edit list`() {
        assertEquals(emptyList<TextEdit>(), handler.plainTextEdits(TextDocumentEdit(id, emptyList())))
    }

    @Test
    fun `keeps the server's order across plain and snippet edits`() {
        val second = Range(Position(1, 0), Position(1, 3))
        val third = Range(Position(2, 0), Position(2, 3))
        val snippet = SnippetTextEdit().apply {
            range = second
            this.snippet = StringValue().apply { value = "two" }
        }
        val docEdit = TextDocumentEdit(
            id,
            listOf(
                Either.forLeft<TextEdit, SnippetTextEdit>(TextEdit(range, "one")),
                Either.forRight<TextEdit, SnippetTextEdit>(snippet),
                Either.forLeft<TextEdit, SnippetTextEdit>(TextEdit(third, "three")),
            ),
        )

        assertEquals(
            listOf(TextEdit(range, "one"), TextEdit(second, "two"), TextEdit(third, "three")),
            handler.plainTextEdits(docEdit),
        )
    }

    @Test
    fun `inserts snippet syntax literally`() {
        val snippet = SnippetTextEdit().apply {
            range = this@TypstRenameEditShapeTest.range
            this.snippet = StringValue().apply { value = "\${1:bar}" }
        }
        val docEdit = TextDocumentEdit(id, listOf(Either.forRight<TextEdit, SnippetTextEdit>(snippet)))

        assertEquals(listOf(TextEdit(range, "\${1:bar}")), handler.plainTextEdits(docEdit))
    }
}
