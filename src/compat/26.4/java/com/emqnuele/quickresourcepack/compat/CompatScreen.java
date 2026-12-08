package com.emqnuele.quickresourcepack.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Screen base with one render signature for every supported game version. */
public abstract class CompatScreen extends Screen {
    protected CompatScreen(Component title) {
        super(title);
    }

    @Override
    public final void extractRenderState(GuiGraphicsExtractor g) {
        draw(g, g.mouseX(), g.mouseY(), g.partialTicks());
    }

    @Override
    public final void extractBackground(GuiGraphicsExtractor g) {
        drawBackground(g, g.mouseX(), g.mouseY(), g.partialTicks());
    }

    protected void draw(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractRenderState(g);
    }

    protected void drawBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float a) {
        super.extractBackground(g);
    }
}
