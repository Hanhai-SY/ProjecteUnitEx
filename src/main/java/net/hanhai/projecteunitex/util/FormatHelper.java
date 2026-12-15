package net.hanhai.projecteunitex.util;

import net.hanhai.projecteunitex.config.ModConfig;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;

public class FormatHelper {
    public static Map<Integer, String> UNIT_CACHE = Map.of();
    public static int getUnitLevel(BigDecimal value) {
        int exponent = getPow(value);
        if (exponent < ModConfig.unit_system) return 0;
        return exponent / ModConfig.unit_system;
    }

    public static String getFloatPart(BigDecimal value,int intlenght) {
        BigDecimal floatPart = value.round(new MathContext(Math.min(intlenght + 2,value.precision())));
        int shift = floatPart.precision() - floatPart.scale() - intlenght;
        if (shift > 0) {
            floatPart = floatPart.movePointLeft(shift);
        }
        return String.format(Locale.US, "%.2f", floatPart.doubleValue());
    }

    public static int getPow(BigDecimal value) {
        int p = value.precision() - value.scale() - 1;
        return Math.max(0, p);
    }

    public static String getUnit(BigDecimal emc) {
        int level = getUnitLevel(emc);
        if (UNIT_CACHE.containsKey(level)) return UNIT_CACHE.get(level);
        return null;
    }

    public static String formatEMC(BigDecimal emc) {
        if (emc.compareTo(BigDecimal.valueOf(ModConfig.unit_limit)) < 0) {
            return NumberFormat.getNumberInstance(Locale.US).format(emc);
        }
        int level = getUnitLevel(emc);
        int pow = getPow(emc);
        String unit = getUnit(emc);
        if (unit == null) {
            return Component.translatable("format.emc.bigunit",getFloatPart(emc,1),pow).getString();
        }
        return getFloatPart(emc,Math.min(ModConfig.unit_system,pow + 1 - level * ModConfig.unit_system)) + " " + unit;
    }

    public static Component formatEMCComponent(BigDecimal emc) {
        if (emc.compareTo(BigDecimal.valueOf(ModConfig.unit_limit)) < 0) {
            return Component.literal(NumberFormat.getNumberInstance(Locale.US).format(emc));
        }
        int level = getUnitLevel(emc);
        int pow = getPow(emc);
        String unit = getUnit(emc);
        if (unit == null) {
            return Component.translatable("format.emc.bigunit",getFloatPart(emc,1),pow);
        }
        return Component.literal(getFloatPart(emc,Math.min(ModConfig.unit_system,pow + 1 - level * ModConfig.unit_system)) + " " + unit);
    }
}
