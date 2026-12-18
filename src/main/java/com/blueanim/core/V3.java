package com.blueanim.core;

/** Minimal 3D vector (mutable). No external dependencies so the core can be unit-tested outside Minecraft. */
public final class V3 {
    public float x, y, z;

    public V3() {}
    public V3(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
    public V3(V3 o) { this(o.x, o.y, o.z); }

    public static V3 of(float x, float y, float z) { return new V3(x, y, z); }

    public V3 set(float x, float y, float z) { this.x = x; this.y = y; this.z = z; return this; }
    public V3 copy() { return new V3(x, y, z); }
    public V3 add(V3 o) { return new V3(x + o.x, y + o.y, z + o.z); }
    public V3 add(float dx, float dy, float dz) { return new V3(x + dx, y + dy, z + dz); }
    public V3 sub(V3 o) { return new V3(x - o.x, y - o.y, z - o.z); }
    public V3 mul(float s) { return new V3(x * s, y * s, z * s); }
    public float dot(V3 o) { return x * o.x + y * o.y + z * o.z; }
    public V3 cross(V3 o) { return new V3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x); }
    public float len() { return (float) Math.sqrt(x * x + y * y + z * z); }
    public V3 norm() { float l = len(); return l < 1e-8f ? new V3(0, 1, 0) : new V3(x / l, y / l, z / l); }
    public static V3 lerp(V3 a, V3 b, float t) {
        return new V3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
    }

    @Override public String toString() { return "(" + x + "," + y + "," + z + ")"; }
}
