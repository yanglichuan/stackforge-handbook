package com.stackforge.handbook.domain.handbook

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HandbookEngineTest {

    @Test
    fun `catalog ids answers and snippets line up`() {
        assertEquals(emptyList<String>(), HandbookCatalog.problems())
        assertTrue(HandbookCatalog.languages.size >= 20)
    }

    @Test
    fun `rank thresholds and progress stay inside a rank`() {
        assertEquals("学徒", HandbookEngine.rankFor(-3).title)
        assertEquals("学徒", HandbookEngine.rankFor(39).title)
        assertEquals("工匠", HandbookEngine.rankFor(40).title)
        assertEquals("专家", HandbookEngine.rankFor(100).title)
        assertEquals("架构师", HandbookEngine.rankFor(180).title)
        assertEquals(0f, HandbookEngine.rankProgress(40))
        assertEquals(0.5f, HandbookEngine.rankProgress(70))
        assertEquals(1f, HandbookEngine.rankProgress(240))
    }

    @Test
    fun `filters next lesson and daily challenge stay deterministic`() {
        val rust = HandbookEngine.filterLanguages("所有权", "全部")
        assertTrue(rust.any { language -> language.id == "rust" })
        val data = HandbookEngine.filterLanguages("", "数据")
        assertTrue(data.all { language -> language.family == "数据" })
        assertTrue(data.any { language -> language.id == "sql" })

        val first = HandbookEngine.nextLesson(emptySet())
        assertEquals("web-structure", first?.lessonId)
        val second = HandbookEngine.nextLesson(setOf("web-structure"))
        assertEquals("web-layout", second?.lessonId)
        assertNull(HandbookEngine.nextLesson(HandbookCatalog.tracks.flatMap { track ->
            track.lessons.map { lesson -> lesson.id }
        }.toSet()))

        val daily = HandbookEngine.dailyChallenge(10)
        assertEquals(HandbookEngine.dailyChallenge(10), daily)
        assertTrue(daily.options.any { language -> language.id == daily.languageId })
        assertEquals(4, daily.options.size)
        assertTrue(HandbookEngine.snippet("func", "kotlin").contains("fun "))
    }
}
