package sulcraft.qmkraft.compat.steamify.v1_4_1;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class SteamifyMixinPlugin implements IMixinConfigPlugin {

    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage) {
        enabled = FabricLoader.getInstance()
            .getModContainer("steamify")
            .map(mod -> java.util.Set.of(
                    "1.4.1"
                ).contains(
                    mod.getMetadata()
                        .getVersion().getFriendlyString()
                ))
            .orElse(false);

        System.out.println(
            "[QMKraft/Steamify] Controller activity compatibility: "
                + enabled
        );
    }

    @Override
    public boolean shouldApplyMixin(String target, String mixin) {
        return enabled;
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public void acceptTargets(Set<String> mine, Set<String> others) {}

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(
        String target, ClassNode node,
        String mixin, IMixinInfo info
    ) {}

    @Override
    public void postApply(
        String target, ClassNode node,
        String mixin, IMixinInfo info
    ) {
        System.out.println(
            "[QMKraft/Steamify] Applied activity mixin to " + target
        );
    }
}
