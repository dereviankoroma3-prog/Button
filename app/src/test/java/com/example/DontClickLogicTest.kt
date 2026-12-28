package com.example

import com.example.data.AchievementId
import com.example.data.MoodPhase
import com.example.data.UkrainianPhrases
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DontClickLogicTest {

    @Test
    fun click100And101ReturnExpectedMessages() {
        assertEquals("Все, ти виграв!", UkrainianPhrases.phraseForClick(100))
        val phrase101 = UkrainianPhrases.phraseForClick(101)
        assertTrue(phrase101.contains("101"))
    }

    @Test
    fun first101PhrasesAreUniqueAndNonBlank() {
        val phrases = (0..101).map { UkrainianPhrases.phraseForClick(it) }
        assertTrue(phrases.all { it.isNotBlank() })
        assertEquals(phrases.size, phrases.toSet().size)
    }

    @Test
    fun moodPhasesTransitionAtMilestones() {
        assertEquals(MoodPhase.CALM, MoodPhase.fromClicks(0))
        assertEquals(MoodPhase.CURIOUS, MoodPhase.fromClicks(10))
        assertEquals(MoodPhase.ANNOYED, MoodPhase.fromClicks(25))
        assertEquals(MoodPhase.TRICKSTER, MoodPhase.fromClicks(55))
        assertEquals(MoodPhase.PANIC, MoodPhase.fromClicks(90))
        assertEquals(MoodPhase.VICTORY, MoodPhase.fromClicks(100))
        assertEquals(MoodPhase.LEGEND, MoodPhase.fromClicks(101))
    }

    @Test
    fun secretAchievementExistsForClick101() {
        assertEquals(101, AchievementId.LEGEND_101.targetClicks)
        assertEquals("Клікнути 101 раз", AchievementId.LEGEND_101.title)
        assertTrue(AchievementId.LEGEND_101.isSecret)
    }
}
