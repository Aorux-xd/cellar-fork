package com.console.cellar.mixins;

import com.console.cellar.utils.CutsceneHudGuardState;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets={"mchorse.mappet.capabilities.character.Character"}, remap=false)
public abstract class MixinCharacterCutsceneHudGuard {
    @Shadow
    private EntityPlayer player;

    @Inject(method="setupHUD(Ljava/lang/String;Z)Z", at=@At("HEAD"), cancellable=true)
    private void cellar$guardCutsceneHud(String id, boolean addToDisplayedList, CallbackInfoReturnable<Boolean> cir) {
        EntityPlayer starter = CutsceneHudGuardState.getStarter(id);
        if (starter != null && starter != this.player) {
            cir.setReturnValue(false);
            cir.cancel();
        }
    }
}
