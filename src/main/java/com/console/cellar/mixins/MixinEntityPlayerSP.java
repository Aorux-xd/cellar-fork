package com.console.cellar.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EntityPlayerSP.class})
public class MixinEntityPlayerSP {
    @Shadow
    private int field_71156_d;

    @Inject(method={"onLivingUpdate"}, at={@At(value="HEAD")})
    private void onLivingUpdate(CallbackInfo ci) {
        this.field_71156_d = 0;
        EntityPlayerSP entityPlayerSP = (EntityPlayerSP)(Object)this;
        if (!Minecraft.getMinecraft().gameSettings.keyBindSprint.isKeyDown() && entityPlayerSP.isSprinting()) {
            entityPlayerSP.setSprinting(false);
        }
    }
}
