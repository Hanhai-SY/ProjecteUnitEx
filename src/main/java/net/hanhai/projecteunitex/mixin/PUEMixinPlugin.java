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
    private static final String PROJECTEX_ID = "projectexpansion";
    private static final String PROJECTEXA_ID = "projectexa";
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
        if (targetClassName.startsWith("com.wjx.neoforge.projectexa")) {
            return Boolean.TRUE.equals(mods.get(PROJECTEXA_ID));
        }else if (targetClassName.startsWith("cool.furry.mc.projectexpansion")) {
            return Boolean.TRUE.equals(mods.get(PROJECTEX_ID));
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
        mods.put(PROJECTEX_ID,false);
        mods.put(PROJECTEXA_ID,false);
    }
}
