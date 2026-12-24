package com.example.model

import androidx.compose.ui.graphics.Color

enum class AppTab {
    CHARACTERS,
    CLASSROOM,
    QUIZ,
}

enum class AvatarHairStyle {
    SHORT_SPIKY,
    LONG_WAVY,
    SIDE_PART,
    BOB_CUT,
    CURLY_PUFF,
    TWIN_TAILS,
    CAP_BOY,
    SWEEPT_BANGS,
}

enum class AvatarAccessory {
    BENTO_PIN,
    GLASSES_FLOWER,
    HEADPHONES,
    SPORT_CAP,
    LIGHTNING_BAND,
    STAR_HAIRPIN,
    SKY_BANDANA,
    ROUND_GLASSES,
    MUSIC_NOTE,
    TOAST_BADGE,
    GLOBE_SCARF,
    LIME_STAR,
}

data class ClassMember(
    val id: Int,
    val name: String,
    val isTeacher: Boolean,
    val titleBadge: String,
    val greeting: String,
    val trait: String,
    val quizCheer: String,
    val primaryColor: Color,
    val bgTint: Color,
    val skinColor: Color,
    val hairColor: Color,
    val hairStyle: AvatarHairStyle,
    val accessory: AvatarAccessory,
    val isFemalePresentation: Boolean,
)

data class ClassroomHotspot(
    val id: String,
    val title: String,
    val shortLabel: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val standX: Float,
    val standY: Float,
    val headline: String,
    val description: String,
    val funFact: String,
    val badgeColor: Color,
    val opensQuizShortcut: Boolean = false,
)

enum class QuizSubject(val label: String) {
    ALL("รวมทุกวิชา"),
    SCIENCE("วิทยาศาสตร์"),
    SOCIAL("สังคมฯ และไทย"),
    MATH("คณิตศาสตร์"),
    LANGUAGE("ไทย-อังกฤษ"),
}

data class QuizQuestion(
    val id: Int,
    val subject: QuizSubject,
    val question: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class QuizAnswerRecord(
    val question: QuizQuestion,
    val selectedIndex: Int,
    val isCorrect: Boolean,
    val pointsEarned: Int,
)

sealed interface QuizPhase {
    data object Lobby : QuizPhase
    data class Playing(
        val subject: QuizSubject,
        val questions: List<QuizQuestion>,
        val currentIndex: Int,
        val selectedChoiceIndex: Int?,
        val score: Int,
        val streak: Int,
        val bestStreak: Int,
        val lastPointsEarned: Int,
        val records: List<QuizAnswerRecord>,
    ) : QuizPhase

    data class Summary(
        val subject: QuizSubject,
        val score: Int,
        val maxPossibleScore: Int,
        val correctCount: Int,
        val totalCount: Int,
        val bestStreak: Int,
        val isNewRecord: Boolean,
        val records: List<QuizAnswerRecord>,
    ) : QuizPhase
}
