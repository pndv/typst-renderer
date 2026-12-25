package com.github.pndv.typstrenderer.lsp

import com.github.pndv.typstrenderer.settings.TypstProjectSettingsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Pure-function tests for [buildOutputPathTemplate] and [buildTinymistInitializationOptions].
 *
 * The template is the one piece of [TinymistLspServerDescriptor]'s
 * `initializationOptions` that carries real logic; it is split out as a
 * top-level `internal` function so it can be exercised without standing up an
 * LSP server or a Project.
 */
class TinymistLspServerDescriptorTest {

    @Test
    fun `default export directory mirrors the source tree under target`() {
        assertEquals(
            $$"$root/target/$dir/$name",
            buildOutputPathTemplate(TypstProjectSettingsState.DEFAULT_EXPORT_PATH),
        )
    }

    @Test
    fun `custom export directory is substituted verbatim`() {
        assertEquals($$"$root/dist/$dir/$name", buildOutputPathTemplate("dist"))
    }

    @Test
    fun `a blank export directory falls back to the default`() { // A user who clears the field must not get `$root//$dir/$name`.
        assertEquals($$"$root/target/$dir/$name", buildOutputPathTemplate(""))
        assertEquals($$"$root/target/$dir/$name", buildOutputPathTemplate("   "))
    }

    @Test
    fun `surrounding whitespace and path separators are trimmed`() { // Guards against `$root//out//$dir/$name` from stray slashes the user types.
        assertEquals($$"$root/out/$dir/$name", buildOutputPathTemplate("  /out/  "))
        assertEquals($$"$root/out/$dir/$name", buildOutputPathTemplate("\\out\\"))
    }

    @Test
    fun `a nested export directory is preserved`() {
        assertEquals($$"$root/build/pdf/$dir/$name", buildOutputPathTemplate("build/pdf"))
    }

    @Test
    fun `no root override leaves rootPath out of the initialisation options`() { // Without an override tinymist must keep choosing the containing content root.
        val options = buildTinymistInitializationOptions(exportPath = "target", rootPath = null)

        assertFalse("rootPath must be omitted when no override is set", options.containsKey("rootPath"))
        assertEquals($$"$root/target/$dir/$name", options["outputPath"])
        assertEquals("never", options["exportPdf"])
        assertEquals(true, options["formatterProseWrap"])
    }

    @Test
    fun `a root override is sent to tinymist as rootPath`() { // tinymist ignores its working directory, so rootPath is the only way the override reaches it.
        val options = buildTinymistInitializationOptions(exportPath = "target", rootPath = "/work/project/thesis")

        assertEquals("/work/project/thesis", options["rootPath"])
        assertEquals($$"$root/target/$dir/$name", options["outputPath"])
    }
}
