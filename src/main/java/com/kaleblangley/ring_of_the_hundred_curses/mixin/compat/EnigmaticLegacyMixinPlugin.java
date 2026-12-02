package com.kaleblangley.ring_of_the_hundred_curses.mixin.compat;

import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * 只有在安装了神秘遗物（enigmaticlegacy）时才应用兼容 mixin，
 * 避免没装联动模组时因目标类缺失而报错。
 */
public class EnigmaticLegacyMixinPlugin implements IMixinConfigPlugin {
    private static final String MOD_ID = "enigmaticlegacy";

    private Boolean loaded;

    private boolean isEnigmaticLegacyLoaded() {
        if (loaded == null) {
            LoadingModList modList = LoadingModList.get();
            loaded = modList != null && modList.getModFileById(MOD_ID) != null;
        }
        return loaded;
    }

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return isEnigmaticLegacyLoaded();
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
