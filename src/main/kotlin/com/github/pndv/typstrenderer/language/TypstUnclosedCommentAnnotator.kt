package com.github.pndv.typstrenderer.language

import com.github.pndv.typstrenderer.TypstBundle
import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.modcommand.ActionContext
import com.intellij.modcommand.ModPsiUpdater
import com.intellij.modcommand.PsiUpdateModCommandAction
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.util.elementType

private val LOG = logger<TypstUnclosedCommentAnnotator>()

/**
 * Reports a block comment that is never closed.
 *
 * Typst accepts one without complaint and silently drops the rest of the document, which is almost
 * always a mistake. Only the opening marker is underlined, so the error points at where the problem
 * starts. The error is the editor's alone: preview and export still work.
 *
 * It relies on [TypstLexer], so an opening marker inside a string that spans several lines is
 * reported although Typst reads it as text.
 */
class TypstUnclosedCommentAnnotator : Annotator, DumbAware {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element.elementType != TypstTokenTypes.UNCLOSED_BLOCK_COMMENT) return

        val start = element.textRange.startOffset
        LOG.debug("Unclosed block comment at offset $start")
        holder.newAnnotation(HighlightSeverity.ERROR, TypstBundle.message("annotator.comment.unclosed"))
            .range(TextRange.from(start, OPENING_MARKER_LENGTH))
            .withFix(TypstCloseCommentFix(element))
            .create()
    }

    private companion object {
        const val OPENING_MARKER_LENGTH = 2
    }
}

/** Closes the comment at the end of the file, including any nested comments left open inside it. */
private class TypstCloseCommentFix(comment: PsiElement) : PsiUpdateModCommandAction<PsiElement>(comment) {

    override fun getFamilyName(): String = TypstBundle.message("annotator.comment.unclosed.fix")

    override fun invoke(context: ActionContext, element: PsiElement, updater: ModPsiUpdater) {
        val text = element.text
        // A closing marker placed straight after a slash would open a nested comment instead.
        val separator = if (text.last().isWhitespace()) "" else " "
        val depth = openCommentDepth(text)
        LOG.debug("Closing block comment, open levels: $depth")
        element.containingFile.fileDocument
            .insertString(element.textRange.endOffset, separator + "*/".repeat(depth))
    }

    /** Counts the comments still open at the end of [text], which starts with an opening marker. */
    private fun openCommentDepth(text: String): Int {
        var depth = 0
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("/*", i) -> { depth++; i += 2 }
                text.startsWith("*/", i) -> { depth--; i += 2 }
                else -> i++
            }
        }
        return depth
    }
}
