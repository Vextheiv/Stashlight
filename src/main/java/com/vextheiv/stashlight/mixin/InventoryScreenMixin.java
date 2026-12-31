package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void stashlight$panel(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Panel.INSTANCE.render(new Canvas(graphics), (InventoryScreen) (Object) this, mouseX, mouseY);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V", at = @At("TAIL"))
    private void stashlight$tooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Panel.INSTANCE.renderTooltip(new Canvas(graphics), (InventoryScreen) (Object) this, mouseX, mouseY);
    }
}
