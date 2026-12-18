package com.blueanim.core;

/** Per-frame scene builder handed to each shot: camera, stage, avatar, ball and the effect toolbox. */
public final class Ctx {
    public final float t;       // global time in seconds
    public final float lt;      // seconds since the shot started
    public final float p;       // 0..1 progress through the shot
    public final float dur;     // shot duration
    public final FrameScene fs;
    public final Mesh w;
    public final Overlay under, over;

    // camera
    public V3 eye = new V3(0, 1.6f, 5), target = new V3(0, 1, 0), fwd = new V3(0, 0, -1), right = new V3(1, 0, 0), up = new V3(0, 1, 0);
    public float fov = 70f, roll = 0f;
    private boolean camSet;

    public Ctx(float t, float start, float end, FrameScene fs) {
        this.t = t; this.lt = t - start; this.dur = end - start;
        this.p = Ease.clamp01((t - start) / (end - start));
        this.fs = fs; this.w = fs.world; this.under = fs.under; this.over = fs.over;
    }

    public static int argb(int a, int r, int g, int b) { return (a << 24) | (r << 16) | (g << 8) | b; }
    public static int withAlpha(int rgb, float a) { return ((int) (Ease.clamp01(a) * 255) << 24) | (rgb & 0xFFFFFF); }

    // ------------------------------------------------------------------ camera
    public void cam(V3 eye, V3 target, float rollDeg, float fovDeg) {
        this.eye = eye.copy(); this.target = target.copy(); this.roll = rollDeg; this.fov = fovDeg;
        recomputeBasis();
        camSet = true;
    }

    public void cam(float ex, float ey, float ez, float tx, float ty, float tz, float rollDeg, float fovDeg) {
        cam(new V3(ex, ey, ez), new V3(tx, ty, tz), rollDeg, fovDeg);
    }

    /** Interpolates between two camera set-ups using the shot's progress (eased). */
    public void camLerp(float[] a, float[] b, float e) {
        float k = Ease.clamp01(e);
        cam(Ease.lerp(a[0], b[0], k), Ease.lerp(a[1], b[1], k), Ease.lerp(a[2], b[2], k),
            Ease.lerp(a[3], b[3], k), Ease.lerp(a[4], b[4], k), Ease.lerp(a[5], b[5], k),
            Ease.lerp(a[6], b[6], k), Ease.lerp(a[7], b[7], k));
    }

    /** Handheld shake in screen space. */
    public void shake(float amp, float speed) {
        float sx = (float) (Math.sin(t * speed * 6.1f) + 0.6 * Math.sin(t * speed * 13.7f + 1.3f)) * amp;
        float sy = (float) (Math.sin(t * speed * 7.3f + 2.0f) + 0.6 * Math.sin(t * speed * 17.9f)) * amp;
        eye = eye.add(right.mul(sx)).add(up.mul(sy));
        target = target.add(right.mul(sx)).add(up.mul(sy));
        recomputeBasis();
    }

    private void recomputeBasis() {
        fwd = target.sub(eye).norm();
        V3 worldUp = Math.abs(fwd.y) > 0.995f ? new V3(0, 0, 1) : new V3(0, 1, 0);
        V3 r = fwd.cross(worldUp).norm();
        V3 u = r.cross(fwd).norm();
        float a = (float) Math.toRadians(roll);
        right = r.mul((float) Math.cos(a)).add(u.mul((float) Math.sin(a))).norm();
        up = right.cross(fwd).norm();
    }

    /** Finalises matrices. Called by the Timeline after the shot has run. */
    public void finish() {
        fs.has3D = camSet;
        if (!camSet) return;
        recomputeBasis();
        fs.fov = fov;
        fs.eye = eye.copy();
        M4 view = M4.lookAt(eye, target, up);
        fs.view = view;
        fs.projView = M4.perspective(fov, fs.aspect, 0.04f, 600f).mul(view);
    }

    // ------------------------------------------------------------------ environment
    public void stage(float r, float g, float b) { w.append(Stage.get(), r, g, b, 1f); }
    public void stage(float k) { stage(k, k, k); }

    public void ground(int argb, float half, float y) {
        w.quad(Layer.OPAQUE, new V3(-half, y, -half), new V3(half, y, -half), new V3(half, y, half), new V3(-half, y, half), argb);
    }

    public void sky(int top, int bottom) { under.gradV(Blend.NORMAL, 0, 0, 1, 1, top, bottom); }

    public void stars(int seed, int n, float minAlpha) {
        for (int i = 0; i < n; i++) {
            V3 d = new V3(Rng.sgn(seed, i * 3), Rng.sgn(seed, i * 3 + 1), Rng.sgn(seed, i * 3 + 2)).norm();
            V3 pos = eye.add(d.mul(60f));
            float tw = 0.65f + 0.35f * (float) Math.sin(t * (2 + Rng.h(seed, i + 900) * 4) + i);
            float a = Math.max(minAlpha, Rng.h(seed, i + 500)) * tw;
            sprite(pos, 0.22f + 0.35f * Rng.h(seed, i + 700), 0, argb((int) (a * 255), 200, 220, 255), Layer.ADD);
        }
    }

    // ------------------------------------------------------------------ actors
    public Avatar.Rig avatar(V3 pos, float yawDeg, Pose pose, float scale, int tint) {
        M4 root = new M4().translate(pos.x, pos.y, pos.z).rotY(yawDeg).scale(scale, scale, scale);
        return Avatar.emit(w, root, pose, fs.slimSkin, tint);
    }

    public Avatar.Rig avatar(M4 root, Pose pose, int tint) { return Avatar.emit(w, root, pose, fs.slimSkin, tint); }

    public void ball(V3 pos, float r, float spinDeg, V3 axis, float glow, float dim) {
        M4 rot = new M4().rotAxis(axis, spinDeg);
        Ball.emit(w, pos, r, rot, glow, dim);
    }

    /** Unit cube with per-face shading, arbitrary rotation. */
    public void cube(V3 c, float size, M4 rot, int argb) {
        float h = size / 2;
        V3[] v = new V3[8];
        for (int i = 0; i < 8; i++) {
            V3 q = new V3((i & 1) == 0 ? -h : h, (i & 2) == 0 ? -h : h, (i & 4) == 0 ? -h : h);
            v[i] = rot.transform(q).add(c);
        }
        int[][] f = {{4, 5, 7, 6}, {0, 1, 3, 2}, {0, 4, 6, 2}, {1, 5, 7, 3}, {2, 3, 7, 6}, {0, 1, 5, 4}};
        float[] sh = {0.8f, 0.7f, 0.6f, 0.9f, 1.0f, 0.5f};
        for (int i = 0; i < 6; i++) w.quad(Layer.OPAQUE, v[f[i][0]], v[f[i][1]], v[f[i][2]], v[f[i][3]], Avatar.shadeColor(argb, sh[i]));
    }

    // ------------------------------------------------------------------ effects (world space)
    /** Soft additive glow disc facing the camera. */
    public void glow(V3 c, float r, int argb) {
        int a = (argb >>> 24) & 255, rgb = argb & 0xFFFFFF;
        int mid = ((int) (a * 0.38f) << 24) | rgb, edge = rgb;
        int n = 14;
        for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n;
            V3 in0 = c.add(right.mul((float) Math.cos(a0) * r * 0.45f)).add(up.mul((float) Math.sin(a0) * r * 0.45f));
            V3 in1 = c.add(right.mul((float) Math.cos(a1) * r * 0.45f)).add(up.mul((float) Math.sin(a1) * r * 0.45f));
            V3 ou0 = c.add(right.mul((float) Math.cos(a0) * r)).add(up.mul((float) Math.sin(a0) * r));
            V3 ou1 = c.add(right.mul((float) Math.cos(a1) * r)).add(up.mul((float) Math.sin(a1) * r));
            w.tri(Layer.ADD, c, in0, in1, argb, mid, mid);
            w.quad(Layer.ADD, in0, ou0, ou1, in1, mid, edge, edge, mid);
        }
    }

    /** Camera-facing square sprite. */
    public void sprite(V3 c, float size, float rotDeg, int argb, Layer layer) {
        float a = (float) Math.toRadians(rotDeg), ca = (float) Math.cos(a) * size / 2, sa = (float) Math.sin(a) * size / 2;
        V3 rx = right.mul(ca).add(up.mul(sa)), ry = up.mul(ca).sub(right.mul(sa));
        w.quad(layer, c.sub(rx).add(ry), c.add(rx).add(ry), c.add(rx).sub(ry), c.sub(rx).sub(ry), argb);
    }

    /** Four-point sparkle star. */
    public void star(V3 c, float size, float rotDeg, int argb) {
        int rgb = argb & 0xFFFFFF, tip = rgb;
        for (int k = 0; k < 2; k++) {
            float a = (float) Math.toRadians(rotDeg + 90 * k);
            V3 ax = right.mul((float) Math.cos(a)).add(up.mul((float) Math.sin(a)));
            V3 ay = up.mul((float) Math.cos(a)).sub(right.mul((float) Math.sin(a)));
            float len = size, wd = size * 0.10f;
            w.quad(Layer.ADD, c.sub(ax.mul(len)), c.add(ay.mul(wd)), c.add(ax.mul(len)), c.sub(ay.mul(wd)), tip, argb, tip, argb);
        }
        glow(c, size * 0.35f, argb);
    }

    /** Camera-facing ribbon between two points. */
    public void streak(V3 a, V3 b, float width, int ca, int cb, Layer layer) {
        V3 d = b.sub(a);
        V3 mid = a.add(d.mul(0.5f));
        V3 side = d.cross(eye.sub(mid)).norm().mul(width / 2);
        w.quad(layer, a.add(side), a.sub(side), b.sub(side), b.add(side), ca, ca, cb, cb);
    }

    public void streak(V3 a, V3 b, float width, int argb) { streak(a, b, width, argb, argb & 0xFFFFFF, Layer.ADD); }

    /** Jagged lightning bolt (re-seeded by the caller for flicker). */
    public void bolt(V3 a, V3 b, int seed, float jag, float width, int argb) {
        int segs = 9;
        V3 prev = a;
        V3 d = b.sub(a);
        for (int i = 1; i <= segs; i++) {
            float k = i / (float) segs;
            V3 p = a.add(d.mul(k));
            if (i < segs) p = p.add(right.mul(Rng.sgn(seed, i * 2) * jag)).add(up.mul(Rng.sgn(seed, i * 2 + 1) * jag));
            streak(prev, p, width, argb);
            streak(prev, p, width * 3.2f, withAlpha(argb & 0xFFFFFF, 0.22f * ((argb >>> 24) / 255f)));
            prev = p;
        }
    }

    /** Flat ring in the plane with the given normal. */
    public void ring(V3 c, V3 normal, float r0, float r1, int argb, Layer layer) {
        V3 n = normal.norm();
        V3 ref = Math.abs(n.y) > 0.9f ? new V3(1, 0, 0) : new V3(0, 1, 0);
        V3 u = n.cross(ref).norm(), v = n.cross(u).norm();
        int seg = 40, rgb = argb & 0xFFFFFF, a = (argb >>> 24) & 255;
        int inner = (int) (a * 0.15f) << 24 | rgb;
        for (int i = 0; i < seg; i++) {
            double a0 = 2 * Math.PI * i / seg, a1 = 2 * Math.PI * (i + 1) / seg;
            V3 p0 = c.add(u.mul((float) Math.cos(a0) * r0)).add(v.mul((float) Math.sin(a0) * r0));
            V3 p1 = c.add(u.mul((float) Math.cos(a0) * r1)).add(v.mul((float) Math.sin(a0) * r1));
            V3 p2 = c.add(u.mul((float) Math.cos(a1) * r1)).add(v.mul((float) Math.sin(a1) * r1));
            V3 p3 = c.add(u.mul((float) Math.cos(a1) * r0)).add(v.mul((float) Math.sin(a1) * r0));
            w.quad(layer, p0, p1, p2, p3, inner, argb, argb, inner);
        }
    }

    /** Particle burst, deterministic from seed/age. */
    public void burst(int seed, int n, V3 origin, float speed, float gravity, float age, float life, float size, int[] palette, Layer layer) {
        for (int i = 0; i < n; i++) {
            float a = age / (life * (0.6f + 0.6f * Rng.h(seed, i)));
            if (a < 0 || a > 1) continue;
            V3 dir = new V3(Rng.sgn(seed, i * 4), Rng.sgn(seed, i * 4 + 1) * 0.8f + 0.2f, Rng.sgn(seed, i * 4 + 2)).norm();
            float sp = speed * (0.35f + 0.65f * Rng.h(seed, i * 4 + 3));
            V3 pos = origin.add(dir.mul(sp * age)).add(0, -0.5f * gravity * age * age, 0);
            int col = palette[(int) (Rng.h(seed, i + 77) * palette.length) % palette.length];
            float fade = (1 - a) * (a < 0.08f ? a / 0.08f : 1f);
            sprite(pos, size * (0.5f + Rng.h(seed, i + 31)) * (1 - 0.5f * a), age * 120 * Rng.sgn(seed, i + 5),
                withAlpha(col, ((col >>> 24) == 0 ? 1f : (col >>> 24) / 255f) * fade), layer);
        }
    }

    /** Rising blue flames wrapped around a point (aura). */
    public void flames(V3 c, float height, float radius, int count, int rgb, float intensity) {
        for (int i = 0; i < count; i++) {
            float ph = (t * (0.6f + Rng.h(5, i) * 0.7f) + Rng.h(6, i)) % 1f;
            float ang = Rng.h(7, i) * 6.2832f + t * (0.8f + Rng.h(8, i));
            float rr = radius * (0.5f + 0.5f * Rng.h(9, i)) * (1 - 0.45f * ph);
            V3 pos = c.add((float) Math.cos(ang) * rr, ph * height - height * 0.2f, (float) Math.sin(ang) * rr);
            float al = (float) Math.sin(Math.PI * ph) * intensity;
            glow(pos, radius * (0.35f + 0.25f * Rng.h(10, i)) * (1 - 0.5f * ph), withAlpha(rgb, al * 0.8f));
        }
    }

    // ------------------------------------------------------------------ screen-space overlays
    public void radialLines(int seed, int n, float innerR, float outerR, int argb, float rot) {
        float ar = fs.aspect;
        for (int i = 0; i < n; i++) {
            float ang = (i + Rng.h(seed, i) * 0.8f) / n * 6.2832f + rot;
            float wd = 0.004f + 0.012f * Rng.h(seed, i + 40);
            float r0 = innerR * (0.9f + 0.6f * Rng.h(seed, i + 80));
            float cs = (float) Math.cos(ang), sn = (float) Math.sin(ang);
            float cs2 = (float) Math.cos(ang + wd), sn2 = (float) Math.sin(ang + wd);
            over.quad(Blend.ADDITIVE, 0.5f + cs * r0 / ar, 0.5f + sn * r0, 0.5f + cs2 * r0 / ar, 0.5f + sn2 * r0,
                0.5f + cs * outerR / ar, 0.5f + sn * outerR, 0.5f + cs * outerR / ar, 0.5f + sn * outerR,
                argb, argb, argb & 0xFFFFFF, argb & 0xFFFFFF);
        }
    }

    /** Dark ink slash across the screen (screen-space parallelogram). */
    public void ink(float x0, float y0, float x1, float y1, float width, int argb) {
        float dx = x1 - x0, dy = y1 - y0, l = (float) Math.sqrt(dx * dx + dy * dy);
        float nx = -dy / l * width, ny = dx / l * width;
        over.quad(Blend.NORMAL, x0, y0, x0 + nx * 0.2f + dx * 0.0f, y0 + ny * 0.2f, x1 + nx * 0.6f, y1 + ny * 0.6f, x1, y1, argb, argb, argb, argb);
    }
}
