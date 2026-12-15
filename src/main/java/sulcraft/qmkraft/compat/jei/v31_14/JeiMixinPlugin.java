package sulcraft.qmkraft.compat.jei.v31_14;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class JeiMixinPlugin implements IMixinConfigPlugin {

    private boolean enabled;

    @Override
    public void onLoad(String mixinPackage) {
        enabled = FabricLoader.getInstance()
            .getModContainer("jei")
            .map(mod -> java.util.Set.of(
                    "31.14.0.72",
                    "31.25.0.136"
                ).contains(
                    mod.getMetadata()
                        .getVersion().getFriendlyString()
                ))
            .orElse(false);

        System.out.println(
            "[QMKraft/JEI] Keyboard viewport compatibility: "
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
            "[QMKraft/JEI] Applied viewport mixin to " + target
        );
    }
}
