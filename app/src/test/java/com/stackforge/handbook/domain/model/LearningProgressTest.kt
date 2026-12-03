package com.stackforge.handbook.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningProgressTest {

    @Test
    fun `lesson quiz and daily rewards are granted once`() {
        val bookmarked = LearningProgress().toggleBookmark("kotlin").toggleBookmark("kotlin")
        assertTrue(bookmarked.bookmarks.isEmpty())

        val read = LearningProgress().markLesson("web-structure", 8).markLesson("web-structure", 8)
        assertEquals(8, read.xp)
        assertEquals(setOf("web-structure"), read.lessons)

        val solved = read.markQuiz("q-val", 12).markQuiz("q-val", 12)
        assertEquals(20, solved.xp)

        val (claimed, granted) = solved.claimDaily("10", 15)
        assertTrue(granted)
        assertEquals(35, claimed.xp)
        val (again, grantedAgain) = claimed.claimDaily("10", 15)
        assertFalse(grantedAgain)
        assertEquals(35, again.xp)

        assertEquals(LearningProgress(), again.reset())
    }

    @Test
    fun `blank ids and negative rewards do not inflate progress`() {
        val progress = LearningProgress()
        assertEquals(progress, progress.toggleBookmark(" "))
        assertEquals(progress, progress.markLesson("", 20))
        assertEquals(0, progress.markLesson("lesson", -5).xp)
        val (claimed, granted) = progress.claimDaily("", 10)
        assertFalse(granted)
        assertEquals(0, claimed.xp)
    }
}
