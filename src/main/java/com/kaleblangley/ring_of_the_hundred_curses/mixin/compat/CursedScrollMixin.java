package com.kaleblangley.ring_of_the_hundred_curses.mixin.compat;

import com.kaleblangley.ring_of_the_hundred_curses.compat.EnigmaticLegacyCompat;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 让佩戴百咒之戒的玩家也能装备千咒卷轴。
 * <p>
 * 目标类：{@code com.aizistral.enigmaticlegacy.items.CursedScroll}
 * <br>
 * 原版 {@code canEquip} 要求玩家戴着七咒之戒（{@code SuperpositionHandler#isTheCursedOne}），
 * 这里只在“戴着百咒之戒且未重复装备”时补一个 true。
 */
@Pseudo
@Mixin(targets = "com.aizistral.enigmaticlegacy.items.CursedScroll", remap = false)
public abstract class CursedScrollMixin {

    @Inject(method = "canEquip", at = @At("RETURN"), cancellable = true)
    private void ringOfTheHundredCurses$allowEquipWithHundredCursesRing(SlotContext context, ItemStack stack,
                                                                        CallbackInfoReturnable<Boolean> cir) {
        if (Boolean.TRUE.equals(cir.getReturnValue())) return;
        if (!(context.entity() instanceof Player player)) return;
        if (!EnigmaticLegacyCompat.allowsScrollEquip(player)) return;
        if (EnigmaticLegacyCompat.hasScrollEquipped(player)) return;
        cir.setReturnValue(true);
    }
}
