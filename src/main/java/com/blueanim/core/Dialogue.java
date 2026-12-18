package com.blueanim.core;

/**
 * The caption panel's script, copied exactly from the reference video (timings measured on the
 * 24.19 s clip). Only the speaker name is dynamic (the player's Minecraft username).
 */
public final class Dialogue {
    private Dialogue() {}

    public static final int WHITE = 0xFFFFFF, RED = 0xE01818, NAME_BLUE = 0x2A46E8;

    public static final class Seg {
        public final String text; public final int rgb;
        Seg(String t, int c) { text = t; rgb = c; }
    }

    public static final class Line {
        public final Seg[] segs; public final float typeStart, typeEnd, hideAt, fadeStart, fadeEnd; public final int length;
        Line(float ts, float te, float hide, float fs, float fe, Seg... segs) {
            this.segs = segs; typeStart = ts; typeEnd = te; hideAt = hide; fadeStart = fs; fadeEnd = fe;
            int n = 0; for (Seg s : segs) n += s.text.length(); length = n;
        }
    }

    public static final Line[] LINES = {
        new Line(3.60f, 5.75f, 6.30f, -1, -1, new Seg("My impossible challenge,", WHITE)),
        new Line(6.50f, 7.75f, 8.10f, -1, -1, new Seg("SO LET'S DO THIS!", WHITE)),
        new Line(8.25f, 10.75f, 12.00f, -1, -1, new Seg("YOU PIECE OF ", WHITE), new Seg("TRASH!", RED)),
        new Line(16.00f, 16.75f, 17.20f, -1, -1, new Seg("loved...", WHITE)),
        new Line(17.25f, 18.75f, 22.50f, 21.75f, 22.25f, new Seg("I want to be loved...", WHITE)),
    };

    /** Panel visibility windows: {fadeInStart, fadeInEnd, fadeOutStart, fadeOutEnd}. */
    public static final float[][] PANELS = {
        {3.40f, 3.60f, 11.50f, 12.00f},
        {15.75f, 16.00f, 22.00f, 22.50f},
    };

    public static final class State {
        public float panelAlpha;
        public float textAlpha;
        public Line line;      // null when no text is visible
        public int typedChars; // characters revealed so far
    }

    public static State at(float t) {
        State s = new State();
        for (float[] w : PANELS) {
            float a = Ease.step(t, w[0], w[1]) * (1f - Ease.step(t, w[2], w[3]));
            s.panelAlpha = Math.max(s.panelAlpha, a);
        }
        for (Line l : LINES) {
            if (t >= l.typeStart && t < l.hideAt) {
                s.line = l;
                s.typedChars = Math.round(l.length * Ease.step(t, l.typeStart, l.typeEnd));
                s.textAlpha = l.fadeStart < 0 ? 1f : 1f - Ease.step(t, l.fadeStart, l.fadeEnd);
                break;
            }
        }
        return s;
    }
}
