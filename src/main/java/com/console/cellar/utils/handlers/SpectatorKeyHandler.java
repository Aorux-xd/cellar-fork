package com.console.cellar.utils.handlers;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(value=Side.CLIENT)
public class SpectatorKeyHandler {
    private static EntityPlayer currentTarget;
    private boolean wasSpectator = false;
    private boolean prevA = false;
    private boolean prevD = false;
    private boolean prevG = false;

    public static EntityPlayer getCurrentTarget() {
        return currentTarget;
    }

    public static boolean isCaughtSpectating(EntityPlayer player) {
        return player.isSpectator() && player.isPotionActive(MobEffects.SATURATION);
    }

    public static List<EntityPlayer> getSpectatableTargets(Minecraft mc) {
        List<EntityPlayer> targets = new ArrayList<EntityPlayer>();
        if (mc.world == null || mc.player == null) {
            return targets;
        }
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p != mc.player && !p.isSpectator()) {
                targets.add(p);
            }
        }
        return targets;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) {
            return;
        }

        boolean isSpectator = SpectatorKeyHandler.isCaughtSpectating(mc.player);
        if (isSpectator && !this.wasSpectator) {
            List<EntityPlayer> targets = SpectatorKeyHandler.getSpectatableTargets(mc);
            currentTarget = targets.isEmpty() ? null : targets.get(0);
            mc.setRenderViewEntity(currentTarget != null ? currentTarget : mc.player);
        } else if (!isSpectator && this.wasSpectator) {
            currentTarget = null;
            mc.setRenderViewEntity(mc.player);
        }
        this.wasSpectator = isSpectator;

        if (!isSpectator) {
            if (mc.gameSettings.thirdPersonView != 0) {
                mc.gameSettings.thirdPersonView = 0;
            }
            return;
        }

        List<EntityPlayer> targets = SpectatorKeyHandler.getSpectatableTargets(mc);
        if (currentTarget != null && !targets.contains(currentTarget)) {
            currentTarget = targets.isEmpty() ? null : targets.get(0);
            mc.setRenderViewEntity(currentTarget != null ? currentTarget : mc.player);
        }

        boolean aDown = Keyboard.isKeyDown(mc.gameSettings.keyBindLeft.getKeyCode());
        boolean dDown = Keyboard.isKeyDown(mc.gameSettings.keyBindRight.getKeyCode());
        boolean gDown = Keyboard.isKeyDown(Keyboard.KEY_G);

        if (!targets.isEmpty()) {
            if (aDown && !this.prevA) {
                this.cycleTarget(mc, targets, -1);
            } else if (dDown && !this.prevD) {
                this.cycleTarget(mc, targets, 1);
            }
        }
        if (gDown && !this.prevG) {
            mc.gameSettings.thirdPersonView = mc.gameSettings.thirdPersonView == 0 ? 1 : 0;
        }

        this.prevA = aDown;
        this.prevD = dDown;
        this.prevG = gDown;
    }

    private void cycleTarget(Minecraft mc, List<EntityPlayer> targets, int direction) {
        int index = currentTarget == null ? 0 : targets.indexOf(currentTarget);
        index = (index + direction + targets.size()) % targets.size();
        currentTarget = targets.get(index);
        mc.setRenderViewEntity(currentTarget);
    }
}
