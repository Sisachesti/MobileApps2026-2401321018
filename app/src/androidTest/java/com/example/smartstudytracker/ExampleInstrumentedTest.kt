package com.example.smartstudytracker

import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val packageName = appContext.packageName

        Log.i("ExampleInstrumentedTest", "App context package name: $packageName")
        println("Instrumented Test Executed: Package name is $packageName")

        assertEquals("com.example.smartstudytracker", packageName)
    }
}
