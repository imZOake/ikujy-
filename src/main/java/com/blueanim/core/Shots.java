package com.blueanim.core;

import static com.blueanim.core.Ctx.argb;
import static com.blueanim.core.Ctx.withAlpha;

/** One method per shot, matching ANIMATION_BREAKDOWN.md (S01..S29). */
final class Shots {
    private Shots() {}

    static final V3 AV = new V3(-16f, 0f, 2f);
    static final int FULL = 0xFFFFFFFF, DIM = 0xFF8C98BC;
    static final int CYAN = 0x40E8D0, TEAL = 0x20C8B0, BLUE = 0x3C78FF, ICE = 0xB4D2FF, PINK = 0xFF8CC8, ORANGE = 0xFF9650, WHITE = 0xFFFFFF;
    static final V3 Y = new V3(0, 1, 0);

    static float[] cam(float ex, float ey, float ez, float tx, float ty, float tz, float roll, float fov) {
        return new float[] {ex, ey, ez, tx, ty, tz, roll, fov};
    }

    // ---------------------------------------------------------------------------------------------
    /** S01 0.00-0.25 extreme close-up of the kick, ball in the left foreground. */
    static void s01(Ctx c) {
        c.sky(argb(255, 6, 14, 40), argb(255, 12, 30, 60));
        c.stage(0.85f);
        c.camLerp(cam(AV.x + 1.5f, 1.15f, AV.z + 2.0f, AV.x - 0.2f, 0.85f, AV.z, -14, 86),
                  cam(AV.x + 1.3f, 1.12f, AV.z + 1.8f, AV.x - 0.2f, 0.85f, AV.z, -10, 84), c.p);
        c.shake(0.02f, 1f);
        c.avatar(AV, -62, Pose.lerp(Pose.KICK_WINDUP, Pose.KICK_THROUGH, Ease.smooth(c.p * 3)), 1f, FULL);
        c.ball(AV.add(-0.95f - c.p * 0.2f, 0.42f, 0.75f), 0.52f, c.t * 700, new V3(0.3f, 1, 0.2f), 0f, 1f);
        c.over.vignette(0.35f, 0x000814);
    }

    /** S02 0.25-0.50 impact: teal slash burst fills the frame. */
    static void s02(Ctx c) {
        c.sky(argb(255, 6, 14, 40), argb(255, 12, 30, 60));
        c.stage(0.85f);
        c.camLerp(cam(AV.x + 1.3f, 1.12f, AV.z + 1.8f, AV.x - 0.2f, 0.85f, AV.z, -10, 84),
                  cam(AV.x + 1.0f, 1.1f, AV.z + 1.6f, AV.x - 0.5f, 0.9f, AV.z + 0.3f, -4, 80), c.p);
        c.shake(0.06f, 1.6f);
        c.avatar(AV, -62, Pose.KICK_THROUGH, 1f, FULL);
        V3 b = AV.add(Ease.lerp(-1.15f, -0.5f, c.p), Ease.lerp(0.42f, 0.8f, c.p), Ease.lerp(0.75f, 1.1f, c.p));
        c.ball(b, Ease.lerp(0.52f, 0.9f, c.p), c.t * 900, new V3(0.3f, 1, 0.2f), 0.15f, 1f);
        c.glow(b, 2.6f, withAlpha(CYAN, 0.8f));
        for (int i = 0; i < 16; i++) {
            float a = i / 16f * 6.28f + Rng.h(2, i);
            V3 d = c.right.mul((float) Math.cos(a)).add(c.up.mul((float) Math.sin(a)));
            c.streak(b.add(d.mul(0.5f)), b.add(d.mul(2.2f + 1.5f * Rng.h(3, i))), 0.07f, withAlpha(CYAN, 0.9f));
        }
        c.burst(21, 60, b, 5f, 2f, c.lt, 0.5f, 0.08f, new int[] {argb(255, 90, 255, 220), argb(255, 160, 255, 255), argb(255, 60, 220, 160)}, Layer.ADD);
        c.over.flash(TEAL, 0.38f * (1 - c.p));
    }

    /** S03 0.50-1.25 ball sweeps right and fills the frame; green shockwave ring. */
    static void s03(Ctx c) {
        c.sky(argb(255, 6, 14, 40), argb(255, 12, 30, 60));
        c.stage(0.85f);
        c.camLerp(cam(AV.x - 0.6f, 1.2f, AV.z + 2.7f, AV.x + 0.6f, 1.0f, AV.z, 6, 68),
                  cam(AV.x - 0.3f, 1.15f, AV.z + 2.4f, AV.x + 0.9f, 1.0f, AV.z - 0.3f, 3, 64), Ease.smooth(c.p));
        c.shake(0.015f, 1f);
        V3 ap = AV.add(-0.9f, 0, -0.6f);
        c.avatar(ap, -70, Pose.lerp(Pose.KICK_THROUGH, Pose.FOLLOW, Ease.smooth(c.p * 2)), 1f, FULL);
        V3 b = AV.add(Ease.lerp(0.9f, 1.8f, c.p), Ease.lerp(0.9f, 1.05f, c.p), Ease.lerp(0.6f, -0.4f, c.p));
        c.ball(b, Ease.lerp(0.75f, 1.0f, c.p), c.t * 500, new V3(0.3f, 1, 0.2f), 0.1f, 1f);
        float rp = Ease.clamp01(c.lt / 0.3f);
        if (c.lt < 0.5f) c.ring(ap.add(0, 0.05f, 0), Y, 0.4f + rp * 2.8f, 0.7f + rp * 3.3f, withAlpha(0x50FF90, 0.7f * (1 - rp)), Layer.ADD);
        c.glow(b.add(-0.4f, 0, 0.3f), 1.5f, withAlpha(CYAN, 0.35f * (1 - c.p)));
        c.over.vignette(0.3f, 0x000814);
    }

    /** S04 1.25-2.25 wide static, ball drops away toward the goal. */
    static void s04(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(0.95f);
        c.cam(-4f, 1.4f, 9f, -21f, 2.3f, -1.5f, 0, 56);
        float k = c.p;
        float y = 0.34f + 2.7f * (1 - k) * (1 - k);
        V3 b = new V3(Ease.lerp(-6f, -15f, k), y, Ease.lerp(5f, -1.2f, k));
        c.ball(b, 0.34f, c.t * 300, new V3(1, 0.2f, 0.1f), 0f, 1f);
        c.avatar(new V3(-25.3f, 0, -3.2f), 70, Pose.STAND, 1f, argb(255, 90, 140, 255));
        c.over.vignette(0.25f, 0x000814);
    }

    /** S05 2.25-3.50 a giant limb sweeps through the frame trailing ink slashes and petals. */
    static void s05(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 14, 34, 70));
        c.stage(0.55f);
        c.cam(-9f, 1.6f, 8f, -9f, 1.4f, 0f, 4, 62);
        float k = c.p;
        M4 root = new M4().translate(Ease.lerp(-9.6f, -7.4f, k), Ease.lerp(0.0f, -3.2f, k), Ease.lerp(-1.0f, 1.8f, k))
                .rotY(Ease.lerp(-30, 40, k)).rotZ(Ease.lerp(-6, 38, k)).scale(7f, 7f, 7f);
        c.avatar(root, Pose.lerp(Pose.KICK_THROUGH, Pose.FOLLOW, k), argb(255, 205, 220, 255));
        for (int i = 0; i < 16; i++) {
            float x0 = 0.1f + 0.8f * Rng.h(5, i), y0 = Rng.h(6, i) * 0.3f;
            float a = Rng.sgn(7, i) * 0.25f;
            c.ink(x0, y0, x0 + a, y0 + 0.5f + 0.5f * Rng.h(8, i), 0.012f + 0.02f * Rng.h(9, i), argb(210, 6, 8, 14));
        }
        if (c.lt > 0.25f) {
            int[] pal = {argb(255, 255, 170, 205), argb(255, 255, 255, 255), argb(255, 255, 150, 80), argb(255, 255, 120, 180)};
            c.burst(55, 90, new V3(-8.6f, 0.4f, 4.6f), 4.5f, 3f, c.lt - 0.25f, 1.1f, 0.14f, pal, Layer.ALPHA);
        }
        c.over.vignette(0.55f, 0x000814);
    }

    /** S06 3.50-3.75 dark night, avatar stands. */
    static void s06(Ctx c) {
        c.sky(argb(255, 1, 2, 10), argb(255, 4, 12, 40));
        c.ground(argb(255, 6, 20, 30), 200, -0.02f);
        c.cam(0.2f, 1.45f, 6.6f, 0.6f, 1.15f, 0f, 0, 50);
        c.avatar(new V3(0.8f, 0, 0), -10, Pose.AURA, 1f, DIM);
        c.over.vignette(0.8f, 0x000208);
    }

    /** S07 3.75-5.25 lightning-charged ball drifts into the middle. */
    static void s07(Ctx c) {
        c.sky(argb(255, 1, 2, 10), argb(255, 4, 12, 40));
        c.ground(argb(255, 6, 20, 30), 200, -0.02f);
        c.cam(0.2f, 1.45f, 6.6f, 0.6f, 1.15f, 0f, 0, 50);
        float k = Ease.outCubic(c.p);
        V3 b = new V3(Ease.lerp(-3.4f, -1.1f, k), Ease.lerp(1.5f, 0.95f, k), Ease.lerp(4.2f, 0.4f, k));
        c.avatar(new V3(1.5f, 0, -1.0f), -35, Pose.AURA, 1f, DIM);
        float r = Ease.lerp(1.25f, 0.55f, k);
        c.ball(b, r, c.t * 160, new V3(0.4f, 1, 0.1f), 0.25f + 0.2f * Ease.step(c.p, 0.5f, 1f), 0.55f);
        c.glow(b, r * 2.8f, withAlpha(0x2C6CFF, 0.55f));
        int fr = (int) (c.t * 18);
        for (int i = 0; i < 6; i++) {
            float a = Rng.h(fr, i) * 6.28f, b2 = Rng.sgn(fr, i + 9);
            V3 d = c.right.mul((float) Math.cos(a)).add(c.up.mul((float) Math.sin(a)));
            c.bolt(b.add(d.mul(r * 0.9f)), b.add(d.mul(r * (1.8f + Rng.h(fr, i + 3)))).add(0, b2 * 0.2f, 0), fr * 13 + i, 0.12f * r, 0.03f * r + 0.012f, argb(255, 150, 200, 255));
        }
        c.over.vignette(0.8f, 0x000208);
    }

    /** S08 5.25-5.50 avatar faces camera, green sparks at the feet. */
    static void s08(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 14, 34, 70));
        c.stage(0.5f);
        c.cam(0f, 1.55f, 3.9f, 0f, 1.25f, 0f, 0, 52);
        c.avatar(new V3(0, 0, 0), 0, Pose.lerp(Pose.STAND, Pose.AURA, 0.5f), 1f, FULL);
        c.burst(81, 40, new V3(0, 0.1f, 0.2f), 1.6f, 1f, c.lt, 0.5f, 0.07f, new int[] {argb(255, 120, 255, 140), argb(255, 200, 255, 160)}, Layer.ADD);
        c.over.vignette(0.45f, 0x000814);
    }

    /** S09 5.50-5.75 confetti burst fills the screen. */
    static void s09(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 14, 34, 70));
        c.stage(0.5f);
        c.cam(0f, 1.55f, 3.9f, 0f, 1.25f, 0f, 0, 52);
        c.avatar(new V3(0, 0, 0), 0, Pose.AURA, 1f, FULL);
        int[] pal = {argb(255, 255, 150, 80), argb(255, 255, 140, 200), argb(255, 255, 255, 255), argb(255, 255, 200, 120)};
        c.burst(91, 190, new V3(0, 1.1f, 0.4f), 7f, 1.5f, 0.05f + c.lt * 1.8f, 1.6f, 0.2f, pal, Layer.ADD);
        c.burst(92, 120, new V3(0, 1.0f, 1.2f), 6f, 1.5f, 0.1f + c.lt * 1.6f, 1.6f, 0.26f, pal, Layer.ALPHA);
        c.over.flash(ORANGE & 0xFFFFFF, 0.18f);
    }

    /** S10 5.75-6.00 low angle at the goal and LED boards. */
    static void s10(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(0.9f);
        c.cam(-17f, 0.45f, 7f, -25.5f, 1.7f, -1f, 0, 60);
        c.avatar(new V3(-24.2f, 0, 2.2f), 90, Pose.STAND, 1f, argb(255, 90, 140, 255));
    }

    /** S11 6.00-7.75 low angle, avatar leans into the kick, flare star grows. */
    static void s11(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(0.85f);
        V3 ap = new V3(-18.2f, 0, 1.6f);
        float k = Ease.smooth(c.p);
        c.camLerp(cam(-13.5f, 0.55f, 7.2f, ap.x, 1.0f, ap.z, 8, 72),
                  cam(-16.2f, 0.7f, 4.4f, ap.x - 0.1f, 1.05f, ap.z, -4, 54), k);
        c.shake(0.012f, 1f);
        Avatar.Rig rig = c.avatar(ap, 20, Pose.lerp(Pose.KICK_WINDUP, Pose.LEAN_KICK, Ease.smooth(c.p * 1.6f)), 1f, argb(255, 225, 235, 255));
        c.ball(ap.add(0.9f, 0.3f, 0.85f), 0.34f, c.t * 120, new V3(1, 0.2f, 0.1f), 0.05f, 1f);
        V3 fp = rig.torso(-3f, 8f, 5f);
        float sc = Ease.step(c.lt, 0.2f, 1.2f);
        c.glow(fp, 0.9f * sc + 0.1f, withAlpha(0x4C8CFF, 0.8f));
        c.star(fp, 2.6f * sc + 0.1f, 8f, argb(255, 210, 235, 255));
        for (int i = 0; i < 6; i++) {
            float a = i / 6f * 6.28f + 0.4f;
            V3 d = c.right.mul((float) Math.cos(a)).add(c.up.mul((float) Math.sin(a)));
            c.streak(fp.add(d.mul(0.3f)), fp.add(d.mul(2.2f * sc + 0.2f)), 0.05f, withAlpha(ICE, 0.7f));
        }
        c.over.vignette(0.3f, 0x000814);
    }

    /** S12 7.75-8.00 blue radial speed-line burst with a diagonal beam. */
    static void s12(Ctx c) {
        c.sky(argb(255, 16, 60, 190), argb(255, 6, 20, 90));
        c.radialLines(12, 70, 0.05f, 1.3f, argb(255, 220, 240, 255), c.lt * 0.15f);
        float b = 0.5f + 0.1f * c.p;
        c.over.quad(Blend.ADDITIVE, b - 0.04f, 0, b + 0.06f, 0, b - 0.28f, 1, b - 0.38f, 1,
            argb(0, 255, 255, 255), argb(200, 220, 240, 255), argb(200, 220, 240, 255), argb(0, 255, 255, 255));
        c.over.vignette(0.5f, 0x000820);
    }

    /** S13 8.00-9.25 void, blue flame aura, slow push-in. */
    static void s13(Ctx c) {
        c.sky(argb(255, 0, 2, 12), argb(255, 2, 8, 34));
        c.camLerp(cam(0f, 1.35f, 6.2f, 0f, 1.15f, 0f, 0, 54), cam(0f, 1.3f, 5.0f, 0f, 1.15f, 0f, 0, 54), c.p);
        c.stars(13, 90, 0.35f);
        c.avatar(new V3(0, 0.45f, 0), 12, Pose.AURA, 1f, argb(255, 215, 225, 255));
        c.ball(new V3(0, 0.05f, 0.5f), 0.55f, c.t * 40, new V3(0.2f, 1, 0.1f), 0f, 0.28f);
        c.flames(new V3(0, 0.6f, 0), 2.6f, 1.0f, 70, 0x2C70FF, 1f);
        c.glow(new V3(0, 1.3f, -0.2f), 3.2f, withAlpha(0x2050E0, 0.35f + 0.1f * (float) Math.sin(c.t * 25)));
        int fr = (int) (c.t * 14);
        for (int i = 0; i < 5; i++) {
            float sx = (i % 2 == 0 ? -1 : 1) * (3.0f + Rng.h(fr, i));
            float sy = (i < 3 ? -1 : 1) * (1.2f + 1.3f * Rng.h(fr, i + 5));
            c.bolt(new V3(sx, sy, -1f), new V3(sx * 0.35f, sy * 0.25f + 1.0f, -0.4f), fr * 7 + i, 0.25f, 0.06f, argb(255, 70, 140, 255));
        }
        c.over.vignette(0.55f, 0x000208);
    }

    /** S14 9.25-10.50 fast push-in to the face, tilting into a Dutch angle. */
    static void s14(Ctx c) {
        c.sky(argb(255, 0, 3, 22), argb(255, 4, 20, 90));
        float k = Ease.inOutCubic(c.p);
        c.camLerp(cam(0.7f, 1.55f, 2.3f, 0f, 1.35f, 0f, 0, 60), cam(0.35f, 1.62f, 0.95f, 0f, 1.55f, 0f, 34, 78), k);
        c.stars(13, 60, 0.3f);
        Avatar.Rig rig = c.avatar(new V3(0, 0.45f, 0), 12, Pose.AURA, 1f, argb(255, 215, 225, 255));
        c.flames(new V3(0, 0.6f, 0), 2.6f, 1.0f, 50, 0x2C70FF, 1f);
        V3 hc = rig.head(0, 4, 0);
        for (int i = 0; i < 8; i++) {
            float a = i * 0.9f + c.t * 3;
            c.glow(hc.add(c.right.mul((float) Math.cos(a) * 0.6f)).add(c.up.mul((float) Math.sin(a) * 0.5f)), 0.45f, withAlpha(0x2A5CFF, 0.45f));
        }
        c.over.vignette(0.6f, 0x000208);
    }

    /** S15 10.50-11.50 inverted high-key stadium, ink swoosh, sparkle, spinning black ring. */
    static void s15(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(1.1f);
        c.cam(-11.5f, 1.1f, 6.4f, -16.4f, 1.1f, 1.8f, -8f + 10 * c.p, 62);
        c.shake(0.03f, 1.3f);
        Avatar.Rig rig = c.avatar(new V3(-16.3f, 0, 1.6f), 40, Pose.lerp(Pose.LEAN_KICK, Pose.FOLLOW, c.p), 1f, FULL);
        c.over.invert(c.t < 11.25f ? 1f : 1f);
        if (c.t >= 11.25f) c.over.flash(0x808080, 0.45f);
        // black ink swoosh
        float s = Ease.outCubic(Ease.step(c.lt, 0.1f, 0.6f));
        c.over.quad(Blend.NORMAL, 0.50f, 0.05f, 0.50f + 0.18f * s, 0.06f + 0.1f * s, 0.46f + 0.24f * s, 0.45f * s + 0.05f, 0.44f, 0.04f,
            argb(255, 6, 8, 14), argb(255, 6, 8, 14), argb(255, 6, 8, 14), argb(255, 6, 8, 14));
        if (c.lt >= 0.2f && c.lt < 0.6f) {
            float k = 1 - Math.abs((c.lt - 0.4f) / 0.2f);
            drawStar2D(c.over, 0.84f, 0.55f, 0.07f * k + 0.02f, c.fs.aspect);
        }
        if (c.t >= 11.0f) ring2D(c.over, 0.35f, 0.5f, 0.2f, 0.035f, c.t * 4f, c.fs.aspect, argb(255, 8, 10, 16));
    }

    /** S16 11.50-11.75 bright cyan flash with tumbling limb blocks. */
    static void s16(Ctx c) {
        c.sky(argb(255, 40, 170, 255), argb(255, 20, 90, 230));
        c.cam(0f, 0f, 6f, 0f, 0f, 0f, 0, 60);
        for (int i = 0; i < 7; i++) {
            V3 pos = new V3(Rng.sgn(16, i) * 2.6f, Rng.sgn(17, i) * 1.5f, Rng.sgn(18, i) * 1.5f);
            M4 rot = new M4().rotX(c.t * 400 * Rng.sgn(19, i) + i * 40).rotY(c.t * 330 * Rng.sgn(20, i)).rotZ(i * 25);
            c.cube(pos, 0.9f + 0.6f * Rng.h(21, i), rot, argb(255, 40 + (int) (Rng.h(22, i) * 60), 110, 235));
        }
        c.glow(new V3(0, 0, 0), 5f, withAlpha(0xA0FFFF, 0.6f));
        c.over.flash(0x9CF6FF, 0.5f * (1 - c.p));
    }

    /** S17 11.75-12.50 wide, blue shatter/explosion with a target emblem on the ground. */
    static void s17(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(0.8f);
        c.camLerp(cam(-11f, 1.8f, 6.0f, -17f, 1.3f, 0f, 0, 62), cam(-8.5f, 2.6f, 8.5f, -17f, 1.4f, 0f, 0, 62), c.p);
        V3 o = new V3(-17f, 0.6f, 0f);
        float age = c.lt;
        c.glow(o.add(0, 0.6f, 0), 5.0f * (1 - 0.4f * c.p), withAlpha(0x4C9CFF, 0.8f * (1 - c.p * 0.6f)));
        c.ring(new V3(-17f, 0.04f, 0f), Y, 2.2f, 2.35f, withAlpha(0x70D0FF, 0.9f), Layer.ADD);
        c.ring(new V3(-17f, 0.04f, 0f), Y, 1.2f, 1.28f, withAlpha(0x70D0FF, 0.8f), Layer.ADD);
        for (int i = 0; i < 8; i++) {
            float a = i * 0.785f + c.t * 0.8f;
            V3 d = new V3((float) Math.cos(a), 0, (float) Math.sin(a));
            c.streak(new V3(-17f, 0.05f, 0).add(d.mul(0.4f)), new V3(-17f, 0.05f, 0).add(d.mul(2.6f)), 0.06f, withAlpha(0x70D0FF, 0.9f));
        }
        c.burst(171, 160, o, 8f, 6f, age, 0.9f, 0.34f, new int[] {argb(255, 90, 170, 255), argb(255, 200, 235, 255), argb(255, 40, 100, 240)}, Layer.ADD);
        c.over.flash(0xA0D8FF, 0.5f * (1 - Ease.step(c.lt, 0f, 0.25f)));
    }

    /** S18 12.50-14.00 giant ball in the left foreground, camera pans right. */
    static void s18(Ctx c) {
        c.sky(argb(255, 4, 10, 36), argb(255, 10, 28, 64));
        c.stage(0.95f);
        c.camLerp(cam(-8f, 1.2f, 6.5f, -13.5f, 1.8f, 1.8f, 0, 62), cam(-8f, 1.2f, 6.5f, -17f, 1.7f, 0.2f, 0, 62), Ease.smooth(c.p));
        c.shake(0.015f, 1f);
        V3 bp = c.eye.add(c.fwd.mul(2.5f)).add(c.right.mul(-1.45f - 0.5f * c.p)).add(c.up.mul(-0.35f));
        c.ball(bp, 1.05f, c.t * 25, new V3(0.2f, 1, 0.3f), 0.05f, 1f);
        c.burst(181, 70, bp, 1.2f, 0.4f, 0.4f + c.lt, 3f, 0.14f, new int[] {argb(255, 100, 180, 255), argb(255, 190, 225, 255)}, Layer.ADD);
        if (c.t > 13.4f) c.avatar(new V3(-19.5f, 0, -2.0f), 70, Pose.FOLLOW, 1f, argb(255, 170, 200, 255));
    }

    /** S19 14.00-14.75 dark room, a window-shaped patch of light slides across the floor. */
    static void s19(Ctx c) {
        c.sky(argb(255, 3, 6, 24), argb(255, 8, 12, 48));
        c.ground(argb(255, 8, 12, 40), 100, -0.02f);
        c.camLerp(cam(-3.2f, 1.1f, 4f, 0f, 0.1f, 0f, 0, 52), cam(-2.4f, 1.0f, 3.6f, 0.3f, 0.1f, 0f, 3, 52), c.p);
        float sx = Ease.lerp(-0.3f, 0.5f, c.p);
        V3 a = new V3(sx - 1.4f, 0.02f, -0.8f), b = new V3(sx + 1.0f, 0.02f, -1.2f), d = new V3(sx - 1.2f, 0.02f, 1.2f), e = new V3(sx + 1.3f, 0.02f, 0.9f);
        int lit = argb(150, 150, 190, 255);
        c.w.quad(Layer.ADD, a, b, e, d, lit);
        int bar = argb(190, 6, 10, 30);
        V3 mx0 = V3.lerp(a, b, 0.5f), mx1 = V3.lerp(d, e, 0.5f), my0 = V3.lerp(a, d, 0.5f), my1 = V3.lerp(b, e, 0.5f);
        c.streak(mx0, mx1, 0.06f, bar, bar, Layer.ALPHA);
        c.streak(my0, my1, 0.06f, bar, bar, Layer.ALPHA);
        c.over.vignette(0.6f, 0x000208);
    }

    /** S20 14.75-15.50 curtain room, avatar lies with the ball, blue flame. */
    static void s20(Ctx c) {
        room(c);
        c.camLerp(cam(1.5f, 0.95f, 3.1f, 0f, 0.35f, 0f, 0, 54), cam(0.9f, 1.05f, 2.2f, 0f, 0.35f, 0f, -12, 54), Ease.smooth(c.p));
        M4 root = new M4().translate(0, 0.24f, 0.4f).rotY(155).rotX(-88);
        Avatar.Rig rig = c.avatar(root, Pose.lerp(Pose.SPRAWL, Pose.CROUCH, 0.3f), argb(255, 175, 185, 225));
        V3 bp = rig.torso(0, 11, 5.5f);
        c.ball(bp, 0.3f, c.t * 20, new V3(0.2f, 1, 0.3f), 0.15f, 0.65f);
        c.flames(bp, 0.9f, 0.3f, 22, 0x2C70FF, 0.8f);
        c.over.vignette(0.55f, 0x050010);
    }

    /** S21 15.50-16.75 super-close top of a limb block against the curtain. */
    static void s21(Ctx c) {
        room(c);
        c.camLerp(cam(0f, 1.15f, 1.7f, 0f, 0.45f, 0f, 0, 46), cam(0f, 1.05f, 1.45f, 0f, 0.45f, 0f, 0, 46), c.p);
        M4 m = new M4().translate(0f, 0.62f, 0f).rotX(-62).rotY(18).scale(0.095f, 0.095f, 0.095f);
        Avatar.limb(c.w, m, c.fs.slimSkin, argb(255, 175, 160, 190));
        c.over.vignette(0.6f, 0x050010);
    }

    /** S22 16.75-18.75 close-up face, glowing blue eyes, arm block sways on the left. */
    static void s22(Ctx c) {
        room(c);
        c.camLerp(cam(0.05f, 1.56f, 1.55f, 0f, 1.52f, 0f, -4, 40), cam(0.22f, 1.5f, 1.38f, 0f, 1.5f, 0f, -9, 40), c.p);
        Pose pose = Pose.make(p -> { p.headPitch = 9; p.headRoll = 6; p.rArmFwd = -85 + 10 * (float) Math.sin(c.t * 1.5f); p.rArmOut = -20; p.lArmFwd = -20; p.bodyLean = 6; });
        M4 root = new M4().translate(0, 0.1f, 0f).rotY(c.p * -8);
        Avatar.Rig rig = c.avatar(root, pose, argb(255, 205, 215, 245));
        c.ball(rig.torso(0, 5, 6f), 0.32f, 10, new V3(0, 1, 0), 0.1f, 0.6f);
        for (int s = -1; s <= 1; s += 2) {
            V3 e = rig.head(s * 2f, 3.2f, 4.2f);
            c.glow(e, 0.16f, argb(255, 60, 140, 255));
            c.glow(e, 0.06f, argb(255, 190, 230, 255));
        }
        c.over.vignette(0.6f, 0x050010);
    }

    /** S23 18.75-20.00 low angle by the goalpost looking up at the stands, then a blurry refocus. */
    static void s23(Ctx c) {
        c.sky(argb(255, 4, 10, 40), argb(255, 14, 40, 90));
        c.stage(1.15f);
        c.cam(-26.3f, 0.35f, 4.2f, -22f, 4.2f, -7f, 4, 76);
        c.glow(new V3(-42f, 24f, -33f), 6f, withAlpha(0xBFD8FF, 0.6f));
        float blur = c.t < 19.25f ? 0.0f : (c.t < 19.5f ? 0.9f : 0.55f * (1 - Ease.step(c.t, 19.5f, 19.95f)));
        if (c.t >= 19.15f && c.t < 19.5f) c.over.flash(0x050C30, 0.88f);
        else if (blur > 0) c.over.flash(0x2040A0, blur * 0.55f);
        c.over.vignette(0.3f, 0x000814);
    }

    /** S24 20.00-20.75 ground-level skim toward the LED boards. */
    static void s24(Ctx c) {
        c.sky(argb(255, 4, 10, 40), argb(255, 14, 40, 90));
        c.stage(1.05f);
        c.camLerp(cam(-6f, 0.25f, 4f, -24f, 1.2f, -3f, 6, 70), cam(-17f, 0.3f, 2.4f, -30f, 1.3f, -3f, -6, 70), Ease.inCubic(c.p) * 0.6f + c.p * 0.4f);
        c.radialLines(24, 24, 0.35f, 1.2f, argb(70, 220, 235, 255), 0f);
    }

    /** S25 20.75-21.50 a giant skin-coloured block fills the frame, tan debris. */
    static void s25(Ctx c) {
        c.sky(argb(255, 4, 10, 40), argb(255, 14, 40, 90));
        c.stage(0.9f);
        c.cam(-17f, 0.9f, 3.5f, -20.5f, 0.9f, 0f, 0, 62);
        float k = c.p;
        M4 root = new M4().translate(Ease.lerp(-22.5f, -19.5f, k), Ease.lerp(0.2f, 0.0f, k), Ease.lerp(-1.5f, 0.8f, k)).rotY(Ease.lerp(70, 30, k)).scale(5f, 5f, 5f);
        c.avatar(root, Pose.make(p -> { p.lLegFwd = 80; p.rLegFwd = -10; p.bodyLean = 5; }), FULL);
        if (c.t >= 21.0f) {
            int[] pal = {argb(255, 215, 165, 120), argb(255, 235, 185, 135), argb(255, 190, 140, 95)};
            c.burst(251, 100, new V3(-19.6f, 1.2f, 1.4f), 5f, 3f, c.t - 21.0f, 0.9f, 0.18f, pal, Layer.ALPHA);
        }
        c.over.vignette(0.4f, 0x000814);
    }

    /** S26 21.50-21.75 dark, the avatar leaps. */
    static void s26(Ctx c) {
        c.sky(argb(255, 1, 2, 10), argb(255, 4, 10, 30));
        c.ground(argb(255, 5, 12, 24), 200, -0.02f);
        c.cam(0f, 1.4f, 5.4f, 0f, 1.6f, 0f, 0, 52);
        c.avatar(new V3(0, 0.6f + 0.6f * c.p, 0), 25, Pose.lerp(Pose.CROUCH, Pose.LEAP, Ease.smooth(c.p * 1.5f)), 1f, argb(255, 190, 200, 235));
        c.over.vignette(0.7f, 0x000208);
    }

    /** S27 21.75-23.00 blue-purple energy sphere, bolts, prismatic rings, sparkles. */
    static void s27(Ctx c) {
        c.sky(argb(255, 4, 8, 40), argb(255, 14, 10, 70));
        c.camLerp(cam(0f, 1.45f, 5.6f, 0f, 1.55f, 0f, 0, 54), cam(0f, 1.5f, 4.5f, 0f, 1.55f, 0f, 0, 54), c.p);
        c.stars(27, 80, 0.4f);
        V3 mid = new V3(0, 1.5f, 0);
        float grow = Ease.outCubic(Ease.step(c.lt, 0f, 1.0f));
        c.glow(mid, 2.2f + 2.6f * grow, withAlpha(0x3C64FF, 0.7f));
        c.glow(mid, 1.2f + 1.4f * grow, withAlpha(0xA0C8FF, 0.6f));
        c.avatar(new V3(0, 0.75f, 0), 25 + c.lt * 40, Pose.LEAP, 1f, argb(255, 205, 215, 245));
        int[] prism = {0xFF6EC8, 0x6EF0FF, 0x7C78FF, 0xFFE070};
        for (int i = 0; i < 4; i++) {
            float rr = 1.0f + 2.8f * grow + i * 0.07f;
            c.ring(mid, c.fwd.mul(-1), rr, rr + 0.07f, withAlpha(prism[i], 0.8f * (1 - 0.3f * grow)), Layer.ADD);
        }
        int fr = (int) (c.t * 16);
        for (int i = 0; i < 8; i++) {
            float side = (i % 2 == 0) ? -1 : 1;
            float y0 = -1.5f + 3.8f * Rng.h(fr, i);
            int col = i < 5 ? argb(255, 90, 160, 255) : argb(255, 255, 110, 220);
            c.bolt(new V3(side * (3.9f + Rng.h(fr, i + 20) * 0.6f), y0, -0.8f), new V3(side * (1.8f + 1.1f * Rng.h(fr, i + 9)), y0 + 1.1f + Rng.sgn(fr, i + 40), -0.5f), fr * 5 + i, 0.3f, 0.05f, col);
        }
        for (int i = 0; i < 4; i++) {
            float a = c.t * (1f + i * 0.3f) + i * 1.7f;
            c.star(mid.add((float) Math.cos(a) * 1.9f, (float) Math.sin(a * 1.3f) * 1.4f, 0.4f), 0.22f + 0.1f * Rng.h(27, i), 0, argb(255, 255, 255, 255));
        }
        c.burst(272, 120, mid, 3.2f, -0.4f, c.lt, 1.6f, 0.07f, new int[] {argb(255, 200, 190, 255), argb(255, 255, 160, 235), argb(255, 160, 220, 255)}, Layer.ADD);
        c.over.vignette(0.35f, 0x000208);
    }

    /** S28 23.00-23.25 white flash. */
    static void s28(Ctx c) { c.over.flash(0xFFFFFF, 1f); }

    /** S29 23.25-24.19 wide stadium with a fading white haze; ends with a white veil into gameplay. */
    static void s29(Ctx c) {
        c.sky(argb(255, 10, 28, 70), argb(255, 40, 90, 160));
        c.stage(1.25f);
        c.cam(0f, 5.8f, 22f, 0f, 0.8f, 0f, 0, 58);
        c.avatar(new V3(-3f, 0, 3f), 150, Pose.STAND, 1f, FULL);
        float haze = 0.62f * (1 - Ease.step(c.t, 23.25f, 23.9f));
        c.over.flash(0xE8FFF0, haze);
        c.over.flash(0xFFFFFF, Ease.step(c.t, 23.95f, 24.19f));
    }

    // ---------------------------------------------------------------------------------------------
    private static void room(Ctx c) {
        c.sky(argb(255, 28, 16, 50), argb(255, 14, 14, 44));
        c.ground(argb(255, 14, 16, 40), 60, -0.02f);
        // purple/red curtain wall with folds
        int n = 28;
        float x0 = -9f, step = 18f / n;
        for (int i = 0; i < n; i++) {
            float fold = (i % 2 == 0) ? 1f : 0.62f;
            int top = argb(255, (int) (120 * fold), (int) (40 * fold), (int) (84 * fold));
            int bot = argb(255, (int) (70 * fold), (int) (26 * fold), (int) (74 * fold));
            c.w.quad(Layer.OPAQUE, new V3(x0 + i * step, 8f, -3.5f), new V3(x0 + (i + 1) * step, 8f, -3.5f),
                new V3(x0 + (i + 1) * step, -0.02f, -3.5f), new V3(x0 + i * step, -0.02f, -3.5f), top, top, bot, bot);
        }
    }

    private static void drawStar2D(Overlay o, float cx, float cy, float r, float aspect) {
        int c = argb(255, 255, 255, 255);
        float rx = r / aspect;
        o.quad(Blend.NORMAL, cx - rx, cy, cx, cy - r * 0.14f, cx + rx, cy, cx, cy + r * 0.14f, c, c, c, c);
        o.quad(Blend.NORMAL, cx, cy - r, cx + rx * 0.14f, cy, cx, cy + r, cx - rx * 0.14f, cy, c, c, c, c);
    }

    private static void ring2D(Overlay o, float cx, float cy, float r, float thick, float rot, float aspect, int col) {
        int n = 36;
        for (int i = 0; i < n; i++) {
            if ((i % 9) == 8) continue; // gap so the spin reads
            double a0 = rot + 2 * Math.PI * i / n, a1 = rot + 2 * Math.PI * (i + 1) / n;
            float r0 = r - thick / 2, r1 = r + thick / 2;
            o.quad(Blend.NORMAL,
                cx + (float) Math.cos(a0) * r0 / aspect, cy + (float) Math.sin(a0) * r0,
                cx + (float) Math.cos(a0) * r1 / aspect, cy + (float) Math.sin(a0) * r1,
                cx + (float) Math.cos(a1) * r1 / aspect, cy + (float) Math.sin(a1) * r1,
                cx + (float) Math.cos(a1) * r0 / aspect, cy + (float) Math.sin(a1) * r0, col, col, col, col);
        }
    }
}
