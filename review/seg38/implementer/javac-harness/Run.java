import java.lang.reflect.Method;
public class Run {
    public static void main(String[] a) throws Exception {
        Class<?> c = Class.forName(a[0]);
        int fail = 0;
        for (int i = 1; i < a.length; i++) {
            Method m = c.getDeclaredMethod(a[i]);
            m.setAccessible(true);
            var ctor = c.getDeclaredConstructor(); ctor.setAccessible(true);
            long t0 = System.nanoTime();
            try { m.invoke(ctor.newInstance()); System.out.println("PASS " + a[i] + " " + (System.nanoTime() - t0) / 1_000_000 + " ms"); }
            catch (java.lang.reflect.InvocationTargetException e) { fail++; System.out.println("FAIL " + a[i] + ": " + e.getCause()); }
        }
        System.out.println(fail + " failed");
    }
}
