package com.stackforge.handbook.domain.handbook

/**
 * Static handbook entries rendered by the forge screens.
 */
data class LanguageEntry(
    val id: String,
    val name: String,
    val family: String,
    val born: Int,
    val paradigm: String,
    val blurb: String,
    val hello: String,
    val snippetTitle: String,
    val snippet: String,
    val pitfall: String,
    val shinesAt: String,
    val accentHex: Long
)

data class Track(
    val id: String,
    val title: String,
    val subtitle: String,
    val accentHex: Long,
    val lessons: List<Lesson>
)

data class Lesson(
    val id: String,
    val title: String,
    val minutes: Int,
    val summary: String,
    val body: String,
    val code: String,
    val takeaway: String,
    val xp: Int = 8
)

data class CompareConcept(
    val id: String,
    val title: String,
    val hint: String
)

data class CodeSnippet(
    val conceptId: String,
    val languageId: String,
    val code: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val choices: List<String>,
    val answerIndex: Int,
    val explain: String,
    val xp: Int = 12
)

data class StackRecipe(
    val id: String,
    val scene: String,
    val pitch: String,
    val client: String,
    val server: String,
    val data: String,
    val delivery: String,
    val reasons: List<String>
)

data class GlossaryTerm(
    val name: String,
    val category: String,
    val definition: String
)

data class ForgeRank(
    val title: String,
    val flavor: String,
    val floor: Int,
    val nextFloor: Int?
)

data class LessonPointer(
    val trackId: String,
    val trackTitle: String,
    val lessonId: String,
    val lessonTitle: String,
    val minutes: Int
)

data class DailyChallenge(
    val dateKey: String,
    val languageId: String,
    val languageName: String,
    val code: String,
    val options: List<LanguageEntry>,
    val xp: Int = 15
)
