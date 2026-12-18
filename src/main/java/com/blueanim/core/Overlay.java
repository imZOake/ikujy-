package com.blueanim.core;

import java.util.ArrayList;
import java.util.List;

/** 2D quads in normalised screen space (x right 0..1, y down 0..1), drawn in insertion order. */
public final class Overlay {
    public static final class Q {
        public final Blend blend;
        public final boolean skin;       // sample the player's skin texture
        public final float[] xy = new float[8];
        public final float[] uv = new float[8];
        public final int[] col = new int[4];
        Q(Blend b, boolean skin) { this.blend = b; this.skin = skin; }
    }

    public final List<Q> quads = new ArrayList<>();

    public void quad(Blend b, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3,
                     int c0, int c1, int c2, int c3) {
        Q q = new Q(b, false);
        float[] p = {x0, y0, x1, y1, x2, y2, x3, y3};
        System.arraycopy(p, 0, q.xy, 0, 8);
        q.col[0] = c0; q.col[1] = c1; q.col[2] = c2; q.col[3] = c3;
        quads.add(q);
    }

    public void rect(Blend b, float x0, float y0, float x1, float y1, int argb) {
        quad(b, x0, y0, x1, y0, x1, y1, x0, y1, argb, argb, argb, argb);
    }

    /** Vertical gradient rect: top colour to bottom colour. */
    public void gradV(Blend b, float x0, float y0, float x1, float y1, int top, int bottom) {
        quad(b, x0, y0, x1, y0, x1, y1, x0, y1, top, top, bottom, bottom);
    }

    /** Textured (skin) quad; corners TL,TR,BR,BL with matching uv. */
    public void skinQuad(float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3,
                         float u0, float v0, float u1, float v1, int argb) {
        Q q = new Q(Blend.NORMAL, true);
        float[] p = {x0, y0, x1, y1, x2, y2, x3, y3};
        System.arraycopy(p, 0, q.xy, 0, 8);
        float[] t = {u0, v0, u1, v0, u1, v1, u0, v1};
        System.arraycopy(t, 0, q.uv, 0, 8);
        java.util.Arrays.fill(q.col, argb);
        quads.add(q);
    }

    /** Colour-inverts the framebuffer by the given amount (0..1). */
    public void invert(float amount) {
        int a = Math.max(0, Math.min(255, (int) (amount * 255)));
        int c = (a << 24) | (a << 16) | (a << 8) | a;
        rect(Blend.INVERT, 0, 0, 1, 1, c);
    }

    public void flash(int rgb, float alpha) {
        int a = Math.max(0, Math.min(255, (int) (alpha * 255)));
        rect(Blend.NORMAL, 0, 0, 1, 1, (a << 24) | (rgb & 0xFFFFFF));
    }

    /** Dark edge vignette built from four gradient strips plus corners; strength 0..1. */
    public void vignette(float strength, int rgb) {
        if (strength <= 0.001f) return;
        int edge = ((int) (Math.min(1f, strength) * 255) << 24) | (rgb & 0xFFFFFF);
        int none = rgb & 0xFFFFFF;
        float w = 0.30f;
        quad(Blend.NORMAL, 0, 0, w, 0, w, 1, 0, 1, edge, none, none, edge);
        quad(Blend.NORMAL, 1 - w, 0, 1, 0, 1, 1, 1 - w, 1, none, edge, edge, none);
        float h = 0.38f;
        quad(Blend.NORMAL, 0, 0, 1, 0, 1, h, 0, h, edge, edge, none, none);
        quad(Blend.NORMAL, 0, 1 - h, 1, 1 - h, 1, 1, 0, 1, none, none, edge, edge);
    }
}
