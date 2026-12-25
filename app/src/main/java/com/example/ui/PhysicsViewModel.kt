package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.ExpressCardResult
import com.example.data.FormulaItem
import com.example.data.GradeLevel
import com.example.data.PhysicsFormulaBank
import com.example.data.ProgressRepository
import com.example.data.TopicStats
import com.example.data.TrainingMode
import com.example.data.UserProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

enum class AppTab {
    HOME,
    MISTAKES,
    PROGRESS,
}

data class BuilderToken(
    val id: Int,
    val text: String,
)

data class TrainingSessionState(
    val mode: TrainingMode,
    val queue: List<FormulaItem>,
    val currentIndex: Int = 0,
    val isExpressMode: Boolean = false,
    // Choice mode
    val shuffledOptions: List<String> = emptyList(),
    val selectedOption: String? = null,
    // Builder mode
    val availableTokens: List<BuilderToken> = emptyList(),
    val assembledTokens: List<BuilderToken> = emptyList(),
    // Answer / Error review lock
    val hasAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val errorReviewChecked: Boolean = false,
    // Results (Express / Mistakes / Session end)
    val results: List<ExpressCardResult> = emptyList(),
    val isFinished: Boolean = false,
) {
    val currentItem: FormulaItem?
        get() = queue.getOrNull(currentIndex)

    val isBuilderQuestion: Boolean
        get() = mode == TrainingMode.BUILDER ||
            (mode == TrainingMode.EXPRESS && currentIndex % 3 == 2)
}

data class PhysicsUiState(
    val allFormulas: List<FormulaItem> = emptyList(),
    val activeTab: AppTab = AppTab.HOME,
    val selectedGrade: GradeLevel = GradeLevel.ALL,
    val selectedTopic: String? = null,
    val progress: UserProgress = UserProgress(),
    val activeSession: TrainingSessionState? = null,
    val showResetDialog: Boolean = false,
) {
    val formulasForGrade: List<FormulaItem>
        get() = if (selectedGrade == GradeLevel.ALL) {
            allFormulas
        } else {
            allFormulas.filter { it.grade == selectedGrade }
        }

    val availableTopics: List<String>
        get() = formulasForGrade.map { it.topic }.distinct()

    val filteredFormulas: List<FormulaItem>
        get() = if (selectedTopic == null) {
            formulasForGrade
        } else {
            formulasForGrade.filter { it.topic == selectedTopic }
        }

    val mistakeFormulas: List<FormulaItem>
        get() = allFormulas.filter { it.id in progress.mistakeIds }
}

class PhysicsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ProgressRepository(application.applicationContext)
    private val formulas = PhysicsFormulaBank.loadFromAssets(application.applicationContext)
    private val initialProgress = repository.loadProgress()

    private val _uiState = MutableStateFlow(
        PhysicsUiState(
            allFormulas = formulas,
            selectedGrade = GradeLevel.fromCode(initialProgress.selectedGradeCode),
            progress = initialProgress,
        )
    )
    val uiState: StateFlow<PhysicsUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab, activeSession = null) }
    }

    fun selectGrade(grade: GradeLevel) {
        _uiState.update { state ->
            val updatedProgress = state.progress.copy(selectedGradeCode = grade.code)
            repository.saveProgress(updatedProgress)
            val newTopics = if (grade == GradeLevel.ALL) {
                state.allFormulas.map { it.topic }.distinct()
            } else {
                state.allFormulas.filter { it.grade == grade }.map { it.topic }.distinct()
            }
            val nextTopic = if (state.selectedTopic in newTopics) state.selectedTopic else null
            state.copy(
                selectedGrade = grade,
                selectedTopic = nextTopic,
                progress = updatedProgress,
            )
        }
    }

    fun selectTopic(topic: String?) {
        _uiState.update { it.copy(selectedTopic = topic) }
    }

    fun startTraining(mode: TrainingMode) {
        val state = _uiState.value
        val sourceList = when (mode) {
            TrainingMode.MISTAKES -> state.mistakeFormulas
            TrainingMode.EXPRESS -> {
                val base = state.filteredFormulas.ifEmpty { state.formulasForGrade.ifEmpty { state.allFormulas } }
                buildExpressQueue(base, state.allFormulas)
            }
            else -> state.filteredFormulas.ifEmpty { state.formulasForGrade.ifEmpty { state.allFormulas } }
        }
        if (sourceList.isEmpty()) return

        val queue = if (mode == TrainingMode.EXPRESS) sourceList else sourceList.shuffled()
        val firstItem = queue.first()
        val session = TrainingSessionState(
            mode = mode,
            queue = queue,
            currentIndex = 0,
            isExpressMode = mode == TrainingMode.EXPRESS,
            shuffledOptions = firstItem.options.shuffled(),
            availableTokens = createBuilderTokens(firstItem),
            assembledTokens = emptyList(),
        )
        _uiState.update { it.copy(activeSession = session) }
    }

    private fun buildExpressQueue(pool: List<FormulaItem>, fallback: List<FormulaItem>): List<FormulaItem> {
        val result = mutableListOf<FormulaItem>()
        val primary = pool.shuffled()
        result.addAll(primary.take(10))
        if (result.size < 10) {
            val remaining = fallback.filter { candidate -> result.none { it.id == candidate.id } }.shuffled()
            result.addAll(remaining.take(10 - result.size))
        }
        return result.take(10)
    }

    private fun createBuilderTokens(item: FormulaItem): List<BuilderToken> {
        var nextId = 1
        val combined = (item.builderTokens + item.distractorTokens).shuffled()
        return combined.map { token -> BuilderToken(id = nextId++, text = token) }
    }

    fun selectChoiceOption(option: String) {
        val currentSession = _uiState.value.activeSession ?: return
        if (currentSession.hasAnswered) return
        val item = currentSession.currentItem ?: return
        val isCorrect = option == item.correctFormula
        applyAnswerResult(item = item, isCorrect = isCorrect, userAnswer = option, selectedOption = option)
    }

    fun addBuilderToken(token: BuilderToken) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.hasAnswered) return@update state
            if (session.assembledTokens.any { it.id == token.id }) return@update state
            state.copy(
                activeSession = session.copy(
                    assembledTokens = session.assembledTokens + token,
                )
            )
        }
    }

    fun removeBuilderToken(token: BuilderToken) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.hasAnswered) return@update state
            state.copy(
                activeSession = session.copy(
                    assembledTokens = session.assembledTokens.filterNot { it.id == token.id },
                )
            )
        }
    }

    fun popLastBuilderToken() {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.hasAnswered || session.assembledTokens.isEmpty()) return@update state
            state.copy(
                activeSession = session.copy(
                    assembledTokens = session.assembledTokens.dropLast(1),
                )
            )
        }
    }

    fun clearBuilderTokens() {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (session.hasAnswered) return@update state
            state.copy(activeSession = session.copy(assembledTokens = emptyList()))
        }
    }

    fun submitBuilderAnswer() {
        val session = _uiState.value.activeSession ?: return
        if (session.hasAnswered || session.assembledTokens.isEmpty()) return
        val item = session.currentItem ?: return
        val userTokens = session.assembledTokens.map { it.text }
        val isCorrect = isBuilderAnswerCorrect(userTokens, item.builderTokens)
        val renderedAnswer = userTokens.joinToString(" ")
        applyAnswerResult(item = item, isCorrect = isCorrect, userAnswer = renderedAnswer, selectedOption = null)
    }

    private fun applyAnswerResult(
        item: FormulaItem,
        isCorrect: Boolean,
        userAnswer: String,
        selectedOption: String?,
    ) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            val prevProgress = state.progress

            val nextStreak = if (isCorrect) prevProgress.currentStreak + 1 else 0
            val nextBestStreak = maxOf(prevProgress.bestStreak, nextStreak)
            val prevTopicStat = prevProgress.topicStats[item.topic] ?: TopicStats(item.topic, 0, 0)
            val updatedTopicStats = prevProgress.topicStats.toMutableMap().apply {
                put(
                    item.topic,
                    prevTopicStat.copy(
                        correct = prevTopicStat.correct + if (isCorrect) 1 else 0,
                        total = prevTopicStat.total + 1,
                    )
                )
            }
            val updatedMistakes = prevProgress.mistakeIds.toMutableSet().apply {
                if (isCorrect) {
                    if (session.mode == TrainingMode.MISTAKES) {
                        remove(item.id)
                    }
                } else {
                    add(item.id)
                }
            }
            val updatedProgress = prevProgress.copy(
                currentStreak = nextStreak,
                bestStreak = nextBestStreak,
                totalAnswered = prevProgress.totalAnswered + 1,
                totalCorrect = prevProgress.totalCorrect + if (isCorrect) 1 else 0,
                topicStats = updatedTopicStats,
                mistakeIds = updatedMistakes,
            )
            repository.saveProgress(updatedProgress)

            val updatedSession = session.copy(
                selectedOption = selectedOption,
                hasAnswered = true,
                isCorrect = isCorrect,
                errorReviewChecked = isCorrect,
                results = session.results + ExpressCardResult(
                    item = item,
                    isCorrect = isCorrect,
                    userAnswer = userAnswer,
                ),
            )
            state.copy(
                progress = updatedProgress,
                activeSession = updatedSession,
            )
        }
    }

    fun toggleErrorReviewChecked(checked: Boolean) {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            state.copy(activeSession = session.copy(errorReviewChecked = checked))
        }
    }

    fun advanceToNextCard() {
        _uiState.update { state ->
            val session = state.activeSession ?: return@update state
            if (!session.hasAnswered) return@update state
            if (!session.isCorrect && !session.errorReviewChecked) return@update state

            val nextIndex = session.currentIndex + 1
            if (nextIndex >= session.queue.size) {
                state.copy(activeSession = session.copy(isFinished = true))
            } else {
                val nextItem = session.queue[nextIndex]
                state.copy(
                    activeSession = session.copy(
                        currentIndex = nextIndex,
                        shuffledOptions = nextItem.options.shuffled(Random(System.nanoTime())),
                        selectedOption = null,
                        availableTokens = createBuilderTokens(nextItem),
                        assembledTokens = emptyList(),
                        hasAnswered = false,
                        isCorrect = false,
                        errorReviewChecked = false,
                    )
                )
            }
        }
    }

    fun exitTraining() {
        _uiState.update { it.copy(activeSession = null) }
    }

    fun removeMistake(formulaId: String) {
        _uiState.update { state ->
            val updatedMistakes = state.progress.mistakeIds - formulaId
            val updatedProgress = state.progress.copy(mistakeIds = updatedMistakes)
            repository.saveProgress(updatedProgress)
            state.copy(progress = updatedProgress)
        }
    }

    fun openResetDialog() {
        _uiState.update { it.copy(showResetDialog = true) }
    }

    fun dismissResetDialog() {
        _uiState.update { it.copy(showResetDialog = false) }
    }

    fun confirmResetProgress() {
        repository.clearProgress()
        val preservedGrade = _uiState.value.selectedGrade
        val clean = UserProgress(selectedGradeCode = preservedGrade.code)
        repository.saveProgress(clean)
        _uiState.update {
            it.copy(
                progress = clean,
                showResetDialog = false,
                activeSession = null,
            )
        }
    }

    private fun isBuilderAnswerCorrect(actual: List<String>, expected: List<String>): Boolean {
        if (actual == expected) return true
        // Allow commutative multiplication reordering on RHS (e.g. m·a vs a·m, ρ·g·h vs ρ·h·g)
        val eqIdxA = actual.indexOf("=")
        val eqIdxE = expected.indexOf("=")
        if (eqIdxA == -1 || eqIdxE == -1) return false
        val lhsA = actual.subList(0, eqIdxA)
        val lhsE = expected.subList(0, eqIdxE)
        if (lhsA != lhsE) return false

        val rhsA = actual.subList(eqIdxA + 1, actual.size)
        val rhsE = expected.subList(eqIdxE + 1, expected.size)

        val isPureMultiplicationE = rhsE.indices.all { i -> if (i % 2 == 1) rhsE[i] == "·" else rhsE[i] !in setOf("/", "+", "-", "·") }
        val isPureMultiplicationA = rhsA.indices.all { i -> if (i % 2 == 1) rhsA[i] == "·" else rhsA[i] !in setOf("/", "+", "-", "·") }
        if (isPureMultiplicationE && isPureMultiplicationA && rhsA.size == rhsE.size) {
            val factorsA = rhsA.filterIndexed { i, _ -> i % 2 == 0 }.sorted()
            val factorsE = rhsE.filterIndexed { i, _ -> i % 2 == 0 }.sorted()
            return factorsA == factorsE
        }

        // Allow commutative addition on RHS (e.g., A_вых + E_к vs E_к + A_вых)
        if (rhsE.size == 3 && rhsE[1] == "+" && rhsA.size == 3 && rhsA[1] == "+") {
            return setOf(rhsA[0], rhsA[2]) == setOf(rhsE[0], rhsE[2])
        }

        return false
    }
}
