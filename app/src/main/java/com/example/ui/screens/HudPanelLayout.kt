package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.theme.*
import kotlin.math.roundToInt

enum class HudPanelId(
    val key: String,
    val defaultX: Float,
    val defaultY: Float,
    val defaultMinimized: Boolean,
) {
    VITALS("vitals", 0.0f, 0.0f, true),
    MINIMAP("minimap", 1.0f, 0.0f, true),
    SKILL("skill", 0.0f, 0.14f, true),
    COMPANION("companion", 1.0f, 0.14f, true),
    ALERTS("alerts", 0.5f, 0.28f, true),
    STATUS("status", 0.5f, 1.0f, false),
    TUTORIAL("tutorial", 0.5f, 0.45f, false),
}

data class HudPanelState(
    val xFraction: Float,
    val yFraction: Float,
    val minimized: Boolean,
    val zIndex: Float = 1f,
)

class HudLayoutController(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private var zCounter = 10f

    val panels = mutableStateMapOf<HudPanelId, HudPanelState>()
    var dockCollapsed by mutableStateOf(prefs.getBoolean(KEY_DOCK_COLLAPSED, false))
        private set
    var combatBeltExpanded by mutableStateOf(false)
        private set

    init {
        HudPanelId.entries.forEach { id ->
            val x = prefs.getFloat("${id.key}_x", id.defaultX).coerceIn(0f, 1f)
            val y = prefs.getFloat("${id.key}_y", id.defaultY).coerceIn(0f, 1f)
            val min = prefs.getBoolean("${id.key}_min", id.defaultMinimized)
            panels[id] = HudPanelState(x, y, min, zIndex = id.ordinal.toFloat() + 1f)
        }
    }

    fun stateFor(id: HudPanelId): HudPanelState =
        panels[id] ?: HudPanelState(id.defaultX, id.defaultY, id.defaultMinimized)

    fun bringToFront(id: HudPanelId) {
        zCounter += 1f
        val cur = stateFor(id)
        panels[id] = cur.copy(zIndex = zCounter)
    }

    fun setMinimized(id: HudPanelId, minimized: Boolean) {
        zCounter += 1f
        val cur = stateFor(id)
        panels[id] = cur.copy(minimized = minimized, zIndex = zCounter)
        prefs.edit().putBoolean("${id.key}_min", minimized).apply()
    }

    fun setPosition(id: HudPanelId, xFraction: Float, yFraction: Float, persist: Boolean = false) {
        val cur = stateFor(id)
        val cx = xFraction.coerceIn(0f, 1f)
        val cy = yFraction.coerceIn(0f, 1f)
        panels[id] = cur.copy(xFraction = cx, yFraction = cy)
        if (persist) {
            prefs.edit()
                .putFloat("${id.key}_x", cx)
                .putFloat("${id.key}_y", cy)
                .apply()
        }
    }

    fun toggleDockCollapsed() {
        dockCollapsed = !dockCollapsed
        prefs.edit().putBoolean(KEY_DOCK_COLLAPSED, dockCollapsed).apply()
    }

    fun setDockCollapsedValue(collapsed: Boolean) {
        dockCollapsed = collapsed
        prefs.edit().putBoolean(KEY_DOCK_COLLAPSED, collapsed).apply()
    }

    fun toggleCombatBelt() {
        combatBeltExpanded = !combatBeltExpanded
    }

    fun minimizeAll() {
        val editor = prefs.edit()
        HudPanelId.entries.forEach { id ->
            val cur = stateFor(id)
            panels[id] = cur.copy(minimized = true)
            editor.putBoolean("${id.key}_min", true)
        }
        combatBeltExpanded = false
        editor.apply()
    }

    fun expandAll() {
        val editor = prefs.edit()
        HudPanelId.entries.forEach { id ->
            val cur = stateFor(id)
            panels[id] = cur.copy(minimized = false)
            editor.putBoolean("${id.key}_min", false)
        }
        editor.apply()
    }

    fun resetAll() {
        val editor = prefs.edit().clear()
        HudPanelId.entries.forEach { id ->
            panels[id] = HudPanelState(id.defaultX, id.defaultY, id.defaultMinimized, zIndex = id.ordinal.toFloat() + 1f)
        }
        dockCollapsed = false
        combatBeltExpanded = false
        editor.apply()
    }

    companion object {
        private const val PREFS_NAME = "valenford_hud_layout_v2"
        private const val KEY_DOCK_COLLAPSED = "dock_collapsed"
    }
}

@Composable
fun rememberHudLayoutController(): HudLayoutController {
    val context = LocalContext.current
    return remember(context) { HudLayoutController(context.applicationContext) }
}

@Composable
fun FloatingHudPanel(
    id: HudPanelId,
    title: String,
    controller: HudLayoutController,
    containerWidthPx: Float,
    containerHeightPx: Float,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    minimizedContent: @Composable RowScope.() -> Unit,
    expandedContent: @Composable ColumnScope.() -> Unit,
) {
    val t = LocalUiTokens.current
    val state = controller.stateFor(id)
    var panelSize by remember { mutableStateOf(IntSize.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    val availW = (containerWidthPx - panelSize.width).coerceAtLeast(0f)
    val availH = (containerHeightPx - panelSize.height).coerceAtLeast(0f)
    val offsetX = (state.xFraction * availW).roundToInt()
    val offsetY = (state.yFraction * availH).roundToInt()

    val latestAvailW by rememberUpdatedState(availW)
    val latestAvailH by rememberUpdatedState(availH)
    val latestState by rememberUpdatedState(state)

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }

    val borderCol = when {
        isDragging -> accentColor ?: t.accent
        accentColor != null -> accentColor.copy(alpha = 0.65f)
        else -> t.borderStrong
    }

    val dragModifier = Modifier.pointerInput(id) {
        detectDragGestures(
            onDragStart = {
                isDragging = true
                controller.bringToFront(id)
                dragX = latestState.xFraction * latestAvailW
                dragY = latestState.yFraction * latestAvailH
            },
            onDragEnd = {
                isDragging = false
                val fx = if (latestAvailW > 0.5f) dragX / latestAvailW else latestState.xFraction
                val fy = if (latestAvailH > 0.5f) dragY / latestAvailH else latestState.yFraction
                controller.setPosition(id, fx, fy, persist = true)
            },
            onDragCancel = {
                isDragging = false
                val fx = if (latestAvailW > 0.5f) dragX / latestAvailW else latestState.xFraction
                val fy = if (latestAvailH > 0.5f) dragY / latestAvailH else latestState.yFraction
                controller.setPosition(id, fx, fy, persist = true)
            },
            onDrag = { change, dragAmount ->
                change.consume()
                dragX = (dragX + dragAmount.x).coerceIn(0f, latestAvailW)
                dragY = (dragY + dragAmount.y).coerceIn(0f, latestAvailH)
                val fx = if (latestAvailW > 0.5f) dragX / latestAvailW else latestState.xFraction
                val fy = if (latestAvailH > 0.5f) dragY / latestAvailH else latestState.yFraction
                controller.setPosition(id, fx, fy, persist = false)
            },
        )
    }

    Box(
        modifier = modifier
            .zIndex(if (isDragging) 999f else state.zIndex)
            .offset { IntOffset(offsetX, offsetY) }
            .onSizeChanged { panelSize = it }
            .testTag("hud_panel_${id.key}"),
    ) {
        if (state.minimized) {
            RpgHudSurface(
                modifier = dragModifier
                    .defaultMinSize(minHeight = 40.dp),
                backgroundColor = t.bgHud.copy(alpha = 0.90f),
                borderColor = borderCol,
                borderWidth = if (isDragging) 2.dp else 1.2.dp,
                accented = isDragging || accentColor != null,
            ) {
                Row(
                    modifier = Modifier
                        .clickable { controller.setMinimized(id, false) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("hud_panel_${id.key}_expand"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.DragIndicator,
                        contentDescription = "Drag to move $title",
                        tint = t.textDim,
                        modifier = Modifier.size(15.dp),
                    )
                    minimizedContent()
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = "Expand $title",
                        tint = t.textSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            RpgHudSurface(
                backgroundColor = t.bgHud.copy(alpha = 0.93f),
                borderColor = borderCol,
                borderWidth = if (isDragging) 2.dp else 1.2.dp,
                accented = isDragging || accentColor != null,
            ) {
                Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                    // Draggable header bar with minimize button
                    Row(
                        modifier = dragModifier
                            .fillMaxWidth()
                            .background(t.bgElevated.copy(alpha = 0.72f))
                            .padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DragIndicator,
                            contentDescription = "Drag to relocate $title",
                            tint = if (isDragging) t.accent else t.textMuted,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = title,
                            color = accentColor?.let { readableInkColor(it, t.isLightSurface) } ?: t.accentText,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clickable { controller.setMinimized(id, true) }
                                .testTag("hud_panel_${id.key}_minimize"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.ExpandLess,
                                contentDescription = "Minimize $title",
                                tint = t.textSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        content = expandedContent,
                    )
                }
            }
        }
    }
}
