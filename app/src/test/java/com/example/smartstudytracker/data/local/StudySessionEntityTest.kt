package com.example.smartstudytracker.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class StudySessionEntityTest {

    @Test
    fun entityGettersAndSetters_workCorrectly() {
        val timestamp = System.currentTimeMillis()
        val session = StudySessionEntity(
            1L,
            "Mathematics",
            90,
            timestamp,
            "Algebra review",
            "file:///test/image.jpg"
        )

        assertEquals(1L, session.id)
        assertEquals("Mathematics", session.subject)
        assertEquals(90, session.durationMinutes)
        assertEquals(timestamp, session.dateTimestamp)
        assertEquals("Algebra review", session.notes)
        assertEquals("file:///test/image.jpg", session.photoUri)

        session.id = 2L
        session.subject = "Physics"
        session.durationMinutes = 120
        session.notes = "Quantum physics"
        session.photoUri = "file:///test/image2.jpg"

        assertEquals(2L, session.id)
        assertEquals("Physics", session.subject)
        assertEquals(120, session.durationMinutes)
        assertEquals("Quantum physics", session.notes)
        assertEquals("file:///test/image2.jpg", session.photoUri)
    }

    @Test
    fun entityConstructor_nullNotesAndPhotoUri_defaultsToEmptyString() {
        val session = StudySessionEntity(0L, "Chemistry", 45, 1000000L, null, null)

        assertEquals("", session.notes)
        assertEquals("", session.photoUri)
    }
}
