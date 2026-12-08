package com.github.pndv.typstrenderer.lsp

import com.google.gson.JsonParseException
import org.junit.Assert.*
import org.junit.Test
import java.io.StringReader

/**
 * Tests for [PlatformConfig.parse], the handwritten `platforms.json` reader. Every malformed input
 * must fail at load time with a message naming the offending field, rather than leaving a null in a
 * non-null property.
 */
class PlatformConfigParseTest {

    private fun parse(json: String) = PlatformConfig.parse(StringReader(json))

    private fun assertRejected(json: String, expectedFragment: String) {
        val error = assertThrows(IllegalArgumentException::class.java) { parse(json) }
        assertTrue(
            "Expected message to contain '$expectedFragment' but was '${error.message}'",
            error.message.orEmpty().contains(expectedFragment),
        )
    }

    @Test
    fun parse_validDocument_buildsToolConfigs() {
        val configs = parse(
            """
            {
              "tinymist": {
                "baseUrl": "https://example.test/v1",
                "platforms": [
                  { "os": "linux", "arch": "x64", "asset": "tinymist-linux-x64", "archive": null },
                  { "os": "windows", "arch": "x64", "asset": "tinymist-win32-x64.exe", "archive": "zip" }
                ]
              }
            }
            """.trimIndent(),
        )

        val tinymist = configs.getValue("tinymist")
        assertEquals("https://example.test/v1", tinymist.baseUrl)
        assertEquals(PlatformEntry("tinymist-linux-x64", null), tinymist.assetFor(PlatformKey("linux", "x64")))
        assertEquals(PlatformEntry("tinymist-win32-x64.exe", "zip"), tinymist.assetFor(PlatformKey("windows", "x64")))
    }

    @Test
    fun parse_archiveOmitted_isTreatedAsNull() {
        val configs = parse(
            """{"t": {"baseUrl": "u", "platforms": [{"os": "linux", "arch": "x64", "asset": "a"}]}}""",
        )

        assertNull(configs.getValue("t").assetFor(PlatformKey("linux", "x64"))!!.archive)
    }

    @Test
    fun parse_duplicatePlatform_laterEntryWins() {
        val configs = parse(
            """
            {"t": {"baseUrl": "u", "platforms": [
              {"os": "linux", "arch": "x64", "asset": "first"},
              {"os": "linux", "arch": "x64", "asset": "second"}
            ]}}
            """.trimIndent(),
        )

        val tool = configs.getValue("t")
        assertEquals(1, tool.platforms.size)
        assertEquals("second", tool.assetFor(PlatformKey("linux", "x64"))!!.asset)
    }

    @Test
    fun parse_emptyDocument_returnsNoTools() {
        assertTrue(parse("{}").isEmpty())
    }

    @Test
    fun parse_topLevelNotAnObject_isRejected() {
        assertRejected("[]", "top level must be an object")
    }

    @Test
    fun parse_toolNotAnObject_isRejected() {
        assertRejected("""{"t": "oops"}""", "'t' must be an object")
    }

    @Test
    fun parse_missingBaseUrl_isRejected() {
        assertRejected("""{"t": {"platforms": []}}""", "'t.baseUrl' is missing")
    }

    @Test
    fun parse_nullBaseUrl_isRejected() {
        assertRejected("""{"t": {"baseUrl": null, "platforms": []}}""", "'t.baseUrl' is missing")
    }

    @Test
    fun parse_missingPlatforms_isRejected() {
        assertRejected("""{"t": {"baseUrl": "u"}}""", "'t.platforms' must be an array")
    }

    @Test
    fun parse_platformsNotAnArray_isRejected() {
        assertRejected("""{"t": {"baseUrl": "u", "platforms": {}}}""", "'t.platforms' must be an array")
    }

    @Test
    fun parse_platformEntryNotAnObject_isRejected() {
        assertRejected("""{"t": {"baseUrl": "u", "platforms": ["linux"]}}""", "'t.platforms[0]' must be an object")
    }

    @Test
    fun parse_missingAsset_namesTheEntryIndex() {
        assertRejected(
            """
            {"t": {"baseUrl": "u", "platforms": [
              {"os": "linux", "arch": "x64", "asset": "a"},
              {"os": "darwin", "arch": "arm64"}
            ]}}
            """.trimIndent(),
            "'t.platforms[1].asset' is missing",
        )
    }

    @Test
    fun parse_nonStringField_isRejected() {
        assertRejected(
            """{"t": {"baseUrl": "u", "platforms": [{"os": 7, "arch": "x64", "asset": "a"}]}}""",
            "'t.platforms[0].os' must be a string",
        )
    }

    @Test
    fun parse_nonStringArchive_isRejected() {
        assertRejected(
            """{"t": {"baseUrl": "u", "platforms": [{"os": "linux", "arch": "x64", "asset": "a", "archive": true}]}}""",
            "'t.platforms[0].archive' must be a string",
        )
    }

    @Test
    fun parse_malformedJson_throwsParseError() {
        assertThrows(JsonParseException::class.java) { parse("""{"t": """) }
    }
}
