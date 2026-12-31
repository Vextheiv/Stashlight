package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Stashlight;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class SessionMixin {
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void stashlight$joined(CallbackInfo ci) {
        Stashlight.INSTANCE.joined();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void stashlight$left(CallbackInfo ci) {
        Stashlight.INSTANCE.left();
    }
}
