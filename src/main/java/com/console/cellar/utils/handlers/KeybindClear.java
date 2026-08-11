package com.console.cellar.utils.handlers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

public class KeybindClear {
    public static void keepOnlyTheseKeyBindings(List<KeyBinding> toKeep) {
        KeyBinding[] currentBindings = Minecraft.getMinecraft().gameSettings.keyBindings;
        ArrayList<KeyBinding> newList = new ArrayList<KeyBinding>();
        for (KeyBinding kb : currentBindings) {
            if (toKeep.contains(kb)) {
                newList.add(kb);
                continue;
            }
            kb.setKeyCode(0);
        }
        Minecraft.getMinecraft().gameSettings.keyBindings = newList.toArray(new KeyBinding[0]);
        HashSet<String> categories = new HashSet<String>();
        for (KeyBinding kb : newList) {
            categories.add(kb.getKeyCategory());
        }
        KeyBinding.getKeybinds().retainAll(categories);
    }
}

