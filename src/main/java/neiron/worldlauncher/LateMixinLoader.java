package neiron.worldlauncher;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import zone.rong.mixinbooter.ILateMixinLoader;

public class LateMixinLoader
implements ILateMixinLoader {
    public List<String> getMixinConfigs() {
        List<String> list = Stream.of("mixins/mixins.late.worldlauncher.json").collect(Collectors.toList());
        return list;
    }
}

