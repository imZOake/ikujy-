package com.blueanim.core;

/** Layout of the bottom caption panel (measured from the reference at 1280x720) and its round portrait. */
public final class Caption {
    private Caption() {}

    public static final float CX = 0.5f;
    public static final float PORTRAIT_CY = 614f / 720f;
    public static final float PORTRAIT_DIAM = 32f / 720f;   // of screen height
    public static final float NAME_CY = 637f / 720f;
    public static final float TEXT_CY = 654f / 720f;
    public static final float FONT_PX = 12.5f / 720f;        // font line height as fraction of screen height

    /**
     * Adds the circular portrait (the player's face + hat layer from the skin) to the overlay, built from
     * vertical strips clipped by the circle so no stencil or shader is needed.
     */
    public static void portrait(Overlay o, float aspect, float alpha) {
        if (alpha <= 0.002f) return;
        int a = (int) (Ease.clamp01(alpha) * 255);
        float ry = PORTRAIT_DIAM / 2f, rx = ry / aspect;
        // soft dark backdrop disc
        int disc = ((int) (a * 0.38f) << 24) | 0x0A1020;
        int seg = 28;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            o.quad(Blend.NORMAL, CX, PORTRAIT_CY,
                CX + (float) Math.cos(a0) * rx * 1.06f, PORTRAIT_CY + (float) Math.sin(a0) * ry * 1.06f,
                CX + (float) Math.cos(a1) * rx * 1.06f, PORTRAIT_CY + (float) Math.sin(a1) * ry * 1.06f,
                CX + (float) Math.cos(a1) * rx * 1.06f, PORTRAIT_CY + (float) Math.sin(a1) * ry * 1.06f, disc, disc, disc, disc);
        }
        int white = (a << 24) | 0xFFFFFF;
        int strips = 32;
        // face (8,8)-(16,16) then hat layer (40,8)-(48,16) on top
        for (int pass = 0; pass < 2; pass++) {
            float tu = pass == 0 ? 8f : 40f, tv = 8f;
            for (int i = 0; i < strips; i++) {
                float f0 = i / (float) strips, f1 = (i + 1) / (float) strips;
                float cx0 = (f0 * 2 - 1), cx1 = (f1 * 2 - 1); // -1..1 across the circle
                float cm = (cx0 + cx1) / 2f;
                float half = (float) Math.sqrt(Math.max(0, 1 - cm * cm)); // chord half-height as fraction of radius
                if (half < 0.02f) continue;
                float x0 = CX + cx0 * rx, x1 = CX + cx1 * rx;
                float y0 = PORTRAIT_CY - half * ry, y1 = PORTRAIT_CY + half * ry;
                float u0 = (tu + f0 * 8f) / 64f, u1 = (tu + f1 * 8f) / 64f;
                float v0 = (tv + 4f - half * 4f) / 64f, v1 = (tv + 4f + half * 4f) / 64f;
                o.skinQuad(x0, y0, x1, y0, x1, y1, x0, y1, u0, v0, u1, v1, white);
            }
        }
    }
}
