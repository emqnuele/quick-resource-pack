package com.emqnuele.quickresourcepack.compat;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.RenderPipelines;

import java.util.function.Consumer;

// minecraft 26.1 to 26.3: render methods take the mouse position and partial tick
public final class DrawCompat {
    public static final RenderPipeline TEXTURED = RenderPipelines.GUI_TEXTURED;

    private DrawCompat() {
    }

    public static void widget(AbstractWidget widget, GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        widget.extractRenderState(g, mouseX, mouseY, a);
    }

    public static HudElement hud(Consumer<GuiGraphicsExtractor> draw) {
        return (graphics, delta) -> draw.accept(graphics);
    }
}
