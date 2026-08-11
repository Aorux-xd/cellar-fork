package com.console.cellar.mixins;

import mchorse.blockbuster.recording.scene.Scene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets={"mchorse.mappet.network.common.scripts.PacketCutscene$ClientHandler"}, remap=false)
public abstract class MixinPacketCutsceneClientHandler {
    @Redirect(method="run(Lnet/minecraft/client/entity/EntityPlayerSP;Lmchorse/mappet/network/common/scripts/PacketCutscene;)V", at=@At(value="INVOKE", target="Lmchorse/blockbuster/recording/scene/Scene;startPlayback(I)V"))
    private void cellar$safeStartPlayback(Scene scene, int tick) {
        if (scene != null) {
            scene.startPlayback(tick);
        }
    }
}
