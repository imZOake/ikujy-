package com.blueanim.client;

import com.blueanim.core.Caption;
import com.blueanim.core.Dialogue;
import com.blueanim.core.FrameScene;
import com.blueanim.core.Overlay;
import com.blueanim.core.Timeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * Plays the cutscene as a full-screen Screen. Because it is a Screen, the real world camera, FOV, HUD and
 * input state are never modified: when the screen closes, normal gameplay resumes exactly as it was.
 */
public final class CutsceneScreen extends Screen {
    /** Seconds the sound engine needs between play() and audible output; the timeline is shifted by this. */
    public static final float AUDIO_LATENCY = 0.06f;
    public static final Identifier SOUND_ID = Identifier.of("blueanim", "cutscene");

    private final SkinTextures skin;
    private final String username;
    private PositionedSoundInstance sound;
    private long startNanos = -1;
    private long pausedAtNanos = -1;
    private boolean finished;
    private int hurtBaseline = -1;

    public CutsceneScreen(SkinTextures skin, String username) {
        super(Text.empty());
        this.skin = skin;
        this.username = username;
    }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    protected void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        // hide the cursor while the cutscene plays; vanilla re-locks it when the screen closes
        GLFW.glfwSetInputMode(mc.getWindow().getHandle(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_HIDDEN);
        if (sound == null) {
            sound = PositionedSoundInstance.master(SoundEvent.of(SOUND_ID), 1.0f, 1.0f);
            mc.getSoundManager().play(sound);
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) { /* we cover the whole screen */ }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) { finish(); return; }
        // abort if the player gets hurt during the cutscene
        if (hurtBaseline < 0) hurtBaseline = mc.player.hurtTime;
        else if (mc.player.hurtTime > hurtBaseline && mc.player.hurtTime > 0) { finish(); return; }

        long now = System.nanoTime();
        if (startNanos < 0) startNanos = now;
        float t = (now - startNanos) / 1_000_000_000f - AUDIO_LATENCY;
        if (t >= Timeline.DURATION) { finish(); return; }
        if (t < 0f) t = 0f;

        int fbW = mc.getWindow().getFramebufferWidth(), fbH = mc.getWindow().getFramebufferHeight();
        float aspect = fbW / (float) Math.max(1, fbH);
        FrameScene fs = Timeline.build(t, aspect, skin.model() == SkinTextures.Model.SLIM);
        Identifier tex = skin.texture();
        GlRenderer.draw(fs, tex);

        // ---- caption panel (the only UI kept from the reference) ----
        Dialogue.State st = Dialogue.at(t);
        if (st.panelAlpha > 0.01f) {
            Overlay portrait = new Overlay();
            Caption.portrait(portrait, aspect, st.panelAlpha);
            GlRenderer.drawOverlayOnly(portrait, tex);
            drawCaptionText(ctx, st, fbH);
        }
    }

    private void drawCaptionText(DrawContext ctx, Dialogue.State st, int fbH) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var tr = mc.textRenderer;
        double gs = mc.getWindow().getScaleFactor();
        float scale = (float) (Caption.FONT_PX * fbH / (tr.fontHeight * gs));
        float w = this.width, h = this.height;

        // name (always shown while the panel is visible)
        drawCentered(ctx, Text.literal(username).setStyle(Style.EMPTY.withBold(true)), w / 2f, Caption.NAME_CY * h, scale,
            Dialogue.NAME_BLUE, st.panelAlpha);

        if (st.line == null) return;
        // typed text split over coloured segments, centred as one line
        float full = 0;
        for (Dialogue.Seg s : st.line.segs) full += tr.getWidth(Text.literal(s.text).setStyle(Style.EMPTY.withBold(true))) * scale;
        float x = w / 2f - full / 2f;
        int left = st.typedChars;
        float a = st.panelAlpha * st.textAlpha;
        for (Dialogue.Seg s : st.line.segs) {
            Text whole = Text.literal(s.text).setStyle(Style.EMPTY.withBold(true));
            String part = s.text.substring(0, Math.min(s.text.length(), Math.max(0, left)));
            left -= s.text.length();
            if (!part.isEmpty()) drawLeft(ctx, Text.literal(part).setStyle(Style.EMPTY.withBold(true)), x, Caption.TEXT_CY * h, scale, s.rgb, a);
            x += tr.getWidth(whole) * scale;
        }
    }

    private void drawCentered(DrawContext ctx, Text text, float cx, float cy, float scale, int rgb, float alpha) {
        var tr = MinecraftClient.getInstance().textRenderer;
        drawLeft(ctx, text, cx - tr.getWidth(text) * scale / 2f, cy, scale, rgb, alpha);
    }

    /** Draws bold text with a black outline, left edge at x and vertical centre at cy (GUI units). */
    private void drawLeft(DrawContext ctx, Text text, float x, float cy, float scale, int rgb, float alpha) {
        if (alpha < 0.03f) return;
        var tr = MinecraftClient.getInstance().textRenderer;
        int a = Math.max(8, Math.min(255, (int) (alpha * 255)));
        int col = (a << 24) | (rgb & 0xFFFFFF), outline = (a << 24);
        float y = cy - tr.fontHeight * scale / 2f;
        var m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(scale, scale, 1f);
        float o = 1f; // outline offset in font pixels
        ctx.drawText(tr, text, (int) -o, 0, outline, false);
        ctx.drawText(tr, text, (int) o, 0, outline, false);
        ctx.drawText(tr, text, 0, (int) -o, outline, false);
        ctx.drawText(tr, text, 0, (int) o, outline, false);
        ctx.drawText(tr, text, 0, 0, col, false);
        m.pop();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) { finish(); return true; }
        return true; // swallow everything else
    }

    @Override public boolean mouseClicked(double x, double y, int b) { return true; }

    private void finish() {
        if (finished) return;
        finished = true;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (sound != null) mc.getSoundManager().stop(sound);
        mc.execute(() -> { if (mc.currentScreen == this) mc.setScreen(null); });
    }

    @Override
    public void removed() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (sound != null) mc.getSoundManager().stop(sound);
        GLFW.glfwSetInputMode(mc.getWindow().getHandle(), GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
        super.removed();
    }
}
