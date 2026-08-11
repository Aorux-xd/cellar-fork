package com.console.cellar;

import java.util.Collections;
import java.util.List;
import zone.rong.mixinbooter.ILateMixinLoader;

public class LateMixinLoader
implements ILateMixinLoader {
    public List<String> getMixinConfigs() {
        return Collections.singletonList("mixins.cellar.late.json");
    }

    public boolean shouldMixinConfigQueue(String mixinConfig) {
        return true;
    }
}

