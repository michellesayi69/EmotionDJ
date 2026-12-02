package com.example.emotiondj.utils

import com.google.mlkit.vision.face.Face

object MoodDetector {
    private var lastMood = "Neutral"
    private var lastScore = 0.5f
    private var lastUpdateTime = 0L
    private const val THROTTLE_MS = 5000L

    fun detectMood(face: Face): Pair<String, Float> {
        val now = System.currentTimeMillis()
        if (now - lastUpdateTime < THROTTLE_MS) {
            return Pair(lastMood, lastScore)
        }

        val estimate = MoodCueClassifier.classify(
            smilingProbability = face.smilingProbability,
            leftEyeOpenProbability = face.leftEyeOpenProbability,
            rightEyeOpenProbability = face.rightEyeOpenProbability,
        )

        lastMood = estimate.mood
        lastScore = estimate.score
        lastUpdateTime = now
        return Pair(lastMood, lastScore)
    }
}
