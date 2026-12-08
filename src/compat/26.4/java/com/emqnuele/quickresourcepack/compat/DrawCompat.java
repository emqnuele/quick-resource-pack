package com.emqnuele.quickresourcepack.compat;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;

import java.util.function.Consumer;

// minecraft 26.4: the extractor carries the mouse position and partial tick
public final class DrawCompat {
    public static final GuiPipeline TEXTURED = GuiPipeline.TEXTURED;

    private DrawCompat() {
    }

    public static void widget(AbstractWidget widget, GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        widget.extractRenderState(g);
    }

    public static HudElement hud(Consumer<GuiGraphicsExtractor> draw) {
        return draw::accept;
    }
}
