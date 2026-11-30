package com.github.pndv.typstrenderer.actions

import com.intellij.execution.impl.ConsoleViewImpl
import com.intellij.execution.ui.ConsoleView
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.actionSystem.ex.ActionUtil
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.testFramework.TestActionEvent
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

/**
 * Tests for the Output tool window's **Clear** and **Scroll to End** actions, which find their
 * console through [ConsoleView.DATA_KEY].
 *
 * `update` and `actionPerformed` are override-only, so the tests drive them through [ActionUtil]
 * the way the platform does, rather than calling them directly.
 */
class TypstOutputConsoleActionsTest : BasePlatformTestCase() {

    private fun contextWith(console: ConsoleView?): DataContext = if (console == null) SimpleDataContext.EMPTY_CONTEXT
    else SimpleDataContext.builder().add(ConsoleView.DATA_KEY, console).build()

    private fun eventFor(action: AnAction, console: ConsoleView?): AnActionEvent =
        TestActionEvent.createTestEvent(action, contextWith(console))

    private fun isEnabledAfterUpdate(action: AnAction, console: ConsoleView?): Boolean {
        val event = eventFor(action, console)
        ActionUtil.updateAction(action, event)
        return event.presentation.isEnabled
    }

    // ---- Clear ----

    fun testClear_isDisabled_withoutConsole() {
        assertFalse(isEnabledAfterUpdate(TypstClearOutputConsoleAction(), null))
    }

    fun testClear_isDisabled_whenConsoleIsEmpty() {
        val console = mock<ConsoleView> { on { contentSize } doReturn 0 }
        assertFalse(isEnabledAfterUpdate(TypstClearOutputConsoleAction(), console))
    }

    fun testClear_isEnabled_whenConsoleHasContent() {
        val console = mock<ConsoleView> { on { contentSize } doReturn 42 }
        assertTrue(isEnabledAfterUpdate(TypstClearOutputConsoleAction(), console))
    }

    fun testClear_clearsTheConsole() {
        val console = mock<ConsoleView> { on { contentSize } doReturn 42 }
        val action = TypstClearOutputConsoleAction()

        ActionUtil.performAction(action, eventFor(action, console))

        verify(console).clear()
    }

    fun testClear_withoutConsole_doesNothing() {
        val action = TypstClearOutputConsoleAction() // Must not throw when the data context carries no console.
        ActionUtil.performAction(action, eventFor(action, null))
    }

    // ---- Scroll to End ----

    fun testScroll_isDisabled_withoutConsole() {
        assertFalse(isEnabledAfterUpdate(TypstScrollOutputToEndAction(), null))
    }

    fun testScroll_isDisabled_forConsoleThatIsNotConsoleViewImpl() {
        val console = mock<ConsoleView> { on { contentSize } doReturn 42 }
        assertFalse(isEnabledAfterUpdate(TypstScrollOutputToEndAction(), console))
    }

    fun testScroll_isDisabled_whenConsoleIsEmpty() {
        val console = mock<ConsoleViewImpl> { on { contentSize } doReturn 0 }
        assertFalse(isEnabledAfterUpdate(TypstScrollOutputToEndAction(), console))
    }

    fun testScroll_isEnabled_whenConsoleHasContent() {
        val console = mock<ConsoleViewImpl> { on { contentSize } doReturn 42 }
        assertTrue(isEnabledAfterUpdate(TypstScrollOutputToEndAction(), console))
    }

    fun testScroll_scrollsTheConsoleToTheEnd() {
        val console = mock<ConsoleViewImpl> { on { contentSize } doReturn 42 }
        val action = TypstScrollOutputToEndAction()

        ActionUtil.performAction(action, eventFor(action, console))

        verify(console).requestScrollingToEnd()
    }

    fun testScroll_onOtherConsole_leavesItUntouched() {
        val console = mock<ConsoleView>()
        val action = TypstScrollOutputToEndAction()

        ActionUtil.performAction(action, eventFor(action, console))

        verifyNoInteractions(console)
    }
}
