package com.emqnuele.quickresourcepack.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

/** Container list entry with one render signature for every supported game version. */
public abstract class CompatContainerEntry<E extends CompatContainerEntry<E>> extends ContainerObjectSelectionList.Entry<E> {
    @Override
    public final void extractContent(GuiGraphicsExtractor g, boolean hovered) {
        drawContent(g, g.mouseX(), g.mouseY(), hovered, g.partialTicks());
    }

    protected abstract void drawContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float a);
}
