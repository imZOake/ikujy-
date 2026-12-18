package com.blueanim.core;

/**
 * The football stadium used by most shots. Built once as world-space quads and re-used.
 * Pitch spans x in [-HL,HL], z in [-HW,HW]. Goals at x = -HL and x = +HL.
 */
public final class Stage {
    private Stage() {}

    public static final float HL = 28f, HW = 18f;
    private static Mesh cache;

    public static synchronized Mesh get() {
        if (cache == null) cache = build();
        return cache;
    }

    static int rgb(int r, int g, int b) { return 0xFF000000 | (r << 16) | (g << 8) | b; }

    private static void flat(Mesh m, Layer l, float x0, float y, float z0, float x1, float z1, int c) {
        m.quad(l, new V3(x0, y, z0), new V3(x1, y, z0), new V3(x1, y, z1), new V3(x0, y, z1), c);
    }

    /** Axis-aligned box; draws the five faces that can be seen from above/outside. */
    static void box(Mesh m, Layer l, float x0, float y0, float z0, float x1, float y1, float z1, int top, int side) {
        int s2 = Avatar.shadeColor(side, 0.8f);
        m.quad(l, new V3(x0, y1, z0), new V3(x1, y1, z0), new V3(x1, y1, z1), new V3(x0, y1, z1), top);
        m.quad(l, new V3(x0, y1, z1), new V3(x1, y1, z1), new V3(x1, y0, z1), new V3(x0, y0, z1), side);
        m.quad(l, new V3(x1, y1, z0), new V3(x0, y1, z0), new V3(x0, y0, z0), new V3(x1, y0, z0), side);
        m.quad(l, new V3(x0, y1, z0), new V3(x0, y1, z1), new V3(x0, y0, z1), new V3(x0, y0, z0), s2);
        m.quad(l, new V3(x1, y1, z1), new V3(x1, y1, z0), new V3(x1, y0, z0), new V3(x1, y0, z1), s2);
    }

    private static Mesh build() {
        Mesh m = new Mesh();
        // outer ground
        flat(m, Layer.OPAQUE, -140, -0.05f, -140, 140, 140, rgb(8, 14, 22));
        // pitch stripes
        int stripes = 14;
        float sw = (2 * HL) / stripes;
        for (int i = 0; i < stripes; i++) {
            int c = (i % 2 == 0) ? rgb(24, 72, 50) : rgb(30, 86, 58);
            flat(m, Layer.OPAQUE, -HL + i * sw, 0f, -HW, -HL + (i + 1) * sw, HW, c);
        }
        // run-off area around the pitch
        int run = rgb(18, 56, 42);
        flat(m, Layer.OPAQUE, -HL - 6, -0.01f, -HW - 4, HL + 6, HW + 4, run);
        // lines
        int white = rgb(225, 235, 240);
        float lw = 0.14f;
        flat(m, Layer.OPAQUE, -HL, 0.02f, -HW, HL, -HW + lw, white);
        flat(m, Layer.OPAQUE, -HL, 0.02f, HW - lw, HL, HW, white);
        flat(m, Layer.OPAQUE, -HL, 0.02f, -HW, -HL + lw, HW, white);
        flat(m, Layer.OPAQUE, HL - lw, 0.02f, -HW, HL, HW, white);
        flat(m, Layer.OPAQUE, -lw / 2, 0.02f, -HW, lw / 2, HW, white);
        for (int s = -1; s <= 1; s += 2) { // penalty boxes
            float bx = s * HL, d = 10f, zw = 8.5f;
            flat(m, Layer.OPAQUE, Math.min(bx, bx - s * d), 0.02f, -zw, Math.max(bx, bx - s * d), -zw + lw, white);
            flat(m, Layer.OPAQUE, Math.min(bx, bx - s * d), 0.02f, zw - lw, Math.max(bx, bx - s * d), zw, white);
            float ex = bx - s * d;
            flat(m, Layer.OPAQUE, ex - lw / 2, 0.02f, -zw, ex + lw / 2, zw, white);
        }
        ring(m, 0, 0, 5.2f, 5.34f, white);

        // goals
        for (int s = -1; s <= 1; s += 2) {
            float gx = s * HL, back = s * 2.2f, zh = 3.66f, gh = 2.44f, t = 0.12f;
            int post = rgb(235, 240, 245);
            box(m, Layer.OPAQUE, gx - t / 2, 0, -zh - t, gx + t / 2, gh + t, -zh, post, post);
            box(m, Layer.OPAQUE, gx - t / 2, 0, zh, gx + t / 2, gh + t, zh + t, post, post);
            box(m, Layer.OPAQUE, gx - t / 2, gh, -zh, gx + t / 2, gh + t, zh, post, post);
            int net = 0x22FFFFFF;
            float bx = gx + back;
            m.quad(Layer.ALPHA, new V3(bx, 0, -zh), new V3(bx, gh, -zh), new V3(bx, gh, zh), new V3(bx, 0, zh), net);
            m.quad(Layer.ALPHA, new V3(gx, gh, -zh), new V3(bx, gh, -zh), new V3(bx, gh, zh), new V3(gx, gh, zh), net);
            m.quad(Layer.ALPHA, new V3(gx, 0, -zh), new V3(bx, 0, -zh), new V3(bx, gh, -zh), new V3(gx, gh, -zh), net);
            m.quad(Layer.ALPHA, new V3(gx, 0, zh), new V3(bx, 0, zh), new V3(bx, gh, zh), new V3(gx, gh, zh), net);
        }

        // LED advertising boards around the pitch
        int ledA = rgb(64, 120, 255), ledB = rgb(30, 70, 205), strip = rgb(215, 232, 255);
        float bz = HW + 2.2f, bxx = HL + 3.5f;
        for (int side = -1; side <= 1; side += 2) {
            int n = 20;
            for (int i = 0; i < n; i++) {
                float x0 = -bxx + i * (2 * bxx / n), x1 = x0 + (2 * bxx / n) - 0.25f;
                int c = (i % 2 == 0) ? ledA : ledB;
                box(m, Layer.OPAQUE, x0, 0, side * bz, x1, 0.95f, side * bz + side * 0.2f, c, c);
                box(m, Layer.OPAQUE, x0, 0.95f, side * bz, x1, 1.08f, side * bz + side * 0.2f, strip, strip);
            }
        }
        for (int side = -1; side <= 1; side += 2) {
            int n = 12;
            for (int i = 0; i < n; i++) {
                float z0 = -bz + i * (2 * bz / n), z1 = z0 + (2 * bz / n) - 0.25f;
                int c = (i % 2 == 0) ? ledB : ledA;
                box(m, Layer.OPAQUE, side * bxx, 0, z0, side * bxx + side * 0.2f, 0.95f, z1, c, c);
                box(m, Layer.OPAQUE, side * bxx, 0.95f, z0, side * bxx + side * 0.2f, 1.08f, z1, strip, strip);
            }
        }

        // stands: 6 tiers on every side, with orange emblem signs and crowd lights
        int navy = rgb(14, 20, 52), navyTop = rgb(22, 32, 78);
        for (int side = 0; side < 4; side++) {
            boolean longSide = side < 2;
            float dir = (side % 2 == 0) ? -1 : 1;
            float base = longSide ? bz + 1.5f : bxx + 1.5f;
            float len = longSide ? bxx + 14 : bz + 14;
            for (int k = 0; k < 6; k++) {
                float d0 = base + k * 3.1f, d1 = d0 + 3.1f, h = 2.0f + k * 2.1f;
                if (longSide) {
                    box(m, Layer.OPAQUE, -len, 0, dir > 0 ? d0 : -d1, len, h, dir > 0 ? d1 : -d0, navyTop, navy);
                } else {
                    box(m, Layer.OPAQUE, dir > 0 ? d0 : -d1, 0, -len, dir > 0 ? d1 : -d0, h, len, navyTop, navy);
                }
                // signs + crowd lights on the front face of the tier
                int seed = side * 31 + k;
                float faceH = 2.1f;
                int count = 14;
                for (int i = 0; i < count; i++) {
                    float pos = -len + (i + 0.5f) * (2 * len / count);
                    float y0 = h - faceH + 0.35f;
                    float fd = dir * d0 + dir * 0.03f;
                    hex(m, longSide, pos, y0 + 0.7f, fd, 0.85f, rgb(255, 118 + (int) (Rng.h(seed, i) * 30), 40), dir);
                }
                for (int i = 0; i < 70; i++) {
                    float pos = Rng.range(seed, 100 + i, -len, len);
                    float y = Rng.range(seed, 200 + i, 0.2f, h - 0.1f);
                    float fd = dir * d0 + dir * 0.04f;
                    int pick = (int) (Rng.h(seed, 300 + i) * 4);
                    int c = pick == 0 ? rgb(255, 255, 255) : pick == 1 ? rgb(130, 190, 255) : pick == 2 ? rgb(255, 170, 90) : rgb(90, 130, 255);
                    float s = 0.14f;
                    if (longSide) m.quad(Layer.OPAQUE, new V3(pos, y + s, fd), new V3(pos + s, y + s, fd), new V3(pos + s, y, fd), new V3(pos, y, fd), c);
                    else m.quad(Layer.OPAQUE, new V3(fd, y + s, pos), new V3(fd, y + s, pos + s), new V3(fd, y, pos + s), new V3(fd, y, pos), c);
                }
            }
        }
        // floodlight towers
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            float tx = sx * (HL + 14), tz = sz * (HW + 14);
            box(m, Layer.OPAQUE, tx - 0.4f, 0, tz - 0.4f, tx + 0.4f, 24, tz + 0.4f, rgb(40, 50, 70), rgb(30, 38, 56));
            box(m, Layer.OPAQUE, tx - 2.2f, 24, tz - 0.6f, tx + 2.2f, 26.4f, tz + 0.6f, rgb(255, 255, 255), rgb(240, 245, 255));
        }
        return m;
    }

    /** Hexagon sign facing the pitch, drawn as three quads. */
    private static void hex(Mesh m, boolean longSide, float pos, float y, float fd, float r, int c, float dir) {
        for (int i = 0; i < 3; i++) {
            double a0 = Math.toRadians(60 * i), a1 = Math.toRadians(60 * (i + 1)), a2 = Math.toRadians(60 * (i + 2));
            float[] p0 = {(float) Math.cos(a0) * r, (float) Math.sin(a0) * r};
            float[] p1 = {(float) Math.cos(a1) * r, (float) Math.sin(a1) * r};
            float[] p2 = {(float) Math.cos(a2) * r, (float) Math.sin(a2) * r};
            V3 o = longSide ? new V3(pos, y, fd) : new V3(fd, y, pos);
            V3 q0 = longSide ? o.add(p0[0], p0[1], 0) : o.add(0, p0[1], p0[0]);
            V3 q1 = longSide ? o.add(p1[0], p1[1], 0) : o.add(0, p1[1], p1[0]);
            V3 q2 = longSide ? o.add(p2[0], p2[1], 0) : o.add(0, p2[1], p2[0]);
            m.quad(Layer.OPAQUE, o, q0, q1, q2, c);
        }
    }

    private static void ring(Mesh m, float cx, float cz, float r0, float r1, int c) {
        int n = 48;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            V3 p0 = new V3(cx + (float) Math.cos(a0) * r0, 0.02f, cz + (float) Math.sin(a0) * r0);
            V3 p1 = new V3(cx + (float) Math.cos(a0) * r1, 0.02f, cz + (float) Math.sin(a0) * r1);
            V3 p2 = new V3(cx + (float) Math.cos(a1) * r1, 0.02f, cz + (float) Math.sin(a1) * r1);
            V3 p3 = new V3(cx + (float) Math.cos(a1) * r0, 0.02f, cz + (float) Math.sin(a1) * r0);
            m.quad(Layer.OPAQUE, p0, p1, p2, p3, c);
        }
    }
}
