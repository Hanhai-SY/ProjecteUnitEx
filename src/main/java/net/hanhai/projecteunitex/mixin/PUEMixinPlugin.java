package net.hanhai.projecteunitex.mixin;

import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class PUEMixinPlugin implements IMixinConfigPlugin {
    private static final Map<String,Boolean> mods = new HashMap<>();
    @Override
    public void onLoad(String mixinPackage) {
        var list = FMLLoader.getLoadingModList();
        if (list == null) return;
        mods.replaceAll((m, v) -> list.getModFileById(m) != null);
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.startsWith("net.hanhai.projecteunitex.mixin.projectexa")) {
            return Boolean.TRUE.equals(mods.get("projectexa"));
        }else if (mixinClassName.startsWith("net.hanhai.projecteunitex.mixin.projectex")) {
            return Boolean.TRUE.equals(mods.get("projectex"));
        }

        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {

    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {

    }

    static {
        mods.put("projectex",false);
        mods.put("projectexa",false);
    }
}
