package com.console.cellar.mixins;

import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Minecraft.class})
public abstract class MixinMinecraft {
    @Shadow
    private PlayerControllerMP field_71442_b;
    @Shadow
    private long field_83002_am;
    @Shadow
    private boolean field_184129_aV;
    @Shadow
    @Nullable
    public GuiScreen field_71462_r;
    @Shadow
    public EntityRenderer field_71460_t;
    @Shadow
    public GameSettings field_71474_y;

    @Shadow
    public abstract void func_152348_aa();

    @Shadow
    public abstract void func_71385_j();

    @Shadow
    protected abstract boolean func_184122_c(int var1);

    @Shadow
    protected abstract void func_71383_b(int var1);

    @Inject(method={"clickMouse"}, at={@At(value="HEAD")}, cancellable=true)
    private void clickMouse(CallbackInfo ci) {
        if (this.field_71442_b != null) {
            if (this.field_71442_b.isInCreativeMode() || this.field_71442_b.isSpectator()) {
                return;
            }
            ci.cancel();
        }
    }

    @Inject(method={"processKeyBinds"}, at={@At(value="HEAD")}, cancellable=true)
    private void processKeyBinds(CallbackInfo ci) {
        if (Minecraft.getMinecraft().player.isCreative() || Minecraft.getMinecraft().player.isSpectator()) {
            return;
        }
        Minecraft mc = (Minecraft)(Object)this;
        if (mc.gameSettings.keyBindTogglePerspective.isPressed()) {
            mc.gameSettings.thirdPersonView = 0;
            ci.cancel();
        }
    }

    @Inject(method={"rightClickMouse"}, at={@At(value="HEAD")}, cancellable=true)
    private void rightClickMouse(CallbackInfo ci) {
        if (this.field_71442_b != null) {
            if (this.field_71442_b.isInCreativeMode() || this.field_71442_b.isSpectator()) {
                return;
            }
            ci.cancel();
        }
    }
}
