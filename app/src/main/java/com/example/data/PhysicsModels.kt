package com.example.data

enum class GradeLevel(
    val code: String,
    val shortLabel: String,
    val fullLabel: String,
) {
    ALL("all", "Все", "Все классы"),
    GRADE_7("7", "7 кл", "7 класс"),
    GRADE_8("8", "8 кл", "8 класс"),
    GRADE_9("9", "9 ОГЭ", "9 класс (ОГЭ)"),
    GRADE_11("11", "11 ЕГЭ", "11 класс (ЕГЭ)");

    companion object {
        fun fromCode(code: String): GradeLevel =
            entries.firstOrNull { it.code == code } ?: ALL
    }
}

enum class TrainingMode(val title: String) {
    CHOICE("Выбор формулы"),
    BUILDER("Сборка формулы"),
    EXPRESS("Экспресс-тест"),
    MISTAKES("Работа над ошибками"),
}

data class FormulaItem(
    val id: String,
    val grade: GradeLevel,
    val topic: String,
    val title: String,
    val question: String,
    val options: List<String>,
    val correctFormula: String,
    val builderTokens: List<String>,
    val distractorTokens: List<String>,
    val siUnits: String,
    val explanation: String,
    val commonMistake: String,
    val example: String,
)

data class TopicStats(
    val topic: String,
    val correct: Int,
    val total: Int,
) {
    val accuracyPercent: Int
        get() = if (total == 0) 0 else ((correct.toFloat() / total) * 100f).toInt()
}

data class UserProgress(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalAnswered: Int = 0,
    val totalCorrect: Int = 0,
    val topicStats: Map<String, TopicStats> = emptyMap(),
    val mistakeIds: Set<String> = emptySet(),
    val selectedGradeCode: String = GradeLevel.ALL.code,
) {
    val overallAccuracyPercent: Int
        get() = if (totalAnswered == 0) 0 else ((totalCorrect.toFloat() / totalAnswered) * 100f).toInt()
}

data class ExpressCardResult(
    val item: FormulaItem,
    val isCorrect: Boolean,
    val userAnswer: String,
)
