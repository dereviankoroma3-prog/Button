package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementId
import com.example.data.DontClickUiState
import com.example.data.MoodPhase
import com.example.data.ParticleEvent
import com.example.data.ProgressRepository
import com.example.data.UkrainianPhrases
import com.example.util.FeedbackHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DontClickViewModel(
    private val repository: ProgressRepository,
    private val feedbackHelper: FeedbackHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(DontClickUiState())
    val uiState: StateFlow<DontClickUiState> = _uiState.asStateFlow()

    private var toastJob: Job? = null
    private var comboDecayJob: Job? = null
    private var lastClickTimeMs: Long = 0L
    private var legend101Celebrated: Boolean = false
    private var burstSequence: Long = 0L

    init {
        viewModelScope.launch {
            val saved = repository.progressFlow.first()
            legend101Celebrated = saved.legend101Celebrated
            _uiState.update { state ->
                state.copy(
                    clickCount = saved.clickCount,
                    bestClickCount = saved.bestClickCount,
                    currentPhrase = UkrainianPhrases.phraseForClick(saved.clickCount),
                    mood = MoodPhase.fromClicks(saved.clickCount),
                    unlockedAchievements = saved.unlockedAchievements,
                    soundEnabled = saved.soundEnabled,
                    hapticsEnabled = saved.hapticsEnabled,
                    isLoaded = true
                )
            }
        }
    }

    fun onButtonClick() {
        val current = _uiState.value
        val nextClicks = current.clickCount + 1
        val nextBest = maxOf(current.bestClickCount, nextClicks)
        val nextMood = MoodPhase.fromClicks(nextClicks)
        val nextPhrase = UkrainianPhrases.phraseForClick(nextClicks)

        // Rapid combo tracking for playful UI feedback
        val now = System.currentTimeMillis()
        val nextCombo = if (now - lastClickTimeMs < 650L) current.rapidCombo + 1 else 1
        lastClickTimeMs = now
        comboDecayJob?.cancel()
        comboDecayJob = viewModelScope.launch {
            delay(1100L)
            _uiState.update { it.copy(rapidCombo = 0) }
        }

        // Check newly unlocked achievements
        val newlyUnlocked = AchievementId.entries.filter { achievement ->
            nextClicks >= achievement.targetClicks && achievement !in current.unlockedAchievements
        }
        val nextUnlocked = current.unlockedAchievements + newlyUnlocked

        // Determine playful dodge offset on specific trickster clicks (always easily tappable!)
        val (dodgeX, dodgeY) = computeDodgeOffset(nextClicks)
        val scaleBias = computeScaleBias(nextClicks)
        val shake = when {
            nextClicks == 101 -> 1.0f
            nextClicks == 100 -> 0.8f
            nextClicks >= 80 -> 0.7f
            nextClicks >= 50 -> 0.45f
            nextClicks >= 25 -> 0.25f
            else -> 0.1f
        }

        val showLegendModal = nextClicks == 101 && !legend101Celebrated
        if (nextClicks == 101) {
            legend101Celebrated = true
        }

        burstSequence += 1L
        val burst = ParticleEvent(
            id = burstSequence,
            clickCount = nextClicks,
            isVictoryBurst = nextClicks == 100,
            isLegendBurst = nextClicks == 101
        )

        feedbackHelper.playClickFeedback(
            clickCount = nextClicks,
            soundEnabled = current.soundEnabled,
            hapticsEnabled = current.hapticsEnabled
        )

        _uiState.update {
            it.copy(
                clickCount = nextClicks,
                bestClickCount = nextBest,
                currentPhrase = nextPhrase,
                mood = nextMood,
                unlockedAchievements = nextUnlocked,
                showLegend101Dialog = it.showLegend101Dialog || showLegendModal,
                buttonDodgeX = dodgeX,
                buttonDodgeY = dodgeY,
                buttonScaleBias = scaleBias,
                shakeIntensity = shake,
                rapidCombo = nextCombo,
                latestBurst = burst
            )
        }

        // Show milestone toast for non-101 achievements (101 gets the full hero celebration dialog!)
        val toastCandidate = newlyUnlocked.lastOrNull { it != AchievementId.LEGEND_101 }
        if (toastCandidate != null) {
            showAchievementToast(toastCandidate)
        } else if (nextClicks == 101 && !showLegendModal) {
            showAchievementToast(AchievementId.LEGEND_101)
        }

        viewModelScope.launch {
            repository.saveClickState(
                clickCount = nextClicks,
                bestClickCount = nextBest,
                unlockedAchievements = nextUnlocked,
                legend101Celebrated = legend101Celebrated
            )
        }
    }

    private fun computeDodgeOffset(clicks: Int): Pair<Float, Float> = when (clicks) {
        35 -> Pair(36f, -14f)
        36 -> Pair(-32f, 12f)
        53 -> Pair(-40f, -16f)
        54 -> Pair(38f, 10f)
        77 -> Pair(42f, -18f)
        78 -> Pair(-42f, -12f)
        94 -> Pair(28f, 16f)
        95 -> Pair(-28f, -12f)
        else -> Pair(0f, 0f)
    }

    private fun computeScaleBias(clicks: Int): Float = when {
        clicks == 100 || clicks == 101 -> 1.05f
        clicks == 99 -> 1.08f
        clicks in listOf(44, 66, 88) -> 0.93f
        else -> 1.0f
    }

    private fun showAchievementToast(achievement: AchievementId) {
        toastJob?.cancel()
        _uiState.update { it.copy(toastAchievement = achievement) }
        toastJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(toastAchievement = null) }
        }
    }

    fun dismissToast() {
        toastJob?.cancel()
        _uiState.update { it.copy(toastAchievement = null) }
    }

    fun openAchievementsSheet() {
        _uiState.update { it.copy(showAchievementsSheet = true) }
    }

    fun closeAchievementsSheet() {
        _uiState.update { it.copy(showAchievementsSheet = false) }
    }

    fun openLegend101Dialog() {
        _uiState.update { it.copy(showLegend101Dialog = true) }
    }

    fun dismissLegend101Dialog() {
        _uiState.update { it.copy(showLegend101Dialog = false) }
    }

    fun requestReset() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun cancelReset() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmReset() {
        toastJob?.cancel()
        comboDecayJob?.cancel()
        _uiState.update {
            it.copy(
                clickCount = 0,
                currentPhrase = UkrainianPhrases.phraseForClick(0),
                mood = MoodPhase.CALM,
                showResetDialog = false,
                toastAchievement = null,
                buttonDodgeX = 0f,
                buttonDodgeY = 0f,
                buttonScaleBias = 1f,
                shakeIntensity = 0f,
                rapidCombo = 0
            )
        }
        viewModelScope.launch {
            repository.resetClicksOnly()
        }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        _uiState.update { it.copy(soundEnabled = next) }
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        _uiState.update { it.copy(hapticsEnabled = next) }
        viewModelScope.launch { repository.setHapticsEnabled(next) }
    }

    override fun onCleared() {
        super.onCleared()
        feedbackHelper.release()
    }

    class Factory(
        private val repository: ProgressRepository,
        private val feedbackHelper: FeedbackHelper
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DontClickViewModel(repository, feedbackHelper) as T
        }
    }
}
