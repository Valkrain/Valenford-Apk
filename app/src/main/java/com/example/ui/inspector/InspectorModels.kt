package com.example.ui.inspector

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.game.data.FishSpeciesMeta
import com.example.game.model.BiomeId
import com.example.game.model.CreatureRarity
import com.example.game.model.EnemyKind
import com.example.game.model.ItemVisuals
import com.example.game.model.SpellDef

sealed interface InspectVisual {
    data class ItemSprite(
        val visuals: ItemVisuals?,
        val templateId: String? = null,
    ) : InspectVisual

    data class SpellSigil(
        val spell: SpellDef,
    ) : InspectVisual

    data class CreatureArt(
        val kind: EnemyKind,
        val rarity: CreatureRarity,
        val habitats: List<BiomeId>,
        val awakeningStage: Int = 0,
        val silhouette: Boolean = false,
    ) : InspectVisual

    data class FishArt(
        val species: FishSpeciesMeta,
    ) : InspectVisual

    data class MonogramBadge(
        val text: String,
        val colorHex: String? = null,
    ) : InspectVisual
}

enum class DetailTone {
    NEUTRAL,
    ACCENT,
    POSITIVE,
    WARNING,
    DANGER,
    MAGIC,
    GOLD,
}

data class DetailBadge(
    val text: String,
    val colorHex: String? = null,
)

data class DetailRow(
    val label: String,
    val value: String,
    val tone: DetailTone = DetailTone.NEUTRAL,
)

data class DetailSection(
    val heading: String,
    val rows: List<DetailRow> = emptyList(),
    val prose: String? = null,
)

data class DetailAction(
    val label: String,
    val isPrimary: Boolean = false,
    val accentColorHex: String? = null,
    val enabled: Boolean = true,
    val dismissOnClick: Boolean = true,
    val testTag: String? = null,
    val onClick: () -> Unit,
)

data class InspectableDetail(
    val title: String,
    val subtitle: String? = null,
    val accentHex: String? = null,
    val visual: InspectVisual? = null,
    val badges: List<DetailBadge> = emptyList(),
    val paragraphs: List<String> = emptyList(),
    val sections: List<DetailSection> = emptyList(),
    val tipOrLore: String? = null,
    val actions: List<DetailAction> = emptyList(),
)

class InspectorController {
    var currentDetail: InspectableDetail? by mutableStateOf(null)
        private set

    fun show(detail: InspectableDetail) {
        currentDetail = detail
    }

    fun dismiss() {
        currentDetail = null
    }
}

val LocalInspectorController = staticCompositionLocalOf<InspectorController> {
    InspectorController()
}
