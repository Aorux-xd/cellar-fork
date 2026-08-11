package neiron.worldlauncher;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import zone.rong.mixinbooter.IEarlyMixinLoader;

public class EarlyMixinLoader
implements IEarlyMixinLoader {
    public List<String> getMixinConfigs() {
        List<String> list = Stream.of("mixins/mixins.early.client.json").collect(Collectors.toList());
        return list;
    }
}

