package com.console.cellar.mixins;

import com.console.cellar.utils.CutsceneHudGuardState;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"mchorse.mappet.api.scripts.code.entities.ScriptPlayer"}, remap=false)
public abstract class MixinScriptPlayerCutsceneTracker {
    @Shadow
    public abstract EntityPlayerMP getMinecraftPlayer();

    @Inject(method="playCutScene(Ljava/lang/String;)V", at=@At("HEAD"))
    private void cellar$trackCutsceneStart(String name, CallbackInfo ci) {
        CutsceneHudGuardState.recordStart(name, this.getMinecraftPlayer());
    }
}
