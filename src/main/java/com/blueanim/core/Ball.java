package com.blueanim.core;

import java.util.ArrayList;
import java.util.List;

/** Football built from a subdivided icosahedron; blue pentagon patches on white, vertex-coloured (no texture file). */
public final class Ball {
    private Ball() {}

    private static final List<float[]> TRIS = new ArrayList<>();   // 9 floats: three unit vectors
    private static final List<Boolean> BLUE = new ArrayList<>();

    static {
        float t = (1f + (float) Math.sqrt(5)) / 2f;
        float[][] v = {
            {-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0},
            {0, -1, t}, {0, 1, t}, {0, -1, -t}, {0, 1, -t},
            {t, 0, -1}, {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        for (float[] a : v) norm(a);
        int[][] f = {
            {0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11},
            {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6}, {7, 1, 8},
            {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9},
            {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
        for (int[] tri : f) subdivide(v[tri[0]], v[tri[1]], v[tri[2]], 3, v);
    }

    private static void subdivide(float[] a, float[] b, float[] c, int depth, float[][] ico) {
        if (depth == 0) {
            float[] cen = {a[0] + b[0] + c[0], a[1] + b[1] + c[1], a[2] + b[2] + c[2]};
            norm(cen);
            boolean blue = false;
            for (float[] p : ico) if (cen[0] * p[0] + cen[1] * p[1] + cen[2] * p[2] > 0.925f) { blue = true; break; }
            TRIS.add(new float[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2]});
            BLUE.add(blue);
            return;
        }
        float[] ab = mid(a, b), bc = mid(b, c), ca = mid(c, a);
        subdivide(a, ab, ca, depth - 1, ico);
        subdivide(b, bc, ab, depth - 1, ico);
        subdivide(c, ca, bc, depth - 1, ico);
        subdivide(ab, bc, ca, depth - 1, ico);
    }

    private static float[] mid(float[] a, float[] b) {
        float[] r = {(a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2};
        return norm(r);
    }

    private static float[] norm(float[] a) {
        float l = (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        a[0] /= l; a[1] /= l; a[2] /= l;
        return a;
    }

    /**
     * @param rot rotation applied to the sphere (spin), no translation
     * @param glow 0..1 extra brightness (lightning charge makes the ball glow white-blue)
     */
    public static void emit(Mesh m, V3 center, float r, M4 rot, float glow, float dim) {
        V3 light = new V3(0.35f, 0.85f, 0.45f).norm();
        for (int i = 0; i < TRIS.size(); i++) {
            float[] t = TRIS.get(i);
            V3 a = rot.transform(t[0], t[1], t[2]), b = rot.transform(t[3], t[4], t[5]), c = rot.transform(t[6], t[7], t[8]);
            V3 n = a.add(b).add(c).norm();
            float shade = (0.60f + 0.40f * Math.max(0f, n.dot(light))) * dim;
            int cr, cg, cb;
            if (BLUE.get(i)) { cr = 28; cg = 84; cb = 210; } else { cr = 236; cg = 240; cb = 250; }
            cr = Math.min(255, (int) (cr * shade + 255 * glow * 0.45f));
            cg = Math.min(255, (int) (cg * shade + 255 * glow * 0.60f));
            cb = Math.min(255, (int) (cb * shade + 255 * glow * 0.90f));
            int col = 0xFF000000 | (cr << 16) | (cg << 8) | cb;
            m.tri(Layer.OPAQUE, center.add(a.mul(r)), center.add(b.mul(r)), center.add(c.mul(r)), col, col, col);
        }
    }
}
