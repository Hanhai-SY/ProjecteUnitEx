package net.hanhai.projecteunitex.mixin;

import moze_intel.projecte.utils.TransmutationEMCFormatter;
import net.hanhai.projecteunitex.util.FormatHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigDecimal;
import java.math.BigInteger;

@Mixin(TransmutationEMCFormatter.class)
public class TransmutationEMCFormatterMixin {
    @Inject(method = "formatEMC",at = @At("HEAD"), cancellable = true)
    private static void formatEMC(Number emc, CallbackInfoReturnable<Component> cir) {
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

        Component custom = FormatHelper.formatEMCComponent(value);
        if (custom != null) {
            cir.setReturnValue(custom);
            cir.cancel();
        }
    }
}
