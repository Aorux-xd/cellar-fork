package neiron.worldlauncher.event;

import neiron.worldlauncher.WorldLauncher;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EventHandler {
    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public final void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (!((Boolean)WorldLauncher.hidespectators.get()).booleanValue()) {
            return;
        }
        if (!event.getEntityPlayer().isSpectator()) {
            return;
        }
        if (event.isCancelable()) {
            event.setCanceled(true);
        }
    }
}

