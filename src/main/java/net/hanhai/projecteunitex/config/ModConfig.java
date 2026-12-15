package net.hanhai.projecteunitex.config;

import net.hanhai.projecteunitex.Projecteunitex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;


@EventBusSubscriber(modid = Projecteunitex.MODID, value = Dist.CLIENT)
public class ModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.LongValue UNIT_LIMIT = BUILDER.comment("最小单位显示阈值").defineInRange("MinimumUnitDisplayThreshold", 1000000, 10, Long.MAX_VALUE);
    private static final ModConfigSpec.IntValue UNIT_SYSTEM = BUILDER.comment("单位进制").defineInRange("UnitSystem", 3, 1, 255);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static long unit_limit = 100_000_0L;
    public static int unit_system = 3;

    @SubscribeEvent
    public static void onLoad(final ModConfigEvent event) {
        unit_limit = UNIT_LIMIT.get();
        unit_system = UNIT_SYSTEM.get();
    }
}
