package com.emqnuele.quickresourcepack.mixin;

import com.emqnuele.quickresourcepack.compat.ScreenCompat;
import com.emqnuele.quickresourcepack.pack.SeamlessReload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.packs.resources.ReloadInstance;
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
    @Shadow
    @Final
    private ReloadInstance reload;
    @Shadow
    private float currentProgress;

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void qrp$renderSeamless(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (!((SeamlessReload.Tracked) this).qrp$isSeamless()) {
            return;
        }
        ci.cancel();
        // the progress bar smoothing lives in this method up to 26.3
        this.currentProgress = Math.clamp(this.currentProgress * 0.95F + this.reload.getActualProgress() * 0.05F, 0.0F, 1.0F);
        // gui skips the screen while any overlay is set, so draw it ourselves
        Screen screen = ScreenCompat.getScreen(this.minecraft);
        if (screen != null) {
            screen.extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, a);
        }
    }
}
