package com.github.pndv.typstrenderer.actions

import com.intellij.execution.ui.ConsoleView
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.diagnostic.logger

private val LOG = logger<TypstClearOutputConsoleAction>()

/**
 * Clears the Typst Output tool window console.
 *
 * Lives in plugin.xml (not anonymous inline inside the tool-window factory), so its
 * text / description are pulled from [com.github.pndv.typstrenderer.TypstBundle]
 * via the `action.<id>.text` / `action.<id>.description` keys — i.e. localisable.
 *
 * Resolves the target console via the standard platform data key
 * [ConsoleView.DATA_KEY], which `ConsoleViewImpl.uiDataSnapshot` populates
 * for any data context rooted at the console component. The tool-window factory
 * sets `toolbar.targetComponent = console.component`, so this lookup succeeds
 * for free.
 */
class TypstClearOutputConsoleAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val console = consoleOf(e) ?: run {
            LOG.debug("No console in the data context; nothing to clear")
            return
        }
        console.clear()
    }

    override fun update(e: AnActionEvent) {
        val console = consoleOf(e)
        e.presentation.isEnabled = console != null && console.contentSize > 0
    }

    private fun consoleOf(e: AnActionEvent): ConsoleView? = e.getData(ConsoleView.DATA_KEY)

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT
}
