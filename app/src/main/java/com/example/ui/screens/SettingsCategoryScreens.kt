package com.example.ui.screens

import android.os.Build
import android.text.format.Formatter
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.HeadsetOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.media.AppApkShareHelper
import com.example.data.model.AppLanguage
import com.example.data.model.CacheStorageStats
import com.example.data.model.HiddenVaultLockState
import com.example.data.model.PlaybackBehaviorSettings
import com.example.data.model.SonvaThemeMode
import com.example.ui.components.AccentSwatchRow
import com.example.ui.components.GlassAppBar
import com.example.ui.components.GlassCard
import com.example.ui.components.SonvaActionPillShape
import com.example.ui.components.SonvaOuterGlassFrame
import com.example.ui.components.rememberSonvaBevelGlassStyle
import com.example.ui.components.rememberSonvaConcaveAccentContentTint
import com.example.ui.components.sonvaActionPillFill
import com.example.ui.components.sonvaConcaveAccentPill
import com.example.ui.i18n.LocalSonvaStrings
import com.example.ui.pegel.PegelWrapRow
import com.example.ui.theme.LocalSonvaGlass
import com.example.ui.viewmodel.PinChangeResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
private fun SettingsSubpageScaffold(
  title: String,
  onBack: () -> Unit,
  snackbarHostState: SnackbarHostState? = null,
  content: @Composable ColumnScope.(SettingsChromePalette) -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val palette = remember(glass.themeMode, accent) { resolveSettingsChromePalette(glass, accent) }

  SonvaSettingsThemeScope(isArabic = strings.isArabic) {
    SettingsAmbientBackdrop {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .navigationBarsPadding(),
      ) {
        GlassAppBar(
          title = title,
          subtitle = strings.settings,
          showBack = true,
          bevelChrome = true,
          onBackClick = onBack,
        )

        SonvaOuterGlassFrame(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .widthIn(max = 640.dp)
            .align(Alignment.CenterHorizontally)
            .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 14.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            content(palette)
          }
        }

        if (snackbarHostState != null) {
          SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
              .fillMaxWidth()
              .widthIn(max = 640.dp)
              .align(Alignment.CenterHorizontally),
          ) { data ->
            Snackbar(
              snackbarData = data,
              shape = RoundedCornerShape(16.dp),
              containerColor = palette.cardFill,
              contentColor = palette.textPrimary,
              actionColor = accent,
              modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun SonvaSubpageCard(
  palette: SettingsChromePalette,
  modifier: Modifier = Modifier,
  content: @Composable ColumnScope.() -> Unit,
) {
  GlassCard(
    fillColor = palette.cardFill,
    borderBrush = palette.cardBorderBrush,
    overlayBrush = palette.cardSheenBrush,
    shape = RoundedCornerShape(20.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      content = content,
    )
  }
}

@Composable
private fun SonvaSettingsChip(
  selected: Boolean,
  label: String,
  palette: SettingsChromePalette,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  val glass = LocalSonvaGlass.current
  val bevelStyle = rememberSonvaBevelGlassStyle(glass)
  val pillFill = sonvaActionPillFill(glass)
  val selectedContentTint = rememberSonvaConcaveAccentContentTint(accent)
  Surface(
    shape = SonvaActionPillShape,
    color = if (selected) Color.Transparent else pillFill,
    border = if (selected) null else BorderStroke(1.dp, palette.cardBorderBrush),
    tonalElevation = 0.dp,
    onClick = onClick,
    modifier = Modifier
      .heightIn(min = 48.dp)
      .semantics {
        this.selected = selected
      }
      .testTag(testTag),
  ) {
    Box(
      modifier = if (selected) {
        Modifier
          .sonvaConcaveAccentPill(shape = SonvaActionPillShape, accent = accent)
          .padding(horizontal = 12.dp, vertical = 8.dp)
      } else {
        Modifier
          .background(bevelStyle.bevelBrush)
          .padding(horizontal = 12.dp, vertical = 8.dp)
      },
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        color = if (selected) selectedContentTint else palette.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun AppearanceLanguageSettingsScreen(
  language: AppLanguage,
  themeMode: SonvaThemeMode,
  accentColorArgb: Long,
  onSetLanguage: (AppLanguage) -> Unit,
  onSetThemeMode: (SonvaThemeMode) -> Unit,
  onSelectAccentColor: (Long) -> Unit,
  onOpenBackgroundEditor: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val pillFill = sonvaActionPillFill(glass)

  SettingsSubpageScaffold(
    title = strings.pro.settingsEntryAppearanceTitle,
    onBack = onBack,
  ) { palette ->
    val bevelStyle = rememberSonvaBevelGlassStyle(glass)
    SonvaSubpageCard(palette = palette) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Bedtime,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Text(
          text = strings.themeTitle,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary,
        )
      }

      // Signature SONVA segmented bevel track (mirrors HomeScreen top pill bar)
      Surface(
        shape = SonvaActionPillShape,
        color = bevelStyle.baseFill,
        border = BorderStroke(1.dp, bevelStyle.borderBrush),
        tonalElevation = 0.dp,
        modifier = Modifier
          .fillMaxWidth()
          .clip(SonvaActionPillShape),
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(bevelStyle.bevelBrush)
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val activeThemeTint = rememberSonvaConcaveAccentContentTint(accent)
          listOf(
            Triple(SonvaThemeMode.DARK, strings.themeDark to Icons.Rounded.Bedtime, "theme_dark"),
            Triple(SonvaThemeMode.LIGHT, strings.themeLight to Icons.Rounded.WbSunny, "theme_light"),
            Triple(SonvaThemeMode.COLORFUL, strings.themeColorfulShort to Icons.Rounded.Palette, "theme_colorful"),
          ).forEach { (mode, labelIcon, tag) ->
            val (label, icon) = labelIcon
            val selected = themeMode == mode
            Box(
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp)
                .then(
                  if (selected) {
                    Modifier.sonvaConcaveAccentPill(shape = SonvaActionPillShape, accent = accent)
                  } else {
                    Modifier.clip(SonvaActionPillShape)
                  }
                )
                .semantics { this.selected = selected }
                .clickable(role = Role.Tab) { onSetThemeMode(mode) }
                .padding(horizontal = 6.dp, vertical = 10.dp)
                .testTag(tag),
              contentAlignment = Alignment.Center,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
              ) {
                Icon(
                  imageVector = icon,
                  contentDescription = null,
                  tint = if (selected) activeThemeTint else palette.textSecondary,
                  modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(5.dp))
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                  color = if (selected) activeThemeTint else palette.textSecondary,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.innerPillFill,
        border = BorderStroke(1.dp, palette.cardBorderBrush),
        tonalElevation = 0.dp,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("settings_colors_card"),
      ) {
        Column(modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(
              text = strings.choosePreferredColor,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              color = palette.textPrimary,
            )
          }
          Spacer(Modifier.height(10.dp))
          AccentSwatchRow(
            selectedAccentArgb = accentColorArgb,
            onSelectAccent = onSelectAccentColor,
            tagPrefix = "settings_accent_",
            ringBorderColor = glass.cardBorder,
            modifier = Modifier.testTag("settings_accent_row"),
          )
        }
      }
    }

    SonvaSubpageCard(palette = palette) {
      SettingsRowItem(
        icon = Icons.Rounded.Image,
        title = strings.backgroundRowTitle,
        subtitle = if (themeMode == SonvaThemeMode.COLORFUL) strings.backgroundRowSubtitle else strings.pro.settingsBgColorfulNote,
        palette = palette,
        testTag = "settings_background_tile",
        onClick = onOpenBackgroundEditor,
      )
    }

    SonvaSubpageCard(palette = palette) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Language,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.languageSetting, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
          Spacer(Modifier.height(2.dp))
          Text(language.displayLabel, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
      }
      PegelWrapRow(horizontalSpacing = 8.dp, verticalSpacing = 6.dp) {
        AppLanguage.entries.forEach { lang ->
          SonvaSettingsChip(
            selected = language == lang,
            label = lang.displayLabel,
            palette = palette,
            accent = accent,
            testTag = "settings_lang_${lang.code}",
            onClick = { onSetLanguage(lang) },
          )
        }
      }
    }
  }
}

@Composable
fun LibraryStorageSettingsScreen(
  audioCount: Int,
  videoCount: Int,
  isRescanning: Boolean,
  minAudioDurationSec: Int,
  hiddenShortClipsCount: Int = 0,
  cacheStats: CacheStorageStats,
  onRescanLibrary: () -> Unit,
  onSetMinAudioDurationSec: (Int) -> Unit,
  onClearCache: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val pillFill = sonvaActionPillFill(glass)
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  SettingsSubpageScaffold(
    title = strings.pro.settingsEntryLibraryTitle,
    onBack = onBack,
    snackbarHostState = snackbarHostState,
  ) { palette ->
    SonvaSubpageCard(palette = palette) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Refresh,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.pro.settingsRescanLibrary, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
          Spacer(Modifier.height(2.dp))
          Text(
            text = String.format(Locale.getDefault(), strings.pro.settingsLibraryCountsFmt, audioCount, videoCount),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        Button(
          enabled = !isRescanning,
          onClick = {
            onRescanLibrary()
            scope.launch {
              snackbarHostState.currentSnackbarData?.dismiss()
              snackbarHostState.showSnackbar(strings.pro.settingsRescanSuccess)
            }
          },
          shape = SonvaActionPillShape,
          colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = palette.accentOnPrimary),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("settings_rescan_btn"),
        ) {
          if (isRescanning) {
            CircularProgressIndicator(
              color = palette.accentOnPrimary,
              strokeWidth = 2.dp,
              modifier = Modifier.size(16.dp),
            )
          } else {
            Text(strings.retryBtn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    SonvaSubpageCard(palette = palette) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Timer,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = strings.pro.settingsShortFilterTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = palette.textPrimary,
          )
          Spacer(Modifier.height(2.dp))
          Text(
            text = strings.pro.settingsShortFilterHint,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
      }
      PegelWrapRow(horizontalSpacing = 8.dp, verticalSpacing = 6.dp) {
        listOf(0, 15, 30, 60).forEach { sec ->
          SonvaSettingsChip(
            selected = minAudioDurationSec == sec,
            label = if (sec == 0) {
              strings.pro.settingsShortFilterOff
            } else {
              String.format(Locale.getDefault(), strings.pro.settingsShortFilterSecFmt, sec)
            },
            palette = palette,
            accent = accent,
            testTag = "settings_short_filter_$sec",
            onClick = { onSetMinAudioDurationSec(sec) },
          )
        }
      }
      if (minAudioDurationSec > 0) {
        val statusText = if (hiddenShortClipsCount > 0) {
          String.format(Locale.getDefault(), strings.pro.settingsShortFilterHiddenCountFmt, hiddenShortClipsCount, minAudioDurationSec)
        } else {
          String.format(Locale.getDefault(), strings.pro.settingsShortFilterNoneHidden, minAudioDurationSec)
        }
        SonvaSettingsMiniPill(
          text = statusText,
          palette = palette,
          tint = if (hiddenShortClipsCount > 0) accent else null,
          modifier = Modifier.testTag("settings_short_filter_status"),
        )
      }
    }

    SonvaSubpageCard(palette = palette) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.CleaningServices,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.pro.settingsCacheTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
          Spacer(Modifier.height(2.dp))
          val formattedSize = remember(cacheStats.totalBytes) {
            Formatter.formatShortFileSize(context, cacheStats.totalBytes)
          }
          Text(
            text = String.format(Locale.getDefault(), strings.pro.settingsCacheSizeFmt, formattedSize),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
          )
        }
        OutlinedButton(
          onClick = {
            onClearCache()
            scope.launch {
              snackbarHostState.currentSnackbarData?.dismiss()
              snackbarHostState.showSnackbar(strings.pro.settingsCacheClearedMsg)
            }
          },
          shape = SonvaActionPillShape,
          colors = ButtonDefaults.outlinedButtonColors(containerColor = palette.secondaryButtonFill, contentColor = palette.textPrimary),
          border = BorderStroke(1.dp, palette.cardBorderBrush),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("settings_clear_cache_btn"),
        ) {
          Text(strings.pro.settingsClearCacheBtn, color = accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
      }
    }
  }
}

@Composable
fun PlaybackVideoSettingsScreen(
  playbackBehavior: PlaybackBehaviorSettings,
  onUpdatePlaybackBehavior: (PlaybackBehaviorSettings) -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val accent = MaterialTheme.colorScheme.primary

  SettingsSubpageScaffold(
    title = strings.pro.settingsEntryPlaybackTitle,
    onBack = onBack,
  ) { palette ->
    SonvaSubpageCard(palette = palette) {
      SettingsSwitchRow(
        icon = Icons.Rounded.HeadsetOff,
        title = strings.pro.settingsPauseHeadsetTitle,
        subtitle = strings.pro.settingsPauseHeadsetSubtitle,
        checked = playbackBehavior.pauseOnHeadsetDisconnect,
        palette = palette,
        accent = accent,
        testTag = "settings_pause_headset_switch",
        onCheckedChange = { checked ->
          onUpdatePlaybackBehavior(playbackBehavior.copy(pauseOnHeadsetDisconnect = checked))
        },
      )
    }

    SonvaSubpageCard(palette = palette) {
      SettingsSwitchRow(
        icon = Icons.Rounded.History,
        title = strings.pro.settingsRememberPosTitle,
        subtitle = strings.pro.settingsRememberPosSubtitle,
        checked = playbackBehavior.rememberPlaybackPosition,
        palette = palette,
        accent = accent,
        testTag = "settings_remember_pos_switch",
        onCheckedChange = { checked ->
          onUpdatePlaybackBehavior(playbackBehavior.copy(rememberPlaybackPosition = checked))
        },
      )
    }

    SonvaSubpageCard(palette = palette) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.AspectRatio,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Text(strings.pro.settingsVideoResizeTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
      }
      PegelWrapRow(horizontalSpacing = 8.dp, verticalSpacing = 6.dp) {
        listOf(
          0 to strings.pro.videoResizeFit,
          1 to strings.pro.videoResizeFill,
          2 to strings.pro.videoResizeZoom,
        ).forEach { (idx, label) ->
          SonvaSettingsChip(
            selected = playbackBehavior.defaultVideoResizeMode == idx,
            label = label,
            palette = palette,
            accent = accent,
            testTag = "settings_video_resize_$idx",
            onClick = { onUpdatePlaybackBehavior(playbackBehavior.copy(defaultVideoResizeMode = idx)) },
          )
        }
      }
    }

    SonvaSubpageCard(palette = palette) {
      SettingsSwitchRow(
        icon = Icons.Rounded.ScreenRotation,
        title = strings.pro.settingsVideoAutoRotateTitle,
        subtitle = strings.pro.settingsVideoAutoRotateSubtitle,
        checked = playbackBehavior.videoAutoRotateFullscreen,
        palette = palette,
        accent = accent,
        testTag = "settings_video_autorotate_switch",
        onCheckedChange = { checked ->
          onUpdatePlaybackBehavior(playbackBehavior.copy(videoAutoRotateFullscreen = checked))
        },
      )
    }
  }
}

@Composable
fun PrivacySecuritySettingsScreen(
  vaultLockState: HiddenVaultLockState,
  onSetupVaultPin: suspend (String) -> Boolean,
  onChangeVaultPin: suspend (String, String) -> PinChangeResult,
  onToggleVaultBiometric: (Boolean) -> Unit,
  onOpenHiddenVault: () -> Unit,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val pillFill = sonvaActionPillFill(glass)
  val palette = remember(glass.themeMode, accent) { resolveSettingsChromePalette(glass, accent) }
  val snackbarHostState = remember { SnackbarHostState() }

  var showSetupPinDialog by remember { mutableStateOf(false) }
  var showChangePinDialog by remember { mutableStateOf(false) }

  if (showSetupPinDialog) {
    SetupVaultPinDialog(
      palette = palette,
      accent = accent,
      onDismiss = { showSetupPinDialog = false },
      onConfirmPin = { pin ->
        val ok = onSetupVaultPin(pin)
        if (ok) {
          showSetupPinDialog = false
          snackbarHostState.currentSnackbarData?.dismiss()
          snackbarHostState.showSnackbar(strings.vaultPinUpdatedMsg)
        }
        ok
      },
    )
  }

  if (showChangePinDialog) {
    ChangePinDialog(
      onDismiss = { showChangePinDialog = false },
      onChangePin = onChangeVaultPin,
    )
  }

  SettingsSubpageScaffold(
    title = strings.pro.settingsEntryPrivacyTitle,
    onBack = onBack,
    snackbarHostState = snackbarHostState,
  ) { subPalette ->
    SonvaSubpageCard(palette = subPalette) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Key,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.hiddenVideosTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = subPalette.textPrimary)
          Spacer(Modifier.height(2.dp))
          Text(
            text = if (vaultLockState.isPinConfigured) strings.pro.settingsVaultStatusConfigured else strings.pro.settingsVaultStatusUnset,
            style = MaterialTheme.typography.bodySmall,
            color = subPalette.textSecondary,
          )
        }
        OutlinedButton(
          onClick = {
            if (vaultLockState.isPinConfigured) showChangePinDialog = true else showSetupPinDialog = true
          },
          shape = SonvaActionPillShape,
          colors = ButtonDefaults.outlinedButtonColors(containerColor = subPalette.secondaryButtonFill, contentColor = subPalette.textPrimary),
          border = BorderStroke(1.dp, subPalette.cardBorderBrush),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag("settings_vault_pin_btn"),
        ) {
          Text(
            text = if (vaultLockState.isPinConfigured) strings.vaultChangePinTitle else strings.pro.settingsVaultSetupPinBtn,
            color = accent,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    }

    if (vaultLockState.biometricAvailable && vaultLockState.isPinConfigured) {
      SonvaSubpageCard(palette = subPalette) {
        SettingsSwitchRow(
          icon = Icons.Rounded.Fingerprint,
          title = strings.vaultBiometricToggle,
          subtitle = strings.vaultBiometricSubtitle,
          checked = vaultLockState.biometricEnabled,
          palette = subPalette,
          accent = accent,
          testTag = "settings_vault_biometric_switch",
          onCheckedChange = onToggleVaultBiometric,
        )
      }
    }

    SonvaSubpageCard(palette = subPalette) {
      SettingsRowItem(
        icon = Icons.Rounded.Lock,
        title = strings.pro.settingsVaultOpenBtn,
        subtitle = strings.hiddenVaultSubtitle,
        palette = subPalette,
        testTag = "settings_open_vault_tile",
        onClick = onOpenHiddenVault,
      )
    }
  }
}

@Composable
fun BackupAboutSettingsScreen(
  onExportBackupJson: (suspend () -> String)? = null,
  onImportBackupJson: (suspend (String) -> Boolean)? = null,
  onBack: () -> Unit,
) {
  val strings = LocalSonvaStrings.current
  val glass = LocalSonvaGlass.current
  val accent = MaterialTheme.colorScheme.primary
  val pillFill = sonvaActionPillFill(glass)
  val palette = remember(glass.themeMode, accent) { resolveSettingsChromePalette(glass, accent) }
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var showAboutDialog by remember { mutableStateOf(false) }
  var isPreparingApkShare by remember { mutableStateOf(false) }

  fun launchApkShare() {
    if (isPreparingApkShare) return
    isPreparingApkShare = true
    scope.launch {
      val ok = runCatching {
        val chooserIntent = AppApkShareHelper.prepareShareApkIntent(
          context = context,
          chooserTitle = strings.shareApp,
          versionName = BuildConfig.VERSION_NAME,
        )
        context.startActivity(chooserIntent)
      }.isSuccess
      isPreparingApkShare = false
      if (!ok) {
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(strings.pro.settingsBackupErrorMsg)
      }
    }
  }

  val exportBackupLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    if (uri != null && onExportBackupJson != null) {
      scope.launch {
        val ok = runCatching {
          val payload = onExportBackupJson()
          withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
              out.write(payload.toByteArray(Charsets.UTF_8))
            }
          }
          true
        }.getOrDefault(false)
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
          if (ok) strings.pro.settingsBackupExportSuccess else strings.pro.settingsBackupErrorMsg
        )
      }
    }
  }

  val importBackupLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null && onImportBackupJson != null) {
      scope.launch {
        val ok = runCatching {
          val raw = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
          }
          !raw.isNullOrBlank() && onImportBackupJson(raw)
        }.getOrDefault(false)
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(
          if (ok) strings.pro.settingsBackupImportSuccess else strings.pro.settingsBackupErrorMsg
        )
      }
    }
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      shape = RoundedCornerShape(26.dp),
      containerColor = palette.dialogSurface,
      titleContentColor = palette.textPrimary,
      textContentColor = palette.textSecondary,
      modifier = Modifier.testTag("settings_about_dialog"),
      title = {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = palette.innerPillFill,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
            modifier = Modifier.size(48.dp),
          ) {
            Image(
              painter = painterResource(R.drawable.circle_logo),
              contentDescription = strings.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .padding(4.dp)
                .clip(CircleShape),
            )
          }
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
              text = "SONVA • ${strings.appName}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = palette.textPrimary,
            )
            Text(
              text = String.format(
                Locale.getDefault(),
                strings.pro.settingsAboutVersionFmt,
                BuildConfig.VERSION_NAME,
                BuildConfig.VERSION_CODE,
              ),
              style = MaterialTheme.typography.labelMedium,
              color = accent,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = strings.pro.settingsAboutBody,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary,
          )
          AboutInfoDetailBlock(
            label = strings.pro.settingsAboutPrivacyLabel,
            value = strings.pro.settingsAboutPrivacyValue,
            palette = palette,
            accent = SonvaSuccessGreen,
          )
          AboutInfoDetailBlock(
            label = strings.pro.settingsAboutAudioEngineLabel,
            value = strings.pro.settingsAboutAudioEngineValue,
            palette = palette,
            accent = accent,
          )
          AboutInfoDetailBlock(
            label = strings.pro.settingsAboutFeaturesLabel,
            value = strings.pro.settingsAboutFeaturesValue,
            palette = palette,
            accent = SonvaAuraVioletSoft,
          )
          AboutInfoDetailBlock(
            label = strings.pro.settingsAboutPlatformLabel,
            value = "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) • ${BuildConfig.APPLICATION_ID}",
            palette = palette,
            accent = accent,
          )
          Text(
            text = strings.pro.settingsAboutCopyright,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary.copy(alpha = 0.78f),
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            showAboutDialog = false
            launchApkShare()
          },
          modifier = Modifier.heightIn(min = 48.dp),
        ) { Text(strings.shareApp, color = accent, fontWeight = FontWeight.Bold) }
      },
      dismissButton = {
        TextButton(
          onClick = { showAboutDialog = false },
          modifier = Modifier.heightIn(min = 48.dp),
        ) {
          Text(strings.done, color = palette.textSecondary)
        }
      },
    )
  }

  SettingsSubpageScaffold(
    title = strings.pro.settingsEntryBackupAboutTitle,
    onBack = onBack,
    snackbarHostState = snackbarHostState,
  ) { subPalette ->
    SonvaSubpageCard(palette = subPalette) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        SonvaSettingsIconBadge(
          icon = Icons.Rounded.Backup,
          accent = accent,
          boxSize = 42.dp,
          iconSize = 20.dp,
          cornerRadius = 13.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(strings.pro.settingsBackupTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = subPalette.textPrimary)
          Spacer(Modifier.height(2.dp))
          Text(strings.pro.settingsBackupSubtitle, style = MaterialTheme.typography.bodySmall, color = subPalette.textSecondary)
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          enabled = onExportBackupJson != null,
          onClick = {
            val fileName = "sonva_backup_${System.currentTimeMillis()}.json"
            exportBackupLauncher.launch(fileName)
          },
          colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = subPalette.accentOnPrimary),
          shape = SonvaActionPillShape,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("settings_backup_export_btn"),
        ) {
          Icon(Icons.Rounded.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.pro.settingsExportBackupBtn, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
          enabled = onImportBackupJson != null,
          onClick = {
            importBackupLauncher.launch(arrayOf("application/json", "text/plain"))
          },
          colors = ButtonDefaults.outlinedButtonColors(containerColor = subPalette.secondaryButtonFill, contentColor = subPalette.textPrimary),
          border = BorderStroke(1.dp, subPalette.cardBorderBrush),
          shape = SonvaActionPillShape,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 48.dp)
            .testTag("settings_backup_import_btn"),
        ) {
          Icon(Icons.Rounded.Download, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(strings.pro.settingsImportBackupBtn, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
      }
    }

    SonvaSubpageCard(palette = subPalette) {
      SettingsRowItem(
        icon = Icons.Rounded.Share,
        title = strings.shareApp,
        subtitle = "SONVA • APK",
        palette = subPalette,
        testTag = "settings_share_app_tile",
        isBusy = isPreparingApkShare,
        onClick = { launchApkShare() },
      )
    }

    SonvaSubpageCard(palette = subPalette) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { showAboutDialog = true }
          .padding(vertical = 4.dp, horizontal = 2.dp)
          .testTag("settings_about_tile"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = subPalette.innerPillFill,
            border = BorderStroke(1.dp, accent.copy(alpha = 0.36f)),
            modifier = Modifier.size(48.dp),
          ) {
            Image(
              painter = painterResource(R.drawable.circle_logo),
              contentDescription = strings.appName,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .padding(5.dp)
                .clip(CircleShape),
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = strings.aboutSonva,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = subPalette.textPrimary,
            )
            Spacer(Modifier.height(2.dp))
            Text(
              text = strings.pro.settingsAboutTagline,
              style = MaterialTheme.typography.bodySmall,
              color = subPalette.textSecondary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          SonvaTrailingChevronBadge(palette = subPalette)
        }

        PegelWrapRow(horizontalSpacing = 6.dp, verticalSpacing = 6.dp) {
          SonvaSettingsMiniPill(
            text = String.format(
              Locale.getDefault(),
              strings.pro.settingsAboutVersionFmt,
              BuildConfig.VERSION_NAME,
              BuildConfig.VERSION_CODE,
            ),
            palette = subPalette,
            tint = accent,
          )
          SonvaSettingsMiniPill(
            text = strings.pro.settingsAboutChipDsp,
            palette = subPalette,
          )
          SonvaSettingsMiniPill(
            text = strings.pro.settingsAboutChipOffline,
            palette = subPalette,
            tint = SonvaSuccessGreen,
          )
          SonvaSettingsMiniPill(
            text = strings.pro.settingsAboutChipNoAds,
            palette = subPalette,
          )
        }

        Text(
          text = strings.pro.settingsAboutCopyright,
          style = MaterialTheme.typography.labelSmall,
          color = subPalette.textSecondary.copy(alpha = 0.78f),
        )
      }
    }
  }
}

@Composable
private fun AboutInfoDetailBlock(
  label: String,
  value: String,
  palette: SettingsChromePalette,
  accent: Color,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = palette.innerPillFill,
    border = BorderStroke(1.dp, palette.cardBorderBrush),
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = accent,
      )
      Text(
        text = value,
        style = MaterialTheme.typography.bodySmall,
        color = palette.textPrimary.copy(alpha = 0.90f),
      )
    }
  }
}
