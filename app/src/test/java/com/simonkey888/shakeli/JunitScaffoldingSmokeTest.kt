package com.simonkey888.shakeli

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * This is a basic JUnit test execution test.
 *
 * It does not test any actual application behavior or verify project correctness.
 * Its sole purpose is to verify that the JUnit harness can be compiled,
 * executed, and reported correctly by Gradle within the test environment.
 */
class JunitScaffoldingSmokeTest {
    @Test
    fun testJUnitExecutionEnvironment() {
        val expected = 2
        val actual = 1 + 1
        assertEquals("JUnit harness should be able to evaluate simple integer arithmetic.", expected, actual)
    }
}
