// Minimal stand-in for org.junit.Test / org.junit.Assert, used ONLY because the sandbox cannot
// download JUnit. It mirrors the signatures the Macha pure-JVM tests use. Results from this shim
// are NOT equivalent to a real JUnit run; they only validate test logic.
package org.junit

import kotlin.reflect.KClass

class ShimNone : Throwable()

@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.FUNCTION)
annotation class Test(val expected: KClass<out Throwable> = ShimNone::class)

object Assert {
    private fun fail(msg: String?, default: String): Nothing =
        throw AssertionError(if (msg.isNullOrEmpty()) default else "$msg: $default")

    fun assertTrue(message: String?, condition: Boolean) { if (!condition) fail(message, "expected true") }
    fun assertTrue(condition: Boolean) = assertTrue(null, condition)
    fun assertFalse(message: String?, condition: Boolean) { if (condition) fail(message, "expected false") }
    fun assertFalse(condition: Boolean) = assertFalse(null, condition)
    fun assertNull(message: String?, o: Any?) { if (o != null) fail(message, "expected null but was <$o>") }
    fun assertNull(o: Any?) = assertNull(null, o)
    fun assertNotNull(message: String?, o: Any?) { if (o == null) fail(message, "expected not null") }
    fun assertSame(message: String?, expected: Any?, actual: Any?) { if (expected !== actual) fail(message, "not same: <$expected> vs <$actual>") }
    fun assertSame(expected: Any?, actual: Any?) = assertSame(null, expected, actual)
    fun assertEquals(message: String?, expected: Any?, actual: Any?) {
        if (expected != actual) fail(message, "expected <$expected> but was <$actual>")
    }
    fun assertEquals(expected: Any?, actual: Any?) = assertEquals(null, expected, actual)
    fun assertEquals(message: String?, expected: Double, actual: Double, delta: Double) {
        if (kotlin.math.abs(expected - actual) > delta || expected.isNaN() != actual.isNaN())
            fail(message, "expected <$expected> but was <$actual> (delta $delta)")
    }
    fun assertEquals(expected: Double, actual: Double, delta: Double) = assertEquals(null, expected, actual, delta)
    fun assertEquals(message: String?, expected: Long, actual: Long) = assertEquals(message, expected as Any?, actual as Any?)
}
