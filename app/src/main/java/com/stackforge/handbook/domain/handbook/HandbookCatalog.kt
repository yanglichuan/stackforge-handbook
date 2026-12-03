package com.stackforge.handbook.domain.handbook

/**
 * Read-only catalog shared by every screen.
 */
object HandbookCatalog {
    val languages: List<LanguageEntry> = handbookLanguages
    val tracks: List<Track> = handbookTracks
    val concepts: List<CompareConcept> = handbookConcepts
    val snippets: List<CodeSnippet> = handbookSnippets
    val questions: List<QuizQuestion> = handbookQuestions
    val recipes: List<StackRecipe> = handbookRecipes
    val terms: List<GlossaryTerm> = handbookTerms
    val tips: List<String> = handbookTips

    val compareLanguageIds: List<String> = listOf(
        "kotlin",
        "java",
        "python",
        "javascript",
        "typescript",
        "go",
        "rust",
        "swift"
    )

    /** Languages that participate in the side-by-side lab. */
    val compareLanguages: List<LanguageEntry>
        get() = compareLanguageIds.map { id ->
            languages.first { language -> language.id == id }
        }

    /** Families in catalog order, prefixed with the unfiltered choice. */
    fun families(): List<String> {
        return listOf("全部") + languages.map { language -> language.family }.distinct()
    }

    /**
     * Returns human-readable catalog problems.
     * An empty list means ids, answers, and snippets line up.
     */
    fun problems(): List<String> {
        val issues = mutableListOf<String>()
        val languageIds = languages.map { language -> language.id }
        if (languageIds.size != languageIds.toSet().size) {
            issues += "语言 id 重复"
        }
        val missingCompare = compareLanguageIds.filter { id -> id !in languageIds }
        if (missingCompare.isNotEmpty()) {
            issues += "对照语言不存在: ${missingCompare.joinToString()}"
        }
        snippets.forEach { snippet ->
            if (snippet.languageId !in languageIds) {
                issues += "片段语言不存在: ${snippet.languageId}"
            }
            if (concepts.none { concept -> concept.id == snippet.conceptId }) {
                issues += "片段概念不存在: ${snippet.conceptId}"
            }
        }
        compareLanguageIds.forEach { languageId ->
            concepts.forEach { concept ->
                val found = snippets.any { snippet ->
                    snippet.languageId == languageId && snippet.conceptId == concept.id
                }
                if (!found) {
                    issues += "缺少对照 $languageId / ${concept.id}"
                }
            }
        }
        questions.forEach { question ->
            if (question.answerIndex !in question.choices.indices || question.choices.size < 2) {
                issues += "题目选项不合法: ${question.id}"
            }
        }
        if (questions.map { question -> question.id }.let { ids -> ids.size != ids.toSet().size }) {
            issues += "题目 id 重复"
        }
        val lessonIds = tracks.flatMap { track -> track.lessons.map { lesson -> lesson.id } }
        if (lessonIds.size != lessonIds.toSet().size) {
            issues += "课文 id 重复"
        }
        if (recipes.map { recipe -> recipe.id }.let { ids -> ids.size != ids.toSet().size }) {
            issues += "配方 id 重复"
        }
        if (tips.isEmpty() || questions.isEmpty() || tracks.isEmpty()) {
            issues += "目录内容为空"
        }
        return issues
    }
}
