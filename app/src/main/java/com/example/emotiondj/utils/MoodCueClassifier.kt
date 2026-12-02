package com.example.emotiondj.utils

/**
 * Maps ML Kit facial-expression attributes to an experimental playlist category.
 *
 * These thresholds are heuristic UI rules. They do not measure or diagnose a
 * person's actual emotional state, and [score] is not a calibrated probability.
 */
data class MoodCueEstimate(
    val mood: String,
    val score: Float,
)

object MoodCueClassifier {
    fun classify(
        smilingProbability: Float?,
        leftEyeOpenProbability: Float?,
        rightEyeOpenProbability: Float?,
    ): MoodCueEstimate {
        val smile = (smilingProbability ?: 0.0f).coerceIn(0.0f, 1.0f)
        val leftEyeOpen = (leftEyeOpenProbability ?: 0.5f).coerceIn(0.0f, 1.0f)
        val rightEyeOpen = (rightEyeOpenProbability ?: 0.5f).coerceIn(0.0f, 1.0f)
        val eyeOpenAverage = (leftEyeOpen + rightEyeOpen) / 2.0f

        val mood = when {
            smile > 0.7f -> "Happy"
            smile < 0.2f && eyeOpenAverage < 0.4f -> "Tired"
            smile < 0.2f && eyeOpenAverage > 0.5f -> "Sad"
            smile < 0.3f && eyeOpenAverage > 0.7f -> "Focused"
            smile in 0.2f..0.4f && eyeOpenAverage in 0.5f..0.7f -> "Calm"
            else -> "Neutral"
        }

        val score = when (mood) {
            "Happy" -> smile
            "Tired" -> 1.0f - eyeOpenAverage
            "Sad" -> 1.0f - smile
            "Focused" -> eyeOpenAverage
            "Calm" -> (0.5f + (0.5f - kotlin.math.abs(smile - 0.3f)))
                .coerceIn(0.5f, 0.9f)
            else -> 0.6f
        }.coerceIn(0.0f, 1.0f)

        return MoodCueEstimate(mood, score)
    }
}
