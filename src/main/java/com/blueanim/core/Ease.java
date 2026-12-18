package com.blueanim.core;

public final class Ease {
    private Ease() {}
    public static float clamp(float v, float lo, float hi) { return v < lo ? lo : Math.min(v, hi); }
    public static float clamp01(float v) { return clamp(v, 0f, 1f); }
    public static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    public static float smooth(float t) { t = clamp01(t); return t * t * (3 - 2 * t); }
    public static float outCubic(float t) { t = clamp01(t); float u = 1 - t; return 1 - u * u * u; }
    public static float inCubic(float t) { t = clamp01(t); return t * t * t; }
    public static float inOutCubic(float t) {
        t = clamp01(t);
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }
    /** 0 before a, 1 after b, linear between. */
    public static float step(float x, float a, float b) { return clamp01((x - a) / (b - a)); }
    /** Triangle envelope: rises a..peak, falls peak..b. */
    public static float tri(float x, float a, float peak, float b) {
        if (x <= a || x >= b) return 0;
        return x < peak ? (x - a) / (peak - a) : (b - x) / (b - peak);
    }
}
