import org.junit.Test
import java.io.File
import java.lang.reflect.InvocationTargetException

/** Runs every @Test method found in the compiled test classes directory. */
fun main(args: Array<String>) {
    val root = File(args[0])
    val classes = root.walkTopDown().filter { it.isFile && it.name.endsWith("Test.class") }
        .map { it.relativeTo(root).path.removeSuffix(".class").replace('/', '.') }.sorted().toList()
    var passed = 0; var failed = 0
    for (cn in classes) {
        val clazz = Class.forName(cn)
        for (m in clazz.declaredMethods.sortedBy { it.name }) {
            val ann = m.getAnnotation(Test::class.java) ?: continue
            val label = "$cn.${m.name}"
            try {
                val inst = clazz.getDeclaredConstructor().newInstance()
                m.isAccessible = true
                m.invoke(inst)
                if (ann.expected != org.junit.ShimNone::class) {
                    throw AssertionError("expected ${ann.expected.qualifiedName} was not thrown")
                }
                passed++; println("PASS  $label")
            } catch (e: InvocationTargetException) {
                val cause = e.targetException
                if (ann.expected.java.isInstance(cause)) { passed++; println("PASS  $label") }
                else { failed++; println("FAIL  $label -> $cause") }
            } catch (e: Throwable) {
                failed++; println("FAIL  $label -> $e")
            }
        }
    }
    println("SUMMARY passed=$passed failed=$failed")
    if (failed > 0) kotlin.system.exitProcess(1)
}
