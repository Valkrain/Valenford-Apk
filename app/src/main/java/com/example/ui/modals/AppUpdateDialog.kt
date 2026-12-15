package com.example.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.update.AppUpdateChecker
import com.example.game.update.AvailableAppUpdate
import com.example.ui.theme.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AppUpdateDialog(
    update: AvailableAppUpdate,
    onDismiss: () -> Unit,
) {
    val t = LocalUiTokens.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf<Float?>(0f) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val cancelAndDismiss = {
        downloadJob?.cancel()
        downloadJob = null
        isDownloading = false
        onDismiss()
    }

    BackHandler { cancelAndDismiss() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.76f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .testTag("app_update_dialog"),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, RpgColors.Gold.copy(alpha = 0.8f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.SystemUpdate,
                        contentDescription = stringResource(R.string.app_update_icon_cd),
                        tint = RpgColors.Gold,
                        modifier = Modifier.size(26.dp),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = t.formatTitle(stringResource(R.string.app_update_title)),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = update.releaseTitle,
                            color = RpgColors.Gold,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                    }
                    IconButton(
                        onClick = cancelAndDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("app_update_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = stringResource(R.string.app_update_close_cd),
                            tint = t.textSecondary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (update.tagName.isNotBlank()) {
                        RpgChipBadge(update.tagName, RpgColors.Gold)
                    }
                    RpgChipBadge(
                        stringResource(R.string.app_update_published_badge, update.formattedUpdatedAt),
                        RpgColors.Cyan,
                    )
                }

                if (isDownloading) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        val progressValue = downloadProgress
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.app_update_downloading_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = t.textPrimary,
                            )
                            Text(
                                text = if (progressValue != null) "${progressValue.roundToInt()}%" else "…",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                color = RpgColors.Gold,
                            )
                        }
                        if (progressValue != null) {
                            LinearProgressIndicator(
                                progress = { (progressValue / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = RpgColors.Gold,
                                trackColor = t.bgSurface,
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                                color = RpgColors.Gold,
                                trackColor = t.bgSurface,
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.app_update_description),
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textPrimary,
                    )
                    Text(
                        text = stringResource(R.string.app_update_browser_note),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = t.textSecondary,
                    )
                }

                errorMessage?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = RpgColors.Orange,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RpgOutlineButton(
                        text = stringResource(
                            if (isDownloading) R.string.app_update_cancel_button else R.string.app_update_later_button
                        ),
                        onClick = {
                            if (isDownloading) {
                                downloadJob?.cancel()
                                downloadJob = null
                                isDownloading = false
                                downloadProgress = 0f
                            } else {
                                onDismiss()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("app_update_later_button"),
                    )
                    RpgPrimaryButton(
                        text = stringResource(
                            if (isDownloading) R.string.app_update_downloading_button else R.string.app_update_now_button
                        ),
                        enabled = !isDownloading,
                        onClick = {
                            if (isDownloading) return@RpgPrimaryButton
                            isDownloading = true
                            downloadProgress = 0f
                            errorMessage = null
                            downloadJob = scope.launch {
                                try {
                                    AppUpdateChecker.downloadAndInstallApk(
                                        context = context,
                                        downloadUrl = update.downloadUrl,
                                        onProgress = { p -> downloadProgress = p },
                                        onError = { err -> errorMessage = err },
                                    )
                                } finally {
                                    isDownloading = false
                                    downloadJob = null
                                }
                            }
                        },
                        accentColor = RpgColors.Gold,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("app_update_now_button"),
                    )
                }
            }
        }
    }
}
