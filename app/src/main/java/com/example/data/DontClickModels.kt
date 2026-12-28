package com.example.data

import androidx.annotation.StringRes
import com.example.R

enum class MoodPhase(
    @param:StringRes val labelRes: Int,
    val emoji: String,
    @param:StringRes val buttonLabelRes: Int
) {
    CALM(R.string.mood_calm, "🙂", R.string.button_label_default),
    CURIOUS(R.string.mood_curious, "🤨", R.string.button_label_default),
    ANNOYED(R.string.mood_annoyed, "😠", R.string.button_label_stop),
    TRICKSTER(R.string.mood_trickster, "😏", R.string.button_label_please),
    PANIC(R.string.mood_panic, "😱", R.string.button_label_surrender),
    VICTORY(R.string.mood_victory, "🏆", R.string.button_label_won),
    LEGEND(R.string.mood_legend, "👑", R.string.button_label_101);

    companion object {
        fun fromClicks(clicks: Int): MoodPhase = when {
            clicks >= 101 -> LEGEND
            clicks == 100 -> VICTORY
            clicks >= 80 -> PANIC
            clicks >= 50 -> TRICKSTER
            clicks >= 25 -> ANNOYED
            clicks >= 8 -> CURIOUS
            else -> CALM
        }
    }
}

enum class AchievementId(
    val key: String,
    val title: String,
    val description: String,
    val targetClicks: Int,
    val isSecret: Boolean = false
) {
    FIRST_CLICK(
        key = "first_click",
        title = "Перша помилка",
        description = "Ти не втримався вже з першої секунди.",
        targetClicks = 1
    ),
    STUBBORN(
        key = "stubborn_25",
        title = "Впертий",
        description = "25 кліків всупереч усім попередженням.",
        targetClicks = 25
    ),
    HALFWAY(
        key = "halfway_50",
        title = "Половина шляху",
        description = "50 разів проігнорував кнопку. Вражає!",
        targetClicks = 50
    ),
    UNSTOPPABLE(
        key = "unstoppable_80",
        title = "Невгамовний",
        description = "80 кліків! У кнопки вже закінчуються нерви.",
        targetClicks = 80
    ),
    WINNER_100(
        key = "winner_100",
        title = "Переможець",
        description = "100 кліків! Кнопка здалася: «Все, ти виграв!»",
        targetClicks = 100
    ),
    LEGEND_101(
        key = "legend_101",
        title = "Клікнути 101 раз",
        description = "Секретна ачівка! Ти натиснув ще раз навіть після перемоги.",
        targetClicks = 101,
        isSecret = true
    );

    companion object {
        fun fromKey(key: String): AchievementId? = entries.find { it.key == key }
    }
}

data class ParticleEvent(
    val id: Long,
    val clickCount: Int,
    val isVictoryBurst: Boolean = false,
    val isLegendBurst: Boolean = false
)

data class DontClickUiState(
    val clickCount: Int = 0,
    val bestClickCount: Int = 0,
    val currentPhrase: String = UkrainianPhrases.phraseForClick(0),
    val mood: MoodPhase = MoodPhase.CALM,
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val showAchievementsSheet: Boolean = false,
    val showResetDialog: Boolean = false,
    val showLegend101Dialog: Boolean = false,
    val toastAchievement: AchievementId? = null,
    val buttonDodgeX: Float = 0f,
    val buttonDodgeY: Float = 0f,
    val buttonScaleBias: Float = 1f,
    val shakeIntensity: Float = 0f,
    val rapidCombo: Int = 0,
    val latestBurst: ParticleEvent? = null,
    val isLoaded: Boolean = false
) {
    val progressFraction: Float
        get() = (clickCount.coerceIn(0, 100) / 100f)

    val resistancePercent: Int
        get() = (100 - clickCount).coerceAtLeast(0)
}
