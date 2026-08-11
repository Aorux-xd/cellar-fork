package com.console.cellar.utils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;

public class CutsceneHudGuardState {
    private static final Set<String> GUARDED_CUTSCENES = new HashSet<String>(Arrays.asList("death_front", "death_back", "arms_infected"));
    private static final Map<String, EntityPlayer> LAST_CUTSCENE_STARTER = new HashMap<String, EntityPlayer>();

    public static void recordStart(String name, EntityPlayer player) {
        if (GUARDED_CUTSCENES.contains(name)) {
            LAST_CUTSCENE_STARTER.put(name, player);
        }
    }

    public static EntityPlayer getStarter(String hudId) {
        String name = hudId.startsWith("blackOut_") ? hudId.substring("blackOut_".length()) : hudId;
        return LAST_CUTSCENE_STARTER.get(name);
    }
}
