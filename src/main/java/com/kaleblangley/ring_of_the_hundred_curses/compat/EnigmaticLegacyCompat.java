package com.kaleblangley.ring_of_the_hundred_curses.compat;

import com.kaleblangley.ring_of_the_hundred_curses.config.ModConfig;
import com.kaleblangley.ring_of_the_hundred_curses.config.ModConfigManager;
import com.kaleblangley.ring_of_the_hundred_curses.util.RingUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

/**
 * 与神秘遗物（Enigmatic Legacy）的千咒卷轴联动。
 * <p>
 * 千咒卷轴（{@code enigmaticlegacy:cursed_scroll}）的加成倍率来自
 * {@code SuperpositionHandler#getCurseAmount(Player)}：它只会统计玩家全身装备上的诅咒附魔，
 * 并为七咒之戒固定加 7 层。这里把百咒之戒上“已启用的诅咒”也算作诅咒层数，
 * 并让百咒之戒的佩戴者满足卷轴“只有承受七咒之人才能使用”的门槛。
 * <p>
 * 该类不引用神秘遗物的任何类型，因此本模组可以在未安装神秘遗物时正常加载。
 */
public final class EnigmaticLegacyCompat {
    public static final String MOD_ID = "enigmaticlegacy";
    private static final String COMPAT_SWITCH = "enableEnigmaticLegacyCompat";
    private static final ResourceLocation CURSED_SCROLL_ID = new ResourceLocation(MOD_ID, "cursed_scroll");

    /**
     * 所有形如 {@code enableXxx} 的诅咒开关，一个开关代表一层诅咒。
     */
    private static final Field[] CURSE_SWITCHES = collectCurseSwitches();

    private EnigmaticLegacyCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded(MOD_ID);
    }

    /**
     * 联动开关是否开启。
     */
    public static boolean isEnabled() {
        if (!isLoaded()) return false;
        ModConfig config = ModConfigManager.getConfig();
        return config != null && config.enableEnigmaticLegacyCompat;
    }

    /**
     * 百咒之戒的佩戴者能否装备千咒卷轴。
     */
    public static boolean allowsScrollEquip(Player player) {
        if (player == null || !isEnabled()) return false;
        return RingUtil.isEquipRing(player) && enabledCurseCount() > 0;
    }

    /**
     * 千咒卷轴额外获得的诅咒层数：只有同时佩戴百咒之戒与千咒卷轴时才生效。
     * 数值等于当前已启用的诅咒数量，关掉某个诅咒就会少一层。
     */
    public static int scrollCurseBonus(Player player) {
        if (player == null || !isEnabled()) return 0;
        if (!RingUtil.isEquipRing(player)) return 0;
        if (!hasScrollEquipped(player)) return 0;
        return enabledCurseCount();
    }

    public static boolean hasScrollEquipped(Player player) {
        Item scroll = scrollItem();
        if (scroll == null) return false;
        return CuriosApi.getCuriosInventory(player)
                .resolve()
                .map(handler -> handler.isEquipped(scroll))
                .orElse(false);
    }

    /**
     * 统计配置中处于开启状态的诅咒数量。
     */
    public static int enabledCurseCount() {
        ModConfig config = ModConfigManager.getConfig();
        if (config == null) return 0;

        int count = 0;
        for (Field field : CURSE_SWITCHES) {
            try {
                if (field.getBoolean(config)) count++;
            } catch (IllegalAccessException ignored) {
                // 字段不可读时跳过，不影响其它诅咒计数
            }
        }
        return count;
    }

    private static Item scrollItem() {
        Item item = BuiltInRegistries.ITEM.get(CURSED_SCROLL_ID);
        return item == null || item == Items.AIR ? null : item;
    }

    private static Field[] collectCurseSwitches() {
        List<Field> fields = new ArrayList<>();
        for (Field field : ModConfig.class.getDeclaredFields()) {
            if (field.getType() != boolean.class) continue;
            if (!Modifier.isPublic(field.getModifiers())) continue;
            if (!field.getName().startsWith("enable")) continue;
            if (field.getName().equals(COMPAT_SWITCH)) continue;
            field.setAccessible(true);
            fields.add(field);
        }
        return fields.toArray(new Field[0]);
    }
}
