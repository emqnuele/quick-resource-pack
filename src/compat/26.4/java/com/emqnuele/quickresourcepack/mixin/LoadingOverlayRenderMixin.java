package com.emqnuele.quickresourcepack.mixin;

import com.emqnuele.quickresourcepack.compat.ScreenCompat;
import com.emqnuele.quickresourcepack.pack.SeamlessReload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayRenderMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    // progress smoothing moved to update() in 26.4, which still runs
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void qrp$renderSeamless(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!((SeamlessReload.Tracked) this).qrp$isSeamless()) {
            return;
        }
        ci.cancel();
        // gui skips the screen while any overlay is set, so draw it ourselves
        Screen screen = ScreenCompat.getScreen(this.minecraft);
        if (screen != null) {
            screen.extractRenderStateWithTooltipAndSubtitles(graphics);
            this.minecraft.gui.hud.extractDeferredSubtitles();
        }
    }
}
