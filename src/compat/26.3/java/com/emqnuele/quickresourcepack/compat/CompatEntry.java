package com.emqnuele.quickresourcepack.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;

/** Selection list entry with one render signature for every supported game version. */
public abstract class CompatEntry<E extends CompatEntry<E>> extends ObjectSelectionList.Entry<E> {
    @Override
    public final void extractContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float a) {
        drawContent(g, mouseX, mouseY, hovered, a);
    }

    protected abstract void drawContent(GuiGraphicsExtractor g, int mouseX, int mouseY, boolean hovered, float a);
}
