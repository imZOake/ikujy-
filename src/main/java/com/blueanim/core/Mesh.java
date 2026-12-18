package com.blueanim.core;

/** Collects world-space quads, bucketed by {@link Layer}. Vertices are x,y,z,u,v,argb. */
public final class Mesh {
    public static final class Buf {
        public float[] xyz = new float[3 * 4096];
        public float[] uv = new float[2 * 4096];
        public int[] col = new int[4096];
        public int n; // vertex count, always a multiple of 4

        void vtx(float x, float y, float z, float u, float v, int c) {
            if (n == col.length) {
                xyz = java.util.Arrays.copyOf(xyz, xyz.length * 2);
                uv = java.util.Arrays.copyOf(uv, uv.length * 2);
                col = java.util.Arrays.copyOf(col, col.length * 2);
            }
            xyz[n * 3] = x; xyz[n * 3 + 1] = y; xyz[n * 3 + 2] = z;
            uv[n * 2] = u; uv[n * 2 + 1] = v;
            col[n] = c;
            n++;
        }
    }

    public final Buf[] bufs = new Buf[Layer.values().length];

    public Mesh() { for (int i = 0; i < bufs.length; i++) bufs[i] = new Buf(); }

    public Buf buf(Layer l) { return bufs[l.ordinal()]; }

    public int quadCount() { int s = 0; for (Buf b : bufs) s += b.n / 4; return s; }

    /** Untextured quad with one colour. */
    public void quad(Layer l, V3 a, V3 b, V3 c, V3 d, int argb) { quad(l, a, b, c, d, argb, argb, argb, argb); }

    /** Untextured quad, per-vertex colours. */
    public void quad(Layer l, V3 a, V3 b, V3 c, V3 d, int ca, int cb, int cc, int cd) {
        Buf f = buf(l);
        f.vtx(a.x, a.y, a.z, 0, 0, ca);
        f.vtx(b.x, b.y, b.z, 0, 0, cb);
        f.vtx(c.x, c.y, c.z, 0, 0, cc);
        f.vtx(d.x, d.y, d.z, 0, 0, cd);
    }

    /** Triangle as a degenerate quad. */
    public void tri(Layer l, V3 a, V3 b, V3 c, int ca, int cb, int cc) { quad(l, a, b, c, c, ca, cb, cc, cc); }

    /** Textured quad (skin). a=top-left b=top-right c=bottom-right d=bottom-left, uv in 0..1. */
    public void texQuad(Layer l, V3 a, V3 b, V3 c, V3 d, float u0, float v0, float u1, float v1, int argb) {
        Buf f = buf(l);
        f.vtx(a.x, a.y, a.z, u0, v0, argb);
        f.vtx(b.x, b.y, b.z, u1, v0, argb);
        f.vtx(c.x, c.y, c.z, u1, v1, argb);
        f.vtx(d.x, d.y, d.z, u0, v1, argb);
    }

    /** Appends another mesh with RGB multiplied (0..1+) and alpha multiplied. */
    public void append(Mesh o, float rm, float gm, float bm, float am) {
        for (int li = 0; li < bufs.length; li++) {
            Buf s = o.bufs[li], d = bufs[li];
            for (int i = 0; i < s.n; i++) {
                int c = s.col[i];
                int a = clamp8(((c >>> 24) & 255) * am), r = clamp8(((c >> 16) & 255) * rm),
                    g = clamp8(((c >> 8) & 255) * gm), b = clamp8((c & 255) * bm);
                d.vtx(s.xyz[i * 3], s.xyz[i * 3 + 1], s.xyz[i * 3 + 2], s.uv[i * 2], s.uv[i * 2 + 1],
                    (a << 24) | (r << 16) | (g << 8) | b);
            }
        }
    }

    static int clamp8(float v) { return v < 0 ? 0 : (v > 255 ? 255 : (int) v); }
}
