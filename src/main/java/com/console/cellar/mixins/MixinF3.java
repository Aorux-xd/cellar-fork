package com.console.cellar.mixins;

import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.common.FMLCommonHandler;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value={Minecraft.class})
public abstract class MixinF3 {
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
    protected abstract void func_71383_b(int var1);

    @Shadow
    protected abstract void func_184117_aA();

    @Overwrite
    private void func_184118_az() throws IOException {
        while (Keyboard.next()) {
            boolean flag;
            int i = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
            this.func_152348_aa();
            if (this.field_71462_r != null) {
                this.field_71462_r.handleKeyboardInput();
            }
            if (flag = Keyboard.getEventKeyState()) {
                if (i == 62 && this.field_71460_t != null) {
                    this.field_71460_t.switchUseShader();
                }
                boolean flag1 = false;
                if (this.field_71462_r == null && i == 1) {
                    this.func_71385_j();
                }
                if (flag1) {
                    KeyBinding.setKeyBindState((int)i, (boolean)false);
                } else {
                    KeyBinding.setKeyBindState((int)i, (boolean)true);
                    KeyBinding.onTick((int)i);
                }
                if (this.field_71474_y.showDebugProfilerChart) {
                    if (i == 11) {
                        this.func_71383_b(0);
                    }
                    for (int j = 0; j < 9; ++j) {
                        if (i != 2 + j) continue;
                        this.func_71383_b(j + 1);
                    }
                }
            } else {
                KeyBinding.setKeyBindState((int)i, (boolean)false);
            }
            FMLCommonHandler.instance().fireKeyInput();
        }
        this.func_184117_aA();
    }
}
