package com.stackforge.handbook.domain.handbook

/**
 * Pure lookups for ranks, filters, daily forge, and side-by-side snippets.
 */
object HandbookEngine {
    private val ranks = listOf(
        ForgeRank("学徒", "锻炉刚点着。先把一门语言的读和写用顺。", 0, 40),
        ForgeRank("工匠", "能把界面、接口和数据拼成一条能跑的链路。", 40, 100),
        ForgeRank("专家", "同一件事开始用两门语言对照，也看见失败路径。", 100, 180),
        ForgeRank("架构师", "先写约束，再选工具。少写的那部分也算设计。", 180, null)
    )

    /** Maps experience to the highest unlocked rank. */
    fun rankFor(xp: Int): ForgeRank {
        val safeXp = xp.coerceAtLeast(0)
        return ranks.lastOrNull { rank -> safeXp >= rank.floor } ?: ranks.first()
    }

    /** Progress inside the current rank, capped once the last rank is reached. */
    fun rankProgress(xp: Int): Float {
        val rank = rankFor(xp)
        val nextFloor = rank.nextFloor ?: return 1f
        val span = (nextFloor - rank.floor).coerceAtLeast(1)
        return ((xp.coerceAtLeast(0) - rank.floor).toFloat() / span).coerceIn(0f, 1f)
    }

    /** Filters the atlas by family and a case-insensitive query. */
    fun filterLanguages(query: String, family: String): List<LanguageEntry> {
        val needle = query.trim().lowercase()
        val familyFilter = family.takeUnless { value -> value.isBlank() || value == "全部" }
        return HandbookCatalog.languages.filter { language ->
            val familyMatches = familyFilter == null || language.family == familyFilter
            val textMatches = needle.isEmpty() || listOf(
                language.name,
                language.family,
                language.paradigm,
                language.blurb,
                language.shinesAt
            ).any { field -> field.lowercase().contains(needle) }
            familyMatches && textMatches
        }
    }

    /** Returns the language or null when the route id is unknown. */
    fun language(id: String): LanguageEntry? {
        return HandbookCatalog.languages.firstOrNull { language -> language.id == id }
    }

    /** Returns the track or null when the route id is unknown. */
    fun track(id: String): Track? {
        return HandbookCatalog.tracks.firstOrNull { track -> track.id == id }
    }

    /** First unread lesson in catalog order. */
    fun nextLesson(completedLessonIds: Set<String>): LessonPointer? {
        HandbookCatalog.tracks.forEach { track ->
            track.lessons.forEach { lesson ->
                if (lesson.id !in completedLessonIds) {
                    return LessonPointer(
                        trackId = track.id,
                        trackTitle = track.title,
                        lessonId = lesson.id,
                        lessonTitle = lesson.title,
                        minutes = lesson.minutes
                    )
                }
            }
        }
        return null
    }

    /** Daily tip chosen from the UTC epoch day so the value is stable in tests. */
    fun tipFor(epochDay: Long): String {
        val tips = HandbookCatalog.tips
        if (tips.isEmpty()) return ""
        return tips[indexFor(epochDay, tips.size)]
    }

    /** Four languages rotated by day for the home shelf. */
    fun spotlight(epochDay: Long): List<LanguageEntry> {
        val languages = HandbookCatalog.languages
        if (languages.isEmpty()) return emptyList()
        val start = indexFor(epochDay, languages.size)
        return List(minOf(4, languages.size)) { offset ->
            languages[(start + offset) % languages.size]
        }
    }

    /** A deterministic "guess the language" card. The answer is always one of the options. */
    fun dailyChallenge(epochDay: Long): DailyChallenge {
        val pool = HandbookCatalog.snippets.filter { snippet -> snippet.conceptId == "func" }
        require(pool.isNotEmpty()) { "每日锻造需要至少一段函数对照" }
        val snippet = pool[indexFor(epochDay, pool.size)]
        val answer = language(snippet.languageId) ?: HandbookCatalog.compareLanguages.first()
        val others = HandbookCatalog.compareLanguages.filter { language -> language.id != answer.id }
        val optionCount = minOf(3, others.size)
        val start = if (others.isEmpty()) 0 else indexFor(epochDay, others.size)
        val decoys = List(optionCount) { offset -> others[(start + offset) % others.size] }
        val options = (decoys + answer).sortedWith(compareBy<LanguageEntry> { language ->
            stableOrder(language.id, epochDay)
        }.thenBy { language -> language.id })
        return DailyChallenge(
            dateKey = epochDay.toString(),
            languageId = answer.id,
            languageName = answer.name,
            code = snippet.code,
            options = options
        )
    }

    /** Side-by-side snippet, with a visible fallback when a pair is missing. */
    fun snippet(conceptId: String, languageId: String): String {
        val found = HandbookCatalog.snippets.firstOrNull { snippet ->
            snippet.conceptId == conceptId && snippet.languageId == languageId
        }
        if (found != null) return found.code
        val title = HandbookCatalog.concepts.firstOrNull { concept -> concept.id == conceptId }?.title ?: "这个概念"
        return "// 还没有收录「$title」\n// 换一门语言，或先看 Kotlin、Python、Go"
    }

    /** Glossary search across name, category, and definition. */
    fun searchTerms(query: String): List<GlossaryTerm> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return HandbookCatalog.terms
        return HandbookCatalog.terms.filter { term ->
            term.name.lowercase().contains(needle) ||
                term.category.lowercase().contains(needle) ||
                term.definition.lowercase().contains(needle)
        }
    }

    /** Another compare language that is neither [currentId] nor [avoidId]. */
    fun otherLanguageId(currentId: String, avoidId: String): String {
        return HandbookCatalog.compareLanguages
            .firstOrNull { language -> language.id != currentId && language.id != avoidId }
            ?.id
            ?: HandbookCatalog.compareLanguages.first().id
    }

    private fun indexFor(epochDay: Long, size: Int): Int {
        return Math.floorMod(epochDay, size.toLong()).toInt()
    }

    private fun stableOrder(languageId: String, epochDay: Long): Long {
        return languageId.hashCode().toLong() * 31L + epochDay
    }
}
