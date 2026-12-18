package com.blueanim.core;

/** Stateless deterministic hash noise, so effects are identical every playback and every frame. */
public final class Rng {
    private Rng() {}
    public static float h(int n) {
        n = (n << 13) ^ n;
        n = n * (n * n * 15731 + 789221) + 1376312589;
        return ((n & 0x7fffffff) / (float) 0x7fffffff);
    }
    public static float h(int seed, int i) { return h(seed * 7919 + i * 104729 + 13); }
    public static float range(int seed, int i, float lo, float hi) { return lo + (hi - lo) * h(seed, i); }
    public static float sgn(int seed, int i) { return h(seed, i) * 2f - 1f; }
}
