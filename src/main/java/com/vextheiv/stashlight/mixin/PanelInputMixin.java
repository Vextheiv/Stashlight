package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Panel;
import com.vextheiv.stashlight.platform.Click;
import com.vextheiv.stashlight.platform.Key;
import com.vextheiv.stashlight.platform.Typed;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRecipeBookScreen.class)
public class PanelInputMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void stashlight$clicked(MouseButtonEvent event, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.mouseClicked(new Click(event, doubled))) cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void stashlight$pressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.keyPressed(new Key(event))) cir.setReturnValue(true);
    }

    @Inject(method = "charTyped", at = @At("HEAD"), cancellable = true)
    private void stashlight$typed(CharacterEvent event, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof InventoryScreen && Panel.INSTANCE.charTyped(new Typed(event))) cir.setReturnValue(true);
    }
}
