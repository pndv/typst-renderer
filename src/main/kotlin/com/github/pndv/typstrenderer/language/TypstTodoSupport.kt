package com.github.pndv.typstrenderer.language

import com.intellij.lexer.Lexer
import com.intellij.openapi.diagnostic.logger
import com.intellij.psi.PsiFile
import com.intellij.psi.impl.cache.impl.BaseFilterLexer
import com.intellij.psi.impl.cache.impl.OccurrenceConsumer
import com.intellij.psi.impl.cache.impl.todo.LexerBasedTodoIndexer
import com.intellij.psi.impl.search.IndexPatternBuilder
import com.intellij.psi.tree.IElementType
import com.intellij.psi.tree.TokenSet

private val LOG = logger<TypstTodoIndexer>()

/**
 * Feeds the IDE's TODO index for `.typ` files, which is what fills the TODO tool window.
 *
 * Only comment tokens are scanned, against the patterns configured under Settings | Editor | TODO
 * (by default `todo` and `fixme`, case-insensitive).
 */
class TypstTodoIndexer : LexerBasedTodoIndexer() {

    override fun createLexer(consumer: OccurrenceConsumer): Lexer {
        LOG.debug("Creating Typst TODO indexing lexer")
        return TypstTodoFilterLexer(consumer)
    }
}

/** Passes each comment token's text to the TODO pattern matcher and skips everything else. */
private class TypstTodoFilterLexer(consumer: OccurrenceConsumer) : BaseFilterLexer(TypstLexer(), consumer) {

    override fun advance() {
        if (myDelegate.tokenType in TypstTokenTypes.COMMENTS) {
            advanceTodoItemCountsInToken()
        }
        myDelegate.advance()
    }
}

/**
 * Tells the TODO search where comments are and which part of each comment is its text.
 *
 * The TODO tool window and the editor's TODO highlighting both locate occurrences through this
 * builder. The deltas strip the `//`, `/*` and `*/` markers so that a TODO's highlighted range
 * covers only the comment's text. An unclosed block comment has no closing marker, so nothing is
 * trimmed from its end.
 */
class TypstIndexPatternBuilder : IndexPatternBuilder {

    override fun getIndexingLexer(file: PsiFile): Lexer? =
        if (file is TypstFile) TypstLexer() else null

    override fun getCommentTokenSet(file: PsiFile): TokenSet? =
        if (file is TypstFile) TypstTokenTypes.COMMENTS else null

    override fun getCommentStartDelta(tokenType: IElementType?): Int =
        if (tokenType in TypstTokenTypes.COMMENTS) COMMENT_MARKER_LENGTH else 0

    override fun getCommentEndDelta(tokenType: IElementType?): Int =
        if (tokenType == TypstTokenTypes.BLOCK_COMMENT) COMMENT_MARKER_LENGTH else 0

    private companion object {
        /** `//`, `/*` and `*/` are all two characters long. */
        const val COMMENT_MARKER_LENGTH = 2
    }
}
