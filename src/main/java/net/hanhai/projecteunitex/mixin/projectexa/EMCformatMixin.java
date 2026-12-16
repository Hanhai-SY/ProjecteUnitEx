package net.hanhai.projecteunitex.mixin.projectexa;

import com.wjx.neoforge.projectexa.util.EMCFormat;
import net.hanhai.projecteunitex.util.FormatHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

@Pseudo
@Mixin(targets = "com.wjx.neoforge.projectexa.util.EMCFormat")
public class EMCformatMixin {
    @Inject(method = "format(Ljava/math/BigDecimal;Lcom/wjx/neoforge/projectexa/util/EMCFormat$FormatOptions;)Ljava/lang/String;",at = @At("HEAD"),require = 0, cancellable = true)
    private static void format(BigDecimal value, EMCFormat.FormatOptions options, CallbackInfoReturnable<String> cir) {
        if (options.shouldFormat()) {
            cir.setReturnValue(FormatHelper.formatEMC(value));
        }else {
            cir.setReturnValue(NumberFormat.getNumberInstance(Locale.US).format(value));
        }
        cir.cancel();
    }
}
