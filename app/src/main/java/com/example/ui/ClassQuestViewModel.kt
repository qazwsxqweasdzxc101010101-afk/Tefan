package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.ClassRepository
import com.example.model.AppTab
import com.example.model.ClassMember
import com.example.model.ClassroomHotspot
import com.example.model.QuizAnswerRecord
import com.example.model.QuizPhase
import com.example.model.QuizSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClassQuestUiState(
    val currentTab: AppTab = AppTab.CHARACTERS,
    val selectedMember: ClassMember = ClassRepository.members.first(),
    val members: List<ClassMember> = ClassRepository.members,
    val hotspots: List<ClassroomHotspot> = ClassRepository.hotspots,
    val exploredHotspotIds: Set<String> = emptySet(),
    val activeHotspotId: String = "chalkboard",
    val activeHotspotSheetOpen: Boolean = false,
    val highScore: Int = 0,
    val totalGamesPlayed: Int = 0,
    val selectedQuizSubject: QuizSubject = QuizSubject.ALL,
    val quizPhase: QuizPhase = QuizPhase.Lobby,
) {
    val activeHotspot: ClassroomHotspot
        get() = hotspots.firstOrNull { it.id == activeHotspotId } ?: hotspots.first()
}

class ClassQuestViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application.applicationContext)

    private val _uiState = MutableStateFlow(ClassQuestUiState())
    val uiState: StateFlow<ClassQuestUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.progressFlow.collect { saved ->
                _uiState.update { state ->
                    state.copy(
                        selectedMember = ClassRepository.memberById(saved.selectedCharacterId),
                        highScore = saved.highScore,
                        totalGamesPlayed = saved.totalGamesPlayed,
                        exploredHotspotIds = saved.exploredHotspotIds,
                    )
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun selectMember(member: ClassMember) {
        _uiState.update { it.copy(selectedMember = member) }
        viewModelScope.launch {
            prefs.saveSelectedCharacter(member.id)
        }
    }

    fun tapHotspot(hotspot: ClassroomHotspot) {
        _uiState.update { state ->
            state.copy(
                activeHotspotId = hotspot.id,
                activeHotspotSheetOpen = true,
                exploredHotspotIds = state.exploredHotspotIds + hotspot.id,
            )
        }
        viewModelScope.launch {
            prefs.markHotspotExplored(hotspot.id)
        }
    }

    fun dismissHotspotSheet() {
        _uiState.update { it.copy(activeHotspotSheetOpen = false) }
    }

    fun selectQuizSubject(subject: QuizSubject) {
        _uiState.update { it.copy(selectedQuizSubject = subject) }
    }

    fun startQuiz(subject: QuizSubject = _uiState.value.selectedQuizSubject) {
        val questions = ClassRepository.questionsForSubject(subject)
        _uiState.update { state ->
            state.copy(
                currentTab = AppTab.QUIZ,
                activeHotspotSheetOpen = false,
                selectedQuizSubject = subject,
                quizPhase = QuizPhase.Playing(
                    subject = subject,
                    questions = questions,
                    currentIndex = 0,
                    selectedChoiceIndex = null,
                    score = 0,
                    streak = 0,
                    bestStreak = 0,
                    lastPointsEarned = 0,
                    records = emptyList(),
                ),
            )
        }
    }

    fun submitAnswer(choiceIndex: Int) {
        _uiState.update { state ->
            val playing = state.quizPhase as? QuizPhase.Playing ?: return@update state
            if (playing.selectedChoiceIndex != null) return@update state

            val question = playing.questions[playing.currentIndex]
            val isCorrect = choiceIndex == question.correctIndex
            val newStreak = if (isCorrect) playing.streak + 1 else 0
            val bestStreak = maxOf(playing.bestStreak, newStreak)
            val points = when {
                !isCorrect -> 0
                newStreak >= 2 -> 15 // +10 base +5 combo bonus
                else -> 10
            }
            val record = QuizAnswerRecord(
                question = question,
                selectedIndex = choiceIndex,
                isCorrect = isCorrect,
                pointsEarned = points,
            )

            state.copy(
                quizPhase = playing.copy(
                    selectedChoiceIndex = choiceIndex,
                    score = playing.score + points,
                    streak = newStreak,
                    bestStreak = bestStreak,
                    lastPointsEarned = points,
                    records = playing.records + record,
                ),
            )
        }
    }

    fun nextQuestionOrFinish() {
        val snapshot = _uiState.value
        val playing = snapshot.quizPhase as? QuizPhase.Playing ?: return
        if (playing.selectedChoiceIndex == null) return

        val nextIndex = playing.currentIndex + 1
        if (nextIndex < playing.questions.size) {
            _uiState.update { state ->
                state.copy(
                    quizPhase = playing.copy(
                        currentIndex = nextIndex,
                        selectedChoiceIndex = null,
                        lastPointsEarned = 0,
                    ),
                )
            }
        } else {
            val total = playing.questions.size
            val maxPossible = if (total <= 1) total * 10 else 10 + (total - 1) * 15
            val correctCount = playing.records.count { it.isCorrect }
            val isNewRecord = playing.score > snapshot.highScore && playing.score > 0
            val updatedBest = maxOf(snapshot.highScore, playing.score)

            _uiState.update { state ->
                state.copy(
                    highScore = updatedBest,
                    totalGamesPlayed = state.totalGamesPlayed + 1,
                    quizPhase = QuizPhase.Summary(
                        subject = playing.subject,
                        score = playing.score,
                        maxPossibleScore = maxPossible,
                        correctCount = correctCount,
                        totalCount = total,
                        bestStreak = playing.bestStreak,
                        isNewRecord = isNewRecord,
                        records = playing.records,
                    ),
                )
            }
            viewModelScope.launch {
                prefs.recordQuizScore(playing.score)
            }
        }
    }

    fun returnToQuizLobby() {
        _uiState.update { it.copy(quizPhase = QuizPhase.Lobby) }
    }
}
