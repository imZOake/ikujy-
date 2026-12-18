package com.blueanim.core;

/**
 * Builds the player's skin model out of cuboids using the standard 64x64 skin layout, so the
 * actual skin (clothes, colours, details) is shown. Faces the +Z axis, +Y up, character's right is -X.
 */
public final class Avatar {
    private Avatar() {}

    /** Blocks per model pixel (vanilla uses 1/16 and a 0.9375 player scale). */
    public static final float PX = 0.9375f / 16f;

    /** Transforms captured while building, so effects can attach to body parts. */
    public static final class Rig {
        public M4 root, torso, head, rArm, lArm, rLeg, lLeg;
        /** Point given in head-local model pixels (origin at neck, +Y up) to world. */
        public V3 head(float x, float y, float z) { return head.transform(x, y, z); }
        public V3 torso(float x, float y, float z) { return torso.transform(x, y, z); }
        public V3 rHand() { return rArm.transform(0, -12, 0); }
        public V3 lHand() { return lArm.transform(0, -12, 0); }
        public V3 rFoot() { return rLeg.transform(0, -12, 0); }
        public V3 lFoot() { return lLeg.transform(0, -12, 0); }
    }

    private static final float[] SHADE = {1.00f, 0.55f, 0.80f, 0.80f, 0.68f, 0.68f}; // top,bottom,front,back,right,left

    public static Rig emit(Mesh m, M4 root, Pose p, boolean slim, int tint) {
        Rig rig = new Rig();
        M4 R = root.copy().translate(0, -p.drop, 0).scale(PX, PX, PX);
        rig.root = R;
        float aw = slim ? 3f : 4f;

        // legs
        M4 rl = R.copy().translate(-2, 12, 0).rotZ(-p.rLegOut).rotX(-p.rLegFwd);
        M4 ll = R.copy().translate(2, 12, 0).rotZ(p.lLegOut).rotX(-p.lLegFwd);
        rig.rLeg = rl; rig.lLeg = ll;
        // torso & children
        M4 T = R.copy().translate(0, 12, 0).rotX(p.bodyLean).rotY(p.bodyTwist).rotZ(p.bodyRoll);
        rig.torso = T;
        M4 H = T.copy().translate(0, 12, 0).rotY(p.headYaw).rotX(p.headPitch).rotZ(p.headRoll);
        rig.head = H;
        M4 ra = T.copy().translate(-(4 + aw / 2), 10, 0).rotZ(-p.rArmOut).rotX(-p.rArmFwd);
        M4 la = T.copy().translate(4 + aw / 2, 10, 0).rotZ(p.lArmOut).rotX(-p.lArmFwd);
        rig.rArm = ra; rig.lArm = la;

        // base layer
        box(m, rl, 0, -6, 0, 4, 12, 4, 0, 16, 4, 12, 4, tint);
        box(m, ll, 0, -6, 0, 4, 12, 4, 16, 48, 4, 12, 4, tint);
        box(m, T, 0, 6, 0, 8, 12, 4, 16, 16, 8, 12, 4, tint);
        box(m, ra, 0, -4, 0, aw, 12, 4, 40, 16, (int) aw, 12, 4, tint);
        box(m, la, 0, -4, 0, aw, 12, 4, 32, 48, (int) aw, 12, 4, tint);
        box(m, H, 0, 4, 0, 8, 8, 8, 0, 0, 8, 8, 8, tint);
        // outer layer (slightly inflated)
        float e = 0.5f;
        box(m, rl, 0, -6, 0, 4 + e, 12 + e, 4 + e, 0, 32, 4, 12, 4, tint);
        box(m, ll, 0, -6, 0, 4 + e, 12 + e, 4 + e, 0, 48, 4, 12, 4, tint);
        box(m, T, 0, 6, 0, 8 + e, 12 + e, 4 + e, 16, 32, 8, 12, 4, tint);
        box(m, ra, 0, -4, 0, aw + e, 12 + e, 4 + e, 40, 32, (int) aw, 12, 4, tint);
        box(m, la, 0, -4, 0, aw + e, 12 + e, 4 + e, 48, 48, (int) aw, 12, 4, tint);
        box(m, H, 0, 4, 0, 9, 9, 9, 32, 0, 8, 8, 8, tint);
        return rig;
    }

    /** A single right-arm block (skin + sleeve) at matrix M, in model pixels. Used for macro close-ups. */
    public static void limb(Mesh m, M4 M, boolean slim, int tint) {
        float aw = slim ? 3f : 4f;
        box(m, M, 0, -6, 0, aw, 12, 4, 40, 16, (int) aw, 12, 4, tint);
        box(m, M, 0, -6, 0, aw + 0.5f, 12.5f, 4.5f, 40, 32, (int) aw, 12, 4, tint);
    }

    /** One textured cuboid. (cx,cy,cz)/(sx,sy,sz) in model pixels; u,v and w,h,d from the skin layout. */
    private static void box(Mesh m, M4 M, float cx, float cy, float cz, float sx, float sy, float sz,
                            int u, int v, int w, int h, int d, int tint) {
        float x0 = cx - sx / 2, x1 = cx + sx / 2, y0 = cy - sy / 2, y1 = cy + sy / 2, z0 = cz - sz / 2, z1 = cz + sz / 2;
        // front (+Z)
        face(m, M, new V3(x0, y1, z1), new V3(x1, y1, z1), new V3(x1, y0, z1), new V3(x0, y0, z1), u + d, v + d, w, h, SHADE[2], tint);
        // back (-Z)
        face(m, M, new V3(x1, y1, z0), new V3(x0, y1, z0), new V3(x0, y0, z0), new V3(x1, y0, z0), u + 2 * d + w, v + d, w, h, SHADE[3], tint);
        // character's right side (-X)
        face(m, M, new V3(x0, y1, z0), new V3(x0, y1, z1), new V3(x0, y0, z1), new V3(x0, y0, z0), u, v + d, d, h, SHADE[4], tint);
        // character's left side (+X)
        face(m, M, new V3(x1, y1, z1), new V3(x1, y1, z0), new V3(x1, y0, z0), new V3(x1, y0, z1), u + d + w, v + d, d, h, SHADE[5], tint);
        // top
        face(m, M, new V3(x0, y1, z0), new V3(x1, y1, z0), new V3(x1, y1, z1), new V3(x0, y1, z1), u + d, v, w, d, SHADE[0], tint);
        // bottom
        face(m, M, new V3(x0, y0, z1), new V3(x1, y0, z1), new V3(x1, y0, z0), new V3(x0, y0, z0), u + d + w, v, w, d, SHADE[1], tint);
    }

    private static void face(Mesh m, M4 M, V3 a, V3 b, V3 c, V3 d, int tu, int tv, int tw, int th, float shade, int tint) {
        int col = shadeColor(tint, shade);
        float u0 = tu / 64f, v0 = tv / 64f, u1 = (tu + tw) / 64f, v1 = (tv + th) / 64f;
        m.texQuad(Layer.SKIN, M.transform(a), M.transform(b), M.transform(c), M.transform(d), u0, v0, u1, v1, col);
    }

    public static int shadeColor(int argb, float s) {
        int a = (argb >>> 24) & 255, r = (int) (((argb >> 16) & 255) * s), g = (int) (((argb >> 8) & 255) * s), b = (int) ((argb & 255) * s);
        return (a << 24) | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }
}
