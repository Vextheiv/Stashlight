package com.vextheiv.stashlight.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.vextheiv.stashlight.Stashlight;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
    @Inject(method = "keyPress", at = @At("HEAD"))
    private void stashlight$pressed(long window, int action, KeyEvent event, CallbackInfo ci) {
        if (action == InputConstants.PRESS) Stashlight.INSTANCE.keyPressed(InputConstants.getKey(event));
    }
}
