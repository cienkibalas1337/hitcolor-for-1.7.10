package pl.hitcolor.core;

import org.lwjgl.opengl.GL11;

public class HitColorHook {
    public static volatile boolean enabled = true;
    public static volatile float red = 1f, green = 0f, blue = 0f, alpha = 0.4f;

    public static void set(boolean en, int r, int g, int b, int alphaPercent) {
        enabled = en;
        red = r / 255f;
        green = g / 255f;
        blue = b / 255f;
        alpha = alphaPercent / 100f;
    }

    /** Wywolywane zamiast GL11.glColor4f w doRender. */
    public static void color4f(float r, float g, float b, float a) {
        // Vanilla hit overlay: (jasnosc, 0, 0, 0.4)
        if (enabled && g == 0.0F && b == 0.0F && a == 0.4F) {
            GL11.glColor4f(red, green, blue, alpha);
        } else {
            GL11.glColor4f(r, g, b, a);
        }
    }
}
