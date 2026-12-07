package com.ssafy.eolssu.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ssafy.eolssu.core.browser.rememberInAppLinkOpener
import com.ssafy.eolssu.core.diagnostics.QaTarget
import com.ssafy.eolssu.core.diagnostics.UserActionLog
import com.ssafy.eolssu.core.theme.EolssuTheme
import com.ssafy.eolssu.core.ui.adaptive.WindowWidthClass
import com.ssafy.eolssu.core.ui.adaptive.currentWindowLayout
import com.ssafy.eolssu.feature.profile.component.ProfileScaffold
import eolssu.shared.generated.resources.Res
import eolssu.shared.generated.resources.licenses_count
import eolssu.shared.generated.resources.licenses_failed
import eolssu.shared.generated.resources.licenses_full_text_hide
import eolssu.shared.generated.resources.licenses_full_text_show
import eolssu.shared.generated.resources.licenses_intro
import eolssu.shared.generated.resources.licenses_link_failed
import eolssu.shared.generated.resources.licenses_loading
import eolssu.shared.generated.resources.licenses_open_terms
import eolssu.shared.generated.resources.licenses_section_texts
import eolssu.shared.generated.resources.licenses_title
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

/** 목록 파일을 읽는 동안·읽은 뒤·읽지 못한 경우. */
sealed interface OpenSourceLicensesState {
    data object Loading : OpenSourceLicensesState
    data class Loaded(val libraries: List<OpenSourceLibrary>) : OpenSourceLicensesState
    data object Failed : OpenSourceLicensesState
}

/**
 * MY-01 푸터에서 여는 '오픈소스 라이선스'. 앱에 포함된 라이브러리와 라이선스 전문을 보여 준다.
 * 목록은 `./gradlew :shared:exportLibraryDefinitions`로 만든 `files/aboutlibraries.json`이며, 의존성을 바꾸면 다시 만든다.
 */
@Composable
fun OpenSourceLicensesRoute(onBack: () -> Unit) {
    val state by produceState<OpenSourceLicensesState>(OpenSourceLicensesState.Loading) {
        value = runCatching { parseOpenSourceLibraries(Res.readBytes(LIBRARY_DEFINITIONS_PATH).decodeToString()) }
            .fold(onSuccess = { OpenSourceLicensesState.Loaded(it) }, onFailure = { OpenSourceLicensesState.Failed })
    }
    val openLink = rememberInAppLinkOpener()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    OpenSourceLicensesScreen(
        state = state,
        widthClass = currentWindowLayout().widthClass,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onOpenLink = { url ->
            if (runCatching { openLink(url) }.isFailure) {
                scope.launch {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(getString(Res.string.licenses_link_failed))
                }
            }
        },
    )
}

internal const val LIBRARY_DEFINITIONS_PATH = "files/aboutlibraries.json"

/**
 * 위에는 라이브러리 목록(이름 · 버전 · 라이선스 이름), 아래에는 겹치지 않게 모은 라이선스를 둔다.
 * 전문이 있는 라이선스는 접어 두고, 전문 없이 주소만 있는 이용 조건(Google SDK 등)은 누르면 원문 주소를 연다.
 */
@Composable
fun OpenSourceLicensesScreen(
    state: OpenSourceLicensesState,
    widthClass: WindowWidthClass,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenLink: (String) -> Unit,
) {
    ProfileScaffold(
        widthClass, stringResource(Res.string.licenses_title), onBack, snackbarHostState, gap = 12.dp, topPadding = 8.dp,
        containerColor = EolssuTheme.colors.groupedBackground,
    ) {
        Text(
            stringResource(Res.string.licenses_intro),
            Modifier.padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
            color = EolssuTheme.colors.textMuted,
        )
        when (state) {
            OpenSourceLicensesState.Loading -> NoticeText(stringResource(Res.string.licenses_loading))
            OpenSourceLicensesState.Failed -> NoticeText(stringResource(Res.string.licenses_failed))
            is OpenSourceLicensesState.Loaded -> {
                NoticeText(stringResource(Res.string.licenses_count, state.libraries.size))
                state.libraries.forEach { LibraryCard(it) }
                val licenses = state.libraries.flatMap { it.licenses }.distinctBy { it.id }.filter { it.content != null || it.url != null }
                if (licenses.isNotEmpty()) {
                    SectionTitle(stringResource(Res.string.licenses_section_texts))
                    licenses.forEach { LicenseTextCard(it, onOpenLink) }
                }
            }
        }
    }
}

@Composable
private fun NoticeText(text: String) {
    Text(
        text,
        Modifier.padding(horizontal = 4.dp),
        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 18.sp),
        color = EolssuTheme.colors.textMuted,
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        Modifier.padding(start = 4.dp, top = 12.dp),
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
        color = EolssuTheme.colors.text,
    )
}

/** 라이브러리 한 칸(자료 출처 카드와 같은 흰 카드 · 모서리 20dp): 이름, 묶음 이름과 버전, 라이선스 이름 꼬리표. */
@Composable
private fun LibraryCard(library: OpenSourceLibrary) {
    val colors = EolssuTheme.colors
    Column(
        Modifier
            .fillMaxWidth()
            .background(colors.surface, RoundedCornerShape(20.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            library.name,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
            color = colors.text,
        )
        Text(
            listOfNotNull(library.id, library.version).joinToString(" · "),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 17.sp),
            color = colors.textMuted,
        )
        if (library.licenses.isNotEmpty()) {
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                library.licenses.forEach { license ->
                    Text(
                        license.name,
                        Modifier.background(colors.accentTint, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.SemiBold),
                        color = colors.accentText,
                    )
                }
            }
        }
    }
}

/** 라이선스 한 칸. 전문은 길어서 기본으로 접어 두고 줄 전체(52dp 이상)를 누르면 펼친다. 전문이 없으면 원문 주소를 연다. */
@Composable
private fun LicenseTextCard(license: OpenSourceLicense, onOpenLink: (String) -> Unit) {
    val colors = EolssuTheme.colors
    var expanded by rememberSaveable(license.id) { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clickable(
                    role = Role.Button,
                    onClick = UserActionLog.click(QaTarget.OPEN_SOURCE_LICENSES_SCREEN_01, {
                        val url = license.url
                        if (license.content != null) expanded = !expanded else if (url != null) onOpenLink(url)
                    }),
                )
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                license.name,
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = colors.text,
            )
            Text(
                stringResource(
                    when {
                        license.content == null -> Res.string.licenses_open_terms
                        expanded -> Res.string.licenses_full_text_hide
                        else -> Res.string.licenses_full_text_show
                    },
                ),
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                color = colors.accentText,
            )
        }
        if (expanded) {
            Text(
                license.content.orEmpty(),
                Modifier.padding(start = 20.dp, end = 20.dp, bottom = 18.dp),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                color = colors.textMuted,
            )
        }
    }
}
