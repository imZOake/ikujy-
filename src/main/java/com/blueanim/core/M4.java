package com.blueanim.core;

/** Minimal 4x4 matrix, column-major (same layout OpenGL / JOML's set(float[]) expects). */
public final class M4 {
    public final float[] m = new float[16];

    public M4() { identity(); }
    public M4(M4 o) { System.arraycopy(o.m, 0, m, 0, 16); }

    public M4 identity() {
        java.util.Arrays.fill(m, 0f);
        m[0] = m[5] = m[10] = m[15] = 1f;
        return this;
    }

    public M4 copy() { return new M4(this); }

    /** this = this * o */
    public M4 mul(M4 o) {
        float[] r = new float[16];
        for (int c = 0; c < 4; c++) {
            for (int rr = 0; rr < 4; rr++) {
                float s = 0;
                for (int k = 0; k < 4; k++) s += m[k * 4 + rr] * o.m[c * 4 + k];
                r[c * 4 + rr] = s;
            }
        }
        System.arraycopy(r, 0, m, 0, 16);
        return this;
    }

    public M4 translate(float x, float y, float z) {
        M4 t = new M4();
        t.m[12] = x; t.m[13] = y; t.m[14] = z;
        return mul(t);
    }

    public M4 scale(float x, float y, float z) {
        M4 t = new M4();
        t.m[0] = x; t.m[5] = y; t.m[10] = z;
        return mul(t);
    }

    public M4 rotX(float deg) {
        float a = (float) Math.toRadians(deg), c = (float) Math.cos(a), s = (float) Math.sin(a);
        M4 t = new M4();
        t.m[5] = c; t.m[9] = -s; t.m[6] = s; t.m[10] = c;
        return mul(t);
    }

    public M4 rotY(float deg) {
        float a = (float) Math.toRadians(deg), c = (float) Math.cos(a), s = (float) Math.sin(a);
        M4 t = new M4();
        t.m[0] = c; t.m[8] = s; t.m[2] = -s; t.m[10] = c;
        return mul(t);
    }

    public M4 rotZ(float deg) {
        float a = (float) Math.toRadians(deg), c = (float) Math.cos(a), s = (float) Math.sin(a);
        M4 t = new M4();
        t.m[0] = c; t.m[4] = -s; t.m[1] = s; t.m[5] = c;
        return mul(t);
    }

    /** Rotation about an arbitrary axis (unit vector). */
    public M4 rotAxis(V3 axis, float deg) {
        V3 n = axis.norm();
        float a = (float) Math.toRadians(deg), c = (float) Math.cos(a), s = (float) Math.sin(a), k = 1 - c;
        M4 t = new M4();
        t.m[0] = c + n.x * n.x * k;       t.m[4] = n.x * n.y * k - n.z * s; t.m[8] = n.x * n.z * k + n.y * s;
        t.m[1] = n.y * n.x * k + n.z * s; t.m[5] = c + n.y * n.y * k;       t.m[9] = n.y * n.z * k - n.x * s;
        t.m[2] = n.z * n.x * k - n.y * s; t.m[6] = n.z * n.y * k + n.x * s; t.m[10] = c + n.z * n.z * k;
        return mul(t);
    }

    public V3 transform(V3 p) {
        return new V3(
            m[0] * p.x + m[4] * p.y + m[8] * p.z + m[12],
            m[1] * p.x + m[5] * p.y + m[9] * p.z + m[13],
            m[2] * p.x + m[6] * p.y + m[10] * p.z + m[14]);
    }

    public V3 transform(float x, float y, float z) { return transform(new V3(x, y, z)); }

    /** Returns clip-space {x,y,z,w}. */
    public float[] clip(V3 p) {
        return new float[] {
            m[0] * p.x + m[4] * p.y + m[8] * p.z + m[12],
            m[1] * p.x + m[5] * p.y + m[9] * p.z + m[13],
            m[2] * p.x + m[6] * p.y + m[10] * p.z + m[14],
            m[3] * p.x + m[7] * p.y + m[11] * p.z + m[15]};
    }

    public static M4 lookAt(V3 eye, V3 target, V3 up) {
        V3 f = target.sub(eye).norm();
        V3 s = f.cross(up).norm();
        V3 u = s.cross(f);
        M4 r = new M4();
        r.m[0] = s.x; r.m[4] = s.y; r.m[8] = s.z;
        r.m[1] = u.x; r.m[5] = u.y; r.m[9] = u.z;
        r.m[2] = -f.x; r.m[6] = -f.y; r.m[10] = -f.z;
        r.m[12] = -s.dot(eye); r.m[13] = -u.dot(eye); r.m[14] = f.dot(eye);
        return r;
    }

    public static M4 perspective(float fovYDeg, float aspect, float near, float far) {
        float f = (float) (1.0 / Math.tan(Math.toRadians(fovYDeg) / 2.0));
        M4 r = new M4();
        java.util.Arrays.fill(r.m, 0f);
        r.m[0] = f / aspect;
        r.m[5] = f;
        r.m[10] = (far + near) / (near - far);
        r.m[11] = -1f;
        r.m[14] = (2f * far * near) / (near - far);
        return r;
    }
}
