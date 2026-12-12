package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.LORE_BOOKS
import com.example.game.data.getSkillDisplayName
import com.example.ui.theme.*

@Composable
fun LoreBookModal(
    bookId: String?,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val book = LORE_BOOKS[bookId ?: "book_valenford_founding"] ?: LORE_BOOKS.values.first()
    var pageIdx by remember(book.id) { mutableIntStateOf(0) }
    val clampedPage = pageIdx.coerceIn(0, (book.pages.size - 1).coerceAtLeast(0))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .heightIn(max = 580.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle(book.title),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "By ${book.author} · ${book.location}",
                            color = t.accentText,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("lore_book_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Book", tint = t.textSecondary)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RpgChipBadge("Insight: ${getSkillDisplayName(book.insightSkill)}", RpgColors.EmeraldLight)
                    RpgChipBadge("Page ${clampedPage + 1} / ${book.pages.size}", RpgColors.Gold)
                }

                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    elevated = true,
                    accentBorder = true,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = book.pages.getOrElse(clampedPage) { "" },
                            color = t.textPrimary,
                            fontFamily = JakartaFamily,
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                        )
                        if (clampedPage == book.pages.lastIndex && (book.unlocksChronicleId != null || book.unlocksRumorId != null)) {
                            HorizontalDivider(color = t.accentBorder.copy(alpha = 0.35f))
                            Text(
                                text = "Recorded in your Lore & Compendium journal.",
                                color = RpgColors.Gold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RpgOutlineButton(
                        text = "Previous",
                        enabled = clampedPage > 0,
                        compact = true,
                        onClick = { pageIdx = (clampedPage - 1).coerceAtLeast(0) },
                        modifier = Modifier.testTag("lore_book_prev_page"),
                    )
                    if (clampedPage < book.pages.lastIndex) {
                        RpgPrimaryButton(
                            text = "Next Page",
                            compact = true,
                            onClick = { pageIdx = clampedPage + 1 },
                            modifier = Modifier.testTag("lore_book_next_page"),
                        )
                    } else {
                        RpgPrimaryButton(
                            text = "Close Book",
                            compact = true,
                            onClick = onClose,
                            modifier = Modifier.testTag("lore_book_done_button"),
                        )
                    }
                }
            }
        }
    }
}
