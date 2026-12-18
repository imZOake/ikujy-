package com.blueanim.core;

/** Maps animation time to a shot and builds the frame. */
public final class Timeline {
    private Timeline() {}

    /** Length of the reference clip (and of the audio track), in seconds. */
    public static final float DURATION = 24.19f;

    private interface Shot { void run(Ctx c); }

    private static final class Entry {
        final float start, end; final Shot shot;
        Entry(float s, float e, Shot sh) { start = s; end = e; shot = sh; }
    }

    private static final Entry[] SHOTS = {
        new Entry(0.00f, 0.25f, Shots::s01), new Entry(0.25f, 0.50f, Shots::s02), new Entry(0.50f, 1.25f, Shots::s03),
        new Entry(1.25f, 2.25f, Shots::s04), new Entry(2.25f, 3.50f, Shots::s05), new Entry(3.50f, 3.75f, Shots::s06),
        new Entry(3.75f, 5.25f, Shots::s07), new Entry(5.25f, 5.50f, Shots::s08), new Entry(5.50f, 5.75f, Shots::s09),
        new Entry(5.75f, 6.00f, Shots::s10), new Entry(6.00f, 7.75f, Shots::s11), new Entry(7.75f, 8.00f, Shots::s12),
        new Entry(8.00f, 9.25f, Shots::s13), new Entry(9.25f, 10.50f, Shots::s14), new Entry(10.50f, 11.50f, Shots::s15),
        new Entry(11.50f, 11.75f, Shots::s16), new Entry(11.75f, 12.50f, Shots::s17), new Entry(12.50f, 14.00f, Shots::s18),
        new Entry(14.00f, 14.75f, Shots::s19), new Entry(14.75f, 15.50f, Shots::s20), new Entry(15.50f, 16.75f, Shots::s21),
        new Entry(16.75f, 18.75f, Shots::s22), new Entry(18.75f, 20.00f, Shots::s23), new Entry(20.00f, 20.75f, Shots::s24),
        new Entry(20.75f, 21.50f, Shots::s25), new Entry(21.50f, 21.75f, Shots::s26), new Entry(21.75f, 23.00f, Shots::s27),
        new Entry(23.00f, 23.25f, Shots::s28), new Entry(23.25f, DURATION + 0.01f, Shots::s29),
    };

    /** Index (0-based) of the shot playing at time t. */
    public static int shotIndex(float t) {
        for (int i = 0; i < SHOTS.length; i++) if (t < SHOTS[i].end) return i;
        return SHOTS.length - 1;
    }

    public static int shotCount() { return SHOTS.length; }

    /**
     * Builds the 3D scene and overlays for time t (seconds since the audio started).
     * The caption panel is added separately by the renderer from {@link Dialogue}.
     */
    public static FrameScene build(float t, float aspect, boolean slimSkin) {
        FrameScene fs = new FrameScene();
        fs.aspect = aspect;
        fs.slimSkin = slimSkin;
        t = Ease.clamp(t, 0f, DURATION);
        Entry e = SHOTS[shotIndex(t)];
        Ctx c = new Ctx(t, e.start, e.end, fs);
        e.shot.run(c);
        c.finish();
        return fs;
    }
}
