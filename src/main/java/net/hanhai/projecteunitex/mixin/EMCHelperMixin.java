package net.hanhai.projecteunitex.mixin;

import moze_intel.projecte.utils.EMCHelper;
import net.hanhai.projecteunitex.util.FormatHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigDecimal;
import java.math.BigInteger;

@Mixin(EMCHelper.class)
public class EMCHelperMixin {
    @Inject(method = "formatEmc(Ljava/lang/Number;)Ljava/lang/String;",at = @At("HEAD"), cancellable = true)
    private static void formatEMC(Number emc, CallbackInfoReturnable<String> cir) {
        if (emc == null) {
            return;
        }
        BigDecimal value;
        switch (emc) {
            case Long le -> value = new BigDecimal(le);
            case BigInteger bigemc -> value = new BigDecimal(bigemc);
            case BigDecimal bigDecimal -> value = bigDecimal;
            default -> {
                return;
            }
        }

        String custom = FormatHelper.formatEMC(value);
        if (custom != null && !Screen.hasShiftDown()) {
            cir.setReturnValue(custom);
            cir.cancel();
        }
    }
}
