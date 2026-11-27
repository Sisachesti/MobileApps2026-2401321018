package com.example.smartstudytracker.data.local

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomDatabaseTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var database: StudyDatabase
    private lateinit var dao: StudySessionDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            StudyDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.studySessionDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndGetSessionById() {
        val session = StudySessionEntity(0L, "Algorithms", 90, System.currentTimeMillis(), "Sorting notes", "file:///test.jpg")
        dao.insertSession(session)

        val sessions = dao.allSessions.getOrAwaitValue()
        assertEquals(1, sessions.size)

        val retrieved = dao.getSessionById(sessions.first().id)
        assertNotNull(retrieved)
        assertEquals("Algorithms", retrieved?.subject)
        assertEquals(90, retrieved?.durationMinutes)
    }

    @Test
    fun updateSession_modifiesData() {
        val session = StudySessionEntity(0L, "History", 60, System.currentTimeMillis(), "Notes", "")
        dao.insertSession(session)

        val inserted = dao.allSessions.getOrAwaitValue().first()
        inserted.subject = "World History"
        inserted.durationMinutes = 120
        dao.updateSession(inserted)

        val updated = dao.getSessionById(inserted.id)
        assertEquals("World History", updated?.subject)
        assertEquals(120, updated?.durationMinutes)
    }

    @Test
    fun deleteSession_removesFromDb() {
        val session = StudySessionEntity(0L, "Music", 30, System.currentTimeMillis(), "", "")
        dao.insertSession(session)

        val inserted = dao.allSessions.getOrAwaitValue().first()
        dao.deleteSession(inserted)

        val remaining = dao.allSessions.getOrAwaitValue()
        assertEquals(0, remaining.size)
        assertNull(dao.getSessionById(inserted.id))
    }

    @Test
    fun getTotalMinutes_calculatesSum() {
        dao.insertSession(StudySessionEntity(0L, "Math", 60, System.currentTimeMillis(), "", ""))
        dao.insertSession(StudySessionEntity(0L, "Physics", 90, System.currentTimeMillis(), "", ""))

        val total = dao.totalMinutes.getOrAwaitValue()
        assertEquals(150, total)
    }

    private fun <T> androidx.lifecycle.LiveData<T>.getOrAwaitValue(): T {
        var data: T? = null
        val latch = java.util.concurrent.CountDownLatch(1)
        val observer = object : androidx.lifecycle.Observer<T> {
            override fun onChanged(value: T) {
                data = value
                latch.countDown()
                this@getOrAwaitValue.removeObserver(this)
            }
        }
        this.observeForever(observer)
        latch.await(2, java.util.concurrent.TimeUnit.SECONDS)
        @Suppress("UNCHECKED_CAST")
        return data as T
    }
}
