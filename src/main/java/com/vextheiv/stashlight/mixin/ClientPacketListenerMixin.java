package com.vextheiv.stashlight.mixin;

import com.vextheiv.stashlight.Stashlight;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetContentPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {
    @Inject(method = "handleContainerContent", at = @At("TAIL"))
    private void stashlight$contents(ClientboundContainerSetContentPacket packet, CallbackInfo ci) {
        Stashlight.INSTANCE.onContents(packet.getContainerId());
    }
}
