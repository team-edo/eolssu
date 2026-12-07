package com.ssafy.eolssu.feature.profile

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OpenSourceLicensesTest {
    private val json = """
        {
          "metadata": { "generated": "2026-12-07T00:00:00Z" },
          "libraries": [
            { "uniqueId": "io.ktor:ktor-client-core", "artifactVersion": "3.6.0", "name": "ktor-client-core",
              "website": "https://ktor.io", "licenses": ["Apache-2.0"], "tags": [] },
            { "uniqueId": "io.insert-koin:koin-core", "artifactVersion": "4.2.2", "name": "Koin",
              "website": "http://insert-koin.io", "licenses": ["Apache-2.0"] },
            { "uniqueId": "io.ktor:ktor-client-core", "artifactVersion": "3.6.0", "name": "ktor-client-core", "licenses": ["Apache-2.0"] },
            { "uniqueId": "com.google.android.play:app-update", "artifactVersion": "2.1.0", "name": "", "licenses": ["play-core-sdk"] }
          ],
          "licenses": {
            "Apache-2.0": { "name": "Apache License 2.0", "url": "https://www.apache.org/licenses/LICENSE-2.0", "content": "Apache License\nVersion 2.0", "hash": "Apache-2.0" }
          }
        }
    """.trimIndent()

    @Test
    fun readsLibrariesOnceSortedByNameWithTheirLicenses() {
        val libraries = parseOpenSourceLibraries(json)

        assertEquals(listOf("com.google.android.play:app-update", "Koin", "ktor-client-core"), libraries.map { it.name })
        val ktor = libraries.single { it.id == "io.ktor:ktor-client-core" }
        assertEquals("3.6.0", ktor.version)
        assertEquals("https://ktor.io", ktor.website)
        assertEquals("Apache License 2.0", ktor.licenses.single().name)
        assertEquals("Apache License\nVersion 2.0", ktor.licenses.single().content)
    }

    @Test
    fun fallsBackToIdsWhenNamesOrDefinitionsAreMissing() {
        val libraries = parseOpenSourceLibraries(json)

        val playUpdate = libraries.single { it.id == "com.google.android.play:app-update" }
        assertEquals("com.google.android.play:app-update", playUpdate.name)
        assertEquals("play-core-sdk", playUpdate.licenses.single().name)
        assertNull(playUpdate.licenses.single().content)
        assertNull(libraries.single { it.name == "Koin" }.website, "https가 아닌 주소는 열지 않아요")
    }
}
