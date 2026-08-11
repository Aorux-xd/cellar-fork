package neiron.worldlauncher.mixins;

import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MinecraftServer.class}, remap=false)
public class MixinMinecraftServer {
    @Inject(method={"startServer"}, at={@At(value="HEAD")})
    private void onStartServer(CallbackInfoReturnable<Boolean> cir) {
        System.out.println(">>> \u0421\u0435\u0440\u0432\u0435\u0440 \u0437\u0430\u043f\u0443\u0441\u043a\u0430\u0435\u0442\u0441\u044f");
    }
}
