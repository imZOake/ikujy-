import com.blueanim.core.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Software preview of the exact FrameScene the Minecraft renderer draws (depth-buffered triangle rasteriser). */
public class Preview {
    static int W = 640, H = 360;
    static float[] R, G, B, Z;
    static BufferedImage skin;

    public static void main(String[] a) throws Exception {
        String out = a[0];
        skin = ImageIO.read(new File(a[1]));
        int cols = 4, rowsPer = 3;
        java.util.List<Float> times = new java.util.ArrayList<>();
        for (int i = 2; i < a.length; i++) times.add(Float.parseFloat(a[i]));
        int per = cols * rowsPer;
        for (int s = 0; s * per < times.size(); s++) {
            BufferedImage sheet = new BufferedImage(W * cols, H * rowsPer, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = sheet.createGraphics();
            for (int i = 0; i < per && s * per + i < times.size(); i++) {
                float t = times.get(s * per + i);
                BufferedImage f = render(t);
                g.drawImage(f, (i % cols) * W, (i / cols) * H, null);
                g.setColor(Color.YELLOW);
                g.setFont(new Font("SansSerif", Font.BOLD, 14));
                g.drawString(String.format("t=%.2f  S%02d", t, Timeline.shotIndex(t) + 1), (i % cols) * W + 6, (i / cols) * H + 16);
            }
            g.dispose();
            ImageIO.write(sheet, "png", new File(out + "_" + s + ".png"));
        }
    }

    static BufferedImage render(float t) {
        FrameScene fs = Timeline.build(t, (float) W / H, false);
        R = new float[W * H]; G = new float[W * H]; B = new float[W * H]; Z = new float[W * H];
        java.util.Arrays.fill(Z, Float.MAX_VALUE);
        for (Overlay.Q q : fs.under.quads) overlay(q);
        if (fs.has3D) {
            for (Layer l : Layer.values()) {
                Mesh.Buf b = fs.world.buf(l);
                for (int i = 0; i + 3 < b.n; i += 4) {
                    quad3(fs, b, i, l);
                }
            }
        }
        for (Overlay.Q q : fs.over.quads) overlay(q);
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < W * H; i++) {
            int r = clamp(R[i]), g = clamp(G[i]), b = clamp(B[i]);
            img.setRGB(i % W, i / W, (r << 16) | (g << 8) | b);
        }
        caption(img, t, fs);
        return img;
    }

    static int clamp(float v) { return v < 0 ? 0 : v > 255 ? 255 : (int) v; }

    // vertex: x,y (pixels), invw, z, u/w, v/w, r,g,b,a (all pre-divided by w for perspective-correct)
    static void quad3(FrameScene fs, Mesh.Buf b, int i, Layer l) {
        float[][] v = new float[4][];
        for (int k = 0; k < 4; k++) {
            V3 p = new V3(b.xyz[(i + k) * 3], b.xyz[(i + k) * 3 + 1], b.xyz[(i + k) * 3 + 2]);
            float[] c = fs.projView.clip(p);
            int col = b.col[i + k];
            v[k] = new float[] {c[0], c[1], c[2], c[3], b.uv[(i + k) * 2], b.uv[(i + k) * 2 + 1],
                (col >> 16) & 255, (col >> 8) & 255, col & 255, (col >>> 24) & 255};
        }
        tri3(v[0], v[1], v[2], l);
        tri3(v[0], v[2], v[3], l);
    }

    static void tri3(float[] a, float[] b, float[] c, Layer l) {
        // clip against w > near
        java.util.List<float[]> poly = new java.util.ArrayList<>(java.util.List.of(a, b, c));
        float near = 0.05f;
        java.util.List<float[]> out = new java.util.ArrayList<>();
        for (int i = 0; i < poly.size(); i++) {
            float[] p = poly.get(i), q = poly.get((i + 1) % poly.size());
            boolean pi = p[3] > near, qi = q[3] > near;
            if (pi) out.add(p);
            if (pi != qi) {
                float t = (near - p[3]) / (q[3] - p[3]);
                float[] r = new float[p.length];
                for (int k = 0; k < p.length; k++) r[k] = p[k] + (q[k] - p[k]) * t;
                out.add(r);
            }
        }
        for (int i = 1; i + 1 < out.size(); i++) raster(out.get(0), out.get(i), out.get(i + 1), l, true);
    }

    static void overlay(Overlay.Q q) {
        float[][] v = new float[4][];
        for (int k = 0; k < 4; k++) {
            int col = q.col[k];
            v[k] = new float[] {q.xy[k * 2] * W, q.xy[k * 2 + 1] * H, 0f, 1f, q.uv[k * 2], q.uv[k * 2 + 1],
                (col >> 16) & 255, (col >> 8) & 255, col & 255, (col >>> 24) & 255};
        }
        Blend bl = q.blend;
        raster2d(v[0], v[1], v[2], bl, q.skin);
        raster2d(v[0], v[2], v[3], bl, q.skin);
    }

    static void raster(float[] a, float[] b, float[] c, Layer l, boolean persp) {
        float[][] s = new float[3][];
        float[][] in = {a, b, c};
        for (int k = 0; k < 3; k++) {
            float w = in[k][3];
            float sx = (in[k][0] / w * 0.5f + 0.5f) * W, sy = (1 - (in[k][1] / w * 0.5f + 0.5f)) * H, z = in[k][2] / w;
            float iw = 1f / w;
            s[k] = new float[] {sx, sy, z, iw, in[k][4] * iw, in[k][5] * iw, in[k][6] * iw, in[k][7] * iw, in[k][8] * iw, in[k][9] * iw};
        }
        fill(s[0], s[1], s[2], l == Layer.ADD ? Blend.ADDITIVE : Blend.NORMAL, l == Layer.SKIN, l == Layer.OPAQUE || l == Layer.SKIN, true);
    }

    static void raster2d(float[] a, float[] b, float[] c, Blend bl, boolean skinTex) {
        float[][] s = new float[3][];
        float[][] in = {a, b, c};
        for (int k = 0; k < 3; k++) s[k] = new float[] {in[k][0], in[k][1], 0, 1, in[k][4], in[k][5], in[k][6], in[k][7], in[k][8], in[k][9]};
        fill(s[0], s[1], s[2], bl, skinTex, false, false);
    }

    static void fill(float[] a, float[] b, float[] c, Blend blend, boolean tex, boolean depthWrite, boolean depthTest) {
        float minX = Math.min(a[0], Math.min(b[0], c[0])), maxX = Math.max(a[0], Math.max(b[0], c[0]));
        float minY = Math.min(a[1], Math.min(b[1], c[1])), maxY = Math.max(a[1], Math.max(b[1], c[1]));
        int x0 = Math.max(0, (int) Math.floor(minX)), x1 = Math.min(W - 1, (int) Math.ceil(maxX));
        int y0 = Math.max(0, (int) Math.floor(minY)), y1 = Math.min(H - 1, (int) Math.ceil(maxY));
        if (x1 < x0 || y1 < y0) return;
        if ((long) (x1 - x0) * (y1 - y0) > 4_000_000L) return;
        float den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1]);
        if (Math.abs(den) < 1e-9f) return;
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) {
            float px = x + 0.5f, py = y + 0.5f;
            float l1 = ((b[1] - c[1]) * (px - c[0]) + (c[0] - b[0]) * (py - c[1])) / den;
            float l2 = ((c[1] - a[1]) * (px - c[0]) + (a[0] - c[0]) * (py - c[1])) / den;
            float l3 = 1 - l1 - l2;
            if (l1 < 0 || l2 < 0 || l3 < 0) continue;
            int idx = y * W + x;
            float z = l1 * a[2] + l2 * b[2] + l3 * c[2];
            if (depthTest && z > Z[idx]) continue;
            float iw = l1 * a[3] + l2 * b[3] + l3 * c[3];
            if (iw <= 0) continue;
            float r = (l1 * a[6] + l2 * b[6] + l3 * c[6]) / iw, g = (l1 * a[7] + l2 * b[7] + l3 * c[7]) / iw,
                bl = (l1 * a[8] + l2 * b[8] + l3 * c[8]) / iw, al = (l1 * a[9] + l2 * b[9] + l3 * c[9]) / iw;
            if (tex) {
                float u = (l1 * a[4] + l2 * b[4] + l3 * c[4]) / iw, v = (l1 * a[5] + l2 * b[5] + l3 * c[5]) / iw;
                int tx = Math.min(63, Math.max(0, (int) (u * 64))), ty = Math.min(63, Math.max(0, (int) (v * 64)));
                int tc = skin.getRGB(tx, ty);
                float ta = ((tc >>> 24) & 255) / 255f;
                if (ta < 0.1f) continue;
                r = r / 255f * ((tc >> 16) & 255); g = g / 255f * ((tc >> 8) & 255); bl = bl / 255f * (tc & 255); al = al * ta;
            }
            float aN = al / 255f;
            switch (blend) {
                case NORMAL:
                    R[idx] = R[idx] * (1 - aN) + r * aN; G[idx] = G[idx] * (1 - aN) + g * aN; B[idx] = B[idx] * (1 - aN) + bl * aN;
                    if (depthWrite && aN > 0.5f) Z[idx] = z;
                    break;
                case ADDITIVE:
                    R[idx] += r * aN; G[idx] += g * aN; B[idx] += bl * aN; break;
                case INVERT: {
                    float sr = r / 255f, sg = g / 255f, sb = bl / 255f, sa = aN;
                    R[idx] = (sr * (1 - R[idx] / 255f) + R[idx] / 255f * (1 - sa)) * 255f;
                    G[idx] = (sg * (1 - G[idx] / 255f) + G[idx] / 255f * (1 - sa)) * 255f;
                    B[idx] = (sb * (1 - B[idx] / 255f) + B[idx] / 255f * (1 - sa)) * 255f;
                    break;
                }
            }
        }
    }

    static void caption(BufferedImage img, float t, FrameScene fs) {
        Dialogue.State st = Dialogue.at(t);
        FrameScene cap = new FrameScene();
        Caption.portrait(cap.over, (float) W / H, st.panelAlpha);
        float[] saveR = R, saveG = G, saveB = B;
        R = new float[W * H]; G = new float[W * H]; B = new float[W * H];
        for (int i = 0; i < W * H; i++) { int p = img.getRGB(i % W, i / W); R[i] = (p >> 16) & 255; G[i] = (p >> 8) & 255; B[i] = p & 255; }
        for (Overlay.Q q : cap.over.quads) overlay(q);
        for (int i = 0; i < W * H; i++) img.setRGB(i % W, i / W, (clamp(R[i]) << 16) | (clamp(G[i]) << 8) | clamp(B[i]));
        if (st.panelAlpha <= 0.01f) return;
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int fh = Math.round(Caption.FONT_PX * H * 1.1f);
        g.setFont(new Font("SansSerif", Font.BOLD, Math.max(8, fh)));
        FontMetrics fm = g.getFontMetrics();
        String name = "PlayerName";
        float al = st.panelAlpha;
        int nx = W / 2 - fm.stringWidth(name) / 2, ny = Math.round(Caption.NAME_CY * H) + fm.getAscent() / 2 - 2;
        g.setColor(new Color(0, 0, 0, (int) (200 * al))); g.drawString(name, nx + 1, ny + 1);
        g.setColor(new Color(0x2A, 0x46, 0xE8, (int) (255 * al))); g.drawString(name, nx, ny);
        if (st.line != null) {
            StringBuilder full = new StringBuilder();
            for (Dialogue.Seg s : st.line.segs) full.append(s.text);
            int tw = fm.stringWidth(full.toString());
            int x = W / 2 - tw / 2, y = Math.round(Caption.TEXT_CY * H) + fm.getAscent() / 2 - 2;
            int left = st.typedChars;
            for (Dialogue.Seg s : st.line.segs) {
                String part = s.text.substring(0, Math.min(s.text.length(), Math.max(0, left)));
                left -= s.text.length();
                g.setColor(new Color(0, 0, 0, (int) (220 * al * st.textAlpha))); g.drawString(part, x + 1, y + 1);
                g.setColor(new Color((s.rgb >> 16) & 255, (s.rgb >> 8) & 255, s.rgb & 255, (int) (255 * al * st.textAlpha)));
                g.drawString(part, x, y);
                x += fm.stringWidth(s.text);
            }
        }
        g.dispose();
    }
}
