package com.ssafy.eolssu.feature.profile

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** 앱에 포함된 오픈소스 라이브러리 하나. 목록은 빌드 때 AboutLibraries 플러그인이 만든 `files/aboutlibraries.json`에서 읽는다. */
data class OpenSourceLibrary(
    val id: String,
    val name: String,
    val version: String?,
    val website: String?,
    val licenses: List<OpenSourceLicense>,
)

/** 라이선스 하나. [content]는 플러그인이 전문을 넣어 준 경우에만 있다. */
data class OpenSourceLicense(
    val id: String,
    val name: String,
    val url: String?,
    val content: String?,
)

/**
 * `aboutlibraries.json`을 화면 모델로 바꾼다. 화면에는 이름순으로 보여 주고, 같은 라이브러리(`uniqueId`)는 한 번만 둔다.
 * 런타임 라이브러리를 더하지 않으려고 파일 형식 중 화면에 필요한 칸만 직접 읽는다. 모르는 칸은 무시한다.
 */
fun parseOpenSourceLibraries(json: String): List<OpenSourceLibrary> {
    val file = LicenseJson.decodeFromString<LibraryDefinitions>(json)
    return file.libraries
        .distinctBy { it.uniqueId }
        .map { library ->
            OpenSourceLibrary(
                id = library.uniqueId,
                name = library.name?.takeIf { it.isNotBlank() } ?: library.uniqueId,
                version = library.artifactVersion?.takeIf { it.isNotBlank() },
                website = library.website?.takeIf { it.startsWith("https://") },
                licenses = library.licenses.map { key ->
                    val license = file.licenses[key]
                    OpenSourceLicense(
                        id = key,
                        name = license?.name?.takeIf { it.isNotBlank() } ?: key,
                        url = license?.url?.takeIf { it.startsWith("https://") || it.startsWith("http://") },
                        content = license?.content?.takeIf { it.isNotBlank() },
                    )
                },
            )
        }
        .sortedBy { it.name.lowercase() }
}

private val LicenseJson = Json { ignoreUnknownKeys = true }

@Serializable
private class LibraryDefinitions(
    val libraries: List<LibraryDefinition> = emptyList(),
    val licenses: Map<String, LicenseDefinition> = emptyMap(),
)

@Serializable
private class LibraryDefinition(
    val uniqueId: String,
    val artifactVersion: String? = null,
    val name: String? = null,
    val website: String? = null,
    val licenses: List<String> = emptyList(),
)

@Serializable
private class LicenseDefinition(
    val name: String? = null,
    val url: String? = null,
    val content: String? = null,
)
