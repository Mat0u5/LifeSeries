package net.mat0u5.lifeseries.client.mixin.plugin;

import net.mat0u5.lifeseries.LifeSeries;
import net.mat0u5.lifeseries.compatibilities.CompatibilityManager;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public class ClientMixinPlugin implements IMixinConfigPlugin {

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains("compat.appleskin")) {
            boolean ret = CompatibilityManager.appleSkinLoaded();
            LifeSeries.LOGGER.info("[Life Series] Compat - Appleskin - " + ret);
            return ret;
        }
        if (mixinClassName.contains("compat.flashback")) {
            return CompatibilityManager.flashbackLoaded();
        }
        return true;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
    @Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}