package com.console.cellar.mixins;

import mchorse.blockbuster.recording.scene.Scene;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets={"mchorse.blockbuster.recording.scene.SceneLocation"}, remap=false)
public abstract class MixinSceneLocation {
    @Redirect(method="<init>(Lmchorse/blockbuster/recording/scene/Scene;)V", at=@At(value="INVOKE", target="Lmchorse/blockbuster/recording/scene/Scene;getId()Ljava/lang/String;"))
    private String cellar$safeGetId(Scene scene) {
        return scene == null ? null : scene.getId();
    }
}
