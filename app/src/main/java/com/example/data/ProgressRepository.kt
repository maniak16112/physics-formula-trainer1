package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ProgressRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadProgress(): UserProgress {
        val raw = prefs.getString(KEY_PROGRESS_JSON, null) ?: return UserProgress()
        return runCatching {
            val obj = JSONObject(raw)
            val statsObj = obj.optJSONObject("topicStats") ?: JSONObject()
            val statsMap = mutableMapOf<String, TopicStats>()
            statsObj.keys().forEach { topic ->
                val t = statsObj.getJSONObject(topic)
                statsMap[topic] = TopicStats(
                    topic = topic,
                    correct = t.optInt("correct", 0),
                    total = t.optInt("total", 0),
                )
            }
            val mistakesArr = obj.optJSONArray("mistakeIds") ?: JSONArray()
            val mistakes = mutableSetOf<String>()
            for (i in 0 until mistakesArr.length()) {
                mistakes.add(mistakesArr.getString(i))
            }
            UserProgress(
                currentStreak = obj.optInt("currentStreak", 0),
                bestStreak = obj.optInt("bestStreak", 0),
                totalAnswered = obj.optInt("totalAnswered", 0),
                totalCorrect = obj.optInt("totalCorrect", 0),
                topicStats = statsMap,
                mistakeIds = mistakes,
                selectedGradeCode = obj.optString("selectedGradeCode", GradeLevel.ALL.code),
            )
        }.getOrDefault(UserProgress())
    }

    fun saveProgress(progress: UserProgress) {
        val statsObj = JSONObject()
        progress.topicStats.forEach { (topic, stats) ->
            statsObj.put(
                topic,
                JSONObject()
                    .put("correct", stats.correct)
                    .put("total", stats.total)
            )
        }
        val mistakesArr = JSONArray()
        progress.mistakeIds.forEach { mistakesArr.put(it) }

        val root = JSONObject()
            .put("currentStreak", progress.currentStreak)
            .put("bestStreak", progress.bestStreak)
            .put("totalAnswered", progress.totalAnswered)
            .put("totalCorrect", progress.totalCorrect)
            .put("topicStats", statsObj)
            .put("mistakeIds", mistakesArr)
            .put("selectedGradeCode", progress.selectedGradeCode)

        prefs.edit().putString(KEY_PROGRESS_JSON, root.toString()).apply()
    }

    fun clearProgress() {
        prefs.edit().remove(KEY_PROGRESS_JSON).apply()
    }

    companion object {
        private const val PREFS_NAME = "physformula_local_storage"
        private const val KEY_PROGRESS_JSON = "user_progress_v1"
    }
}
