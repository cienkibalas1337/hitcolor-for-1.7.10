package pl.hitcolor.core;

import org.lwjgl.opengl.GL11;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.ConcurrentHashMap;

public class HitColorHook {
    public static volatile boolean enabled = true;
    public static volatile float red = 1f, green = 0f, blue = 0f, alpha = 0.4f;

    private static final ConcurrentHashMap<String, MethodHandle> HANDLES = new ConcurrentHashMap<String, MethodHandle>();

    public static void set(boolean en, int r, int g, int b, int alphaPercent) {
        enabled = en;
        red = r / 255f;
        green = g / 255f;
        blue = b / 255f;
        alpha = alphaPercent / 100f;
    }

    /** Wywolywane zamiast oryginalnego glColor4f; owner = "pakiet/Klasa.glColor4f". */
    public static void color4f(float r, float g, float b, float a, String owner) {
        // Vanilla hit overlay: (jasnosc, 0, 0, 0.4)
        if (enabled && g == 0.0F && b == 0.0F && a == 0.4F) {
            r = red; g = green; b = blue; a = alpha;
        }
        try {
            MethodHandle mh = HANDLES.get(owner);
            if (mh == null) {
                int dot = owner.lastIndexOf('.');
                String cls = owner.substring(0, dot).replace('/', '.');
                String method = owner.substring(dot + 1);
                mh = MethodHandles.lookup().findStatic(Class.forName(cls), method,
                        MethodType.methodType(void.class, float.class, float.class, float.class, float.class));
                HANDLES.put(owner, mh);
            }
            mh.invokeExact(r, g, b, a);
        } catch (Throwable t) {
            GL11.glColor4f(r, g, b, a);
        }
    }
}
