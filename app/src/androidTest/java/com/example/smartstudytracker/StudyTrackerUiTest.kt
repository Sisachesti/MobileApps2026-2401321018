package com.example.smartstudytracker

import android.util.Log
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.smartstudytracker.ui.MainActivity
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudyTrackerUiTest {

    companion object {
        private const val TAG = "StudyTrackerUiTest"

        @JvmStatic
        @BeforeClass
        fun setUpClass() {
            InstrumentationRegistry.getArguments().putString("test_event_injection_strategy", "async")
        }
    }

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    @Test
    fun createStudySessionAndVerifyInDashboardAndList() {
        Log.i(TAG, "Starting UI Test: Dashboard Verification")
        println("UI Test Step 1: Checking Dashboard elements")

        // 1. Verify Dashboard screen elements
        onView(withId(R.id.cardSummary)).check(matches(isDisplayed()))
        onView(withId(R.id.btnQuickStart)).check(matches(isDisplayed()))

        // 2. Click "Quick Start Session" button
        Log.i(TAG, "Navigating to Session Detail screen")
        println("UI Test Step 2: Click Quick Start Session")
        onView(withId(R.id.btnQuickStart)).perform(click())

        // 3. Verify Session Detail form
        onView(withId(R.id.etSubject)).check(matches(isDisplayed()))
        onView(withId(R.id.btnSave)).check(matches(isDisplayed()))

        // 4. Fill in form
        Log.i(TAG, "Entering subject and notes")
        println("UI Test Step 3: Filling in form data")
        onView(withId(R.id.etSubject)).perform(replaceText("Computer Science"), closeSoftKeyboard())
        onView(withId(R.id.etNotes)).perform(replaceText("Data Structures & Algorithms"), closeSoftKeyboard())

        // 5. Save Session
        Log.i(TAG, "Saving session")
        println("UI Test Step 4: Saving session")
        onView(withId(R.id.btnSave)).perform(click())

        // 6. Verify Dashboard updated with new session
        Log.i(TAG, "Verifying new session in Dashboard")
        println("UI Test Step 5: Asserting session 'Computer Science' on Dashboard")
        onView(withId(R.id.cardSummary)).check(matches(isDisplayed()))
        onView(withText("Computer Science")).check(matches(isDisplayed()))

        // 7. Click View All Sessions
        Log.i(TAG, "Navigating to Sessions List")
        println("UI Test Step 6: Opening full sessions list")
        onView(withId(R.id.btnViewAll)).perform(click())

        // 8. Verify session in list
        onView(withId(R.id.rvSessions)).check(matches(isDisplayed()))
        onView(withText("Computer Science")).check(matches(isDisplayed()))

        Log.i(TAG, "UI Test completed successfully!")
        println("✓ UI Test SUCCESS: All UI assertions passed!")
    }
}
