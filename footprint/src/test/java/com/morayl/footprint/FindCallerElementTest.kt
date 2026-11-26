package com.morayl.footprint

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FindCallerElementTest {

    private fun frame(className: String, fileName: String?) =
        StackTraceElement(className, "method", fileName, 1)

    private val vmFrame = frame("dalvik.system.VMStack", "VMStack.java")
    private val threadFrame = frame("java.lang.Thread", "Thread.java")

    @Test
    fun skipsFootprintFramesAndReturnsCaller() {
        val caller = frame("com.example.SampleActivity", "SampleActivity.kt")
        val elements = arrayOf(
            vmFrame,
            threadFrame,
            frame("com.morayl.footprint.FootprintKt", "Footprint.kt"),
            frame("com.morayl.footprint.FootprintKt", "Footprint.kt"),
            caller,
        )

        assertEquals(caller, findCallerElement(elements, startIndex = 2))
    }

    @Test
    fun skipsUserWrapperWhoseFileNameStartsWithFootprint() {
        val caller = frame("com.example.SampleActivity", "SampleActivity.kt")
        val elements = arrayOf(
            vmFrame,
            threadFrame,
            frame("com.morayl.footprint.FootprintKt", "Footprint.kt"),
            frame("com.example.FootprintWrapperKt", "FootprintWrapper.kt"),
            caller,
        )

        assertEquals(caller, findCallerElement(elements, startIndex = 2))
    }

    @Test
    fun skipsFramesWithoutFileName() {
        val caller = frame("com.example.SampleActivity", "SampleActivity.kt")
        val elements = arrayOf(
            vmFrame,
            threadFrame,
            frame("com.morayl.footprint.FootprintKt", "Footprint.kt"),
            frame("com.example.Unknown", null),
            caller,
        )

        assertEquals(caller, findCallerElement(elements, startIndex = 2))
    }

    @Test
    fun returnsNullWhenNoCallerFound() {
        val elements = arrayOf(
            vmFrame,
            threadFrame,
            frame("com.morayl.footprint.FootprintKt", "Footprint.kt"),
        )

        assertNull(findCallerElement(elements, startIndex = 2))
    }
}
