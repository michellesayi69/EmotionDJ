package com.example.emotiondj.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoodCueClassifierTest {
    @Test
    fun smileAboveThresholdMapsToHappy() {
        val result = MoodCueClassifier.classify(0.8f, 0.8f, 0.8f)
        assertEquals("Happy", result.mood)
        assertEquals(0.8f, result.score, 0.0001f)
    }

    @Test
    fun lowSmileAndClosedEyesMapToTired() {
        val result = MoodCueClassifier.classify(0.1f, 0.3f, 0.3f)
        assertEquals("Tired", result.mood)
        assertEquals(0.7f, result.score, 0.0001f)
    }

    @Test
    fun lowSmileAndOpenEyesMapToSad() {
        val result = MoodCueClassifier.classify(0.1f, 0.8f, 0.8f)
        assertEquals("Sad", result.mood)
        assertEquals(0.9f, result.score, 0.0001f)
    }

    @Test
    fun moderateSmileAndVeryOpenEyesMapToFocused() {
        val result = MoodCueClassifier.classify(0.25f, 0.8f, 0.8f)
        assertEquals("Focused", result.mood)
        assertEquals(0.8f, result.score, 0.0001f)
    }

    @Test
    fun moderateSmileAndEyeOpeningMapToCalm() {
        val result = MoodCueClassifier.classify(0.3f, 0.6f, 0.6f)
        assertEquals("Calm", result.mood)
        assertEquals(0.9f, result.score, 0.0001f)
    }

    @Test
    fun unmatchedCuesMapToNeutral() {
        val result = MoodCueClassifier.classify(0.5f, 0.8f, 0.8f)
        assertEquals("Neutral", result.mood)
        assertEquals(0.6f, result.score, 0.0001f)
    }

    @Test
    fun missingAttributesUseDocumentedDefaults() {
        val result = MoodCueClassifier.classify(null, null, null)
        assertEquals("Neutral", result.mood)
        assertEquals(0.6f, result.score, 0.0001f)
    }

    @Test
    fun nonFiniteProbabilitiesUseSafeDefaults() {
        val result = MoodCueClassifier.classify(
            Float.NaN,
            Float.POSITIVE_INFINITY,
            Float.NEGATIVE_INFINITY,
        )
        assertEquals("Neutral", result.mood)
        assertEquals(0.6f, result.score, 0.0001f)
    }

    @Test
    fun thresholdBoundaryValuesDoNotAccidentallyCrossStrictRules() {
        val result = MoodCueClassifier.classify(0.7f, 0.8f, 0.8f)
        assertEquals("Neutral", result.mood)
    }

    @Test
    fun outOfRangeProbabilitiesAreClampedAndScoreStaysBounded() {
        val result = MoodCueClassifier.classify(2.0f, -1.0f, 3.0f)
        assertEquals("Happy", result.mood)
        assertTrue(result.score in 0.0f..1.0f)
    }
}
