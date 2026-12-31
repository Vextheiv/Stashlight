package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.ShulkerIcon;
import com.vextheiv.stashlight.platform.Canvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SlotWidget.class, priority = 2000)
public class SlotIconMixin {
    @Shadow
    @Final
    private Slot slot;

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void stashlight$beforeSlot(CallbackInfo ci) {
        ShulkerIcon.beforeSlot();
    }

    @Inject(method = "extractWidgetRenderState", at = @At("TAIL"))
    private void stashlight$afterSlot(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        AbstractWidget widget = (AbstractWidget) (Object) this;
        ShulkerIcon.afterSlot(new Canvas(graphics), slot.getItem(), widget.getX(), widget.getY());
    }
}
