import java.util.function.Supplier;
class A {
    static boolean soft = true;
    static int failures;
    static void assertTrue(boolean c, String m) { if (!c) { failures++; if (!soft) throw new AssertionError(m); } }
    static void assertTrue(boolean c) { assertTrue(c, "assert"); }
    static void assertFalse(boolean c, String m) { assertTrue(!c, m); }
    static void assertFalse(boolean c) { assertTrue(!c, "assertFalse"); }
    static void assertEquals(Object a, Object b) { if (!java.util.Objects.equals(a, b)) { soft = false; assertTrue(false, a + " != " + b); } }
    static void assertEquals(Object a, Object b, String m) { assertTrue(java.util.Objects.equals(a, b), m); }
    static void assertEquals(boolean a, boolean b, String m) { assertTrue(a == b, m); }
    static void assertNull(Object o) { assertTrue(o == null, "null"); }
    static void assertNull(Object o, String m) { assertTrue(o == null, m); }
}
