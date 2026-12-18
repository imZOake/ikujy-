package com.blueanim.client;

import com.blueanim.core.Blend;
import com.blueanim.core.FrameScene;
import com.blueanim.core.Layer;
import com.blueanim.core.Mesh;
import com.blueanim.core.Overlay;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.VertexSorter;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Draws a {@link FrameScene} with the vanilla position/colour shaders. The scene is drawn in its own projection
 * (own camera), so the world camera, FOV and player view are never touched.
 */
public final class GlRenderer {
    private GlRenderer() {}

    public static void draw(FrameScene fs, Identifier skin) {
        // save state we change
        Matrix4f oldProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorter oldSorter = RenderSystem.getVertexSorting();
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        RenderSystem.applyModelViewMatrix();

        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

        // 1) 2D underlay (sky)
        RenderSystem.disableDepthTest();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0f, 1f, 1f, 0f, -1f, 1f), VertexSorter.BY_Z);
        drawOverlay(fs.under, skin);

        // 2) 3D world
        if (fs.has3D) {
            RenderSystem.setProjectionMatrix(new Matrix4f().set(fs.projView.m), VertexSorter.BY_DISTANCE);
            RenderSystem.clear(GL11.GL_DEPTH_BUFFER_BIT, MinecraftClient.IS_SYSTEM_MAC);
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            for (Layer l : Layer.values()) drawLayer(fs.world.buf(l), l, skin);
            RenderSystem.depthMask(true);
            RenderSystem.disableDepthTest();
        }

        // 3) 2D overlay (flashes, invert, vignette, portrait handled by caller afterwards)
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0f, 1f, 1f, 0f, -1f, 1f), VertexSorter.BY_Z);
        drawOverlay(fs.over, skin);

        // restore
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.enableCull();
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(oldProj, oldSorter);
    }

    /** Draws only an overlay (used for the caption portrait) in normalised 0..1 coordinates. */
    public static void drawOverlayOnly(Overlay o, Identifier skin) {
        Matrix4f oldProj = new Matrix4f(RenderSystem.getProjectionMatrix());
        VertexSorter oldSorter = RenderSystem.getVertexSorting();
        var mv = RenderSystem.getModelViewStack();
        mv.pushMatrix();
        mv.identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0f, 1f, 1f, 0f, -1f, 1f), VertexSorter.BY_Z);
        drawOverlay(o, skin);
        mv.popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(oldProj, oldSorter);
    }

    private static void drawLayer(Mesh.Buf b, Layer l, Identifier skin) {
        if (b.n == 0) return;
        RenderSystem.depthMask(l == Layer.OPAQUE || l == Layer.SKIN);
        if (l == Layer.ADD) RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
        else RenderSystem.defaultBlendFunc();

        boolean tex = l == Layer.SKIN;
        BufferBuilder bb;
        if (tex) {
            RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
            RenderSystem.setShaderTexture(0, skin);
            bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            for (int i = 0; i < b.n; i++)
                bb.vertex(b.xyz[i * 3], b.xyz[i * 3 + 1], b.xyz[i * 3 + 2]).texture(b.uv[i * 2], b.uv[i * 2 + 1]).color(b.col[i]);
        } else {
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            for (int i = 0; i < b.n; i++)
                bb.vertex(b.xyz[i * 3], b.xyz[i * 3 + 1], b.xyz[i * 3 + 2]).color(b.col[i]);
        }
        BufferRenderer.drawWithGlobalProgram(bb.end());
    }

    private static void drawOverlay(Overlay o, Identifier skin) {
        // group consecutive quads of the same state to limit draw calls while keeping insertion order
        int i = 0, n = o.quads.size();
        while (i < n) {
            Overlay.Q first = o.quads.get(i);
            int j = i;
            while (j < n && o.quads.get(j).blend == first.blend && o.quads.get(j).skin == first.skin) j++;
            applyBlend(first.blend);
            BufferBuilder bb;
            if (first.skin) {
                RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
                RenderSystem.setShaderTexture(0, skin);
                bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
                for (int k = i; k < j; k++) {
                    Overlay.Q q = o.quads.get(k);
                    for (int v = 0; v < 4; v++) bb.vertex(q.xy[v * 2], q.xy[v * 2 + 1], 0f).texture(q.uv[v * 2], q.uv[v * 2 + 1]).color(q.col[v]);
                }
            } else {
                RenderSystem.setShader(GameRenderer::getPositionColorProgram);
                bb = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
                for (int k = i; k < j; k++) {
                    Overlay.Q q = o.quads.get(k);
                    for (int v = 0; v < 4; v++) bb.vertex(q.xy[v * 2], q.xy[v * 2 + 1], 0f).color(q.col[v]);
                }
            }
            BufferRenderer.drawWithGlobalProgram(bb.end());
            i = j;
        }
        RenderSystem.defaultBlendFunc();
    }

    private static void applyBlend(Blend b) {
        switch (b) {
            case ADDITIVE -> RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
            // premultiplied colours: result = a*(1-dst) + dst*(1-a)
            case INVERT -> RenderSystem.blendFunc(GlStateManager.SrcFactor.ONE_MINUS_DST_COLOR, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA);
            default -> RenderSystem.defaultBlendFunc();
        }
    }
}
