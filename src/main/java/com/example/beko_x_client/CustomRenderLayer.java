package com.example.beko_x_client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderPhase;

import java.util.HashMap;
import java.util.Map;

/**
 * Custom render layer for ESP wireframes.
 *
 * WHY THIS EXISTS
 * ---------------
 * The vanilla approach was:
 *   RenderSystem.disableDepthTest()   // called in beginFrame()
 *   vertexConsumers.getBuffer(RenderLayer.getLines())
 *   RenderSystem.enableDepthTest()    // called in endFrame()
 *
 * This does NOT work with a deferred VertexConsumerProvider because:
 *   1. RenderSystem calls take effect immediately on the OpenGL state.
 *   2. The actual glDrawArrays() happens later, when Minecraft flushes
 *      the buffer (end-of-frame), long after endFrame() has already
 *      re-enabled depth testing.
 *   3. RenderLayer.getLines().startDrawing() additionally resets
 *      glDepthFunc to GL_LEQUAL right before the draw, overriding
 *      any RenderSystem call we made earlier.
 *
 * FIX
 * ---
 * We define our own RenderLayer whose MultiPhaseParameters include
 * ALWAYS_DEPTH_TEST instead of LEQUAL_DEPTH_TEST.  When the deferred
 * buffer is flushed, startDrawing() on THIS layer sets glDepthFunc to
 * GL_ALWAYS immediately before glDrawArrays(), so every line fragment
 * passes the depth test and is visible through solid terrain.
 *
 * LINE WIDTH
 * ----------
 * The static ESP_LINES field used a hardcoded width of 2.0.
 * getEspLines(float) now creates and caches a layer per width value
 * so the config screen's line-width setting takes effect immediately.
 */
public final class CustomRenderLayer extends RenderLayer {

    // Boilerplate constructor required by RenderLayer (constructor is protected).
    private CustomRenderLayer(String name, net.minecraft.client.render.VertexFormat vertexFormat,
                              net.minecraft.client.render.VertexFormat.DrawMode drawMode,
                              int expectedBufferSize, boolean hasCrumbling, boolean translucent,
                              Runnable startAction, Runnable endAction) {
        super(name, vertexFormat, drawMode, expectedBufferSize, hasCrumbling, translucent,
              startAction, endAction);
    }

    // ── Layer cache: one entry per distinct line-width value ─────────────────
    private static final Map<Float, RenderLayer> LAYER_CACHE = new HashMap<>();

    /**
     * Returns an ESP render layer with the requested line width.
     * Results are cached so repeated calls with the same width are free.
     *
     * @param lineWidth OpenGL line width in pixels (typically 1.0–5.0).
     */
    public static RenderLayer getEspLines(float lineWidth) {
        return LAYER_CACHE.computeIfAbsent(lineWidth, w -> of(
                "beko_esp_lines_" + w,
                net.minecraft.client.render.VertexFormats.LINES,
                net.minecraft.client.render.VertexFormat.DrawMode.LINES,
                256,
                MultiPhaseParameters.builder()
                        .program(LINES_PROGRAM)
                        .lineWidth(new RenderPhase.LineWidth(java.util.OptionalDouble.of(w)))
                        .layering(VIEW_OFFSET_Z_LAYERING)
                        .transparency(TRANSLUCENT_TRANSPARENCY)
                        .target(MAIN_TARGET)
                        .writeMaskState(ALL_MASK)
                        .cull(DISABLE_CULLING)
                        .depthTest(ALWAYS_DEPTH_TEST)   // <- ESP x-ray
                        .build(false)
        ));
    }
}
