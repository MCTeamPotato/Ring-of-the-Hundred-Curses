package com.kaleblangley.ring_of_the_hundred_curses.mixin.compat;

import com.kaleblangley.ring_of_the_hundred_curses.compat.EnigmaticLegacyCompat;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 把百咒之戒上已启用的诅咒计入千咒卷轴的诅咒层数。
 * <p>
 * 目标类：{@code com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler}
 * <br>
 * 目标方法：{@code getCurseAmount(Player)}，卷轴的工具提示、攻击加成、挖掘加成、生命恢复加成都由它取倍率。
 */
@Pseudo
@Mixin(targets = "com.aizistral.enigmaticlegacy.handlers.SuperpositionHandler", remap = false)
public abstract class SuperpositionHandlerMixin {

    @Inject(method = "getCurseAmount(Lnet/minecraft/world/entity/player/Player;)I", at = @At("RETURN"), cancellable = true)
    private static void ringOfTheHundredCurses$countHundredCurses(Player player, CallbackInfoReturnable<Integer> cir) {
        int bonus = EnigmaticLegacyCompat.scrollCurseBonus(player);
        if (bonus > 0) {
            cir.setReturnValue(cir.getReturnValueI() + bonus);
        }
    }
}
