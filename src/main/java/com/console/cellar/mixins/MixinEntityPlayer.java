package com.console.cellar.mixins;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityPlayer.class})
public class MixinEntityPlayer {
    @Inject(method={"jump"}, at={@At(value="HEAD")}, cancellable=true)
    private void jump(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer)(Object)this;
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        ci.cancel();
    }
}

