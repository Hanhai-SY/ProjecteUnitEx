package net.hanhai.projecteunitex;

import com.mojang.logging.LogUtils;
import net.hanhai.projecteunitex.config.ModConfig;
import net.hanhai.projecteunitex.util.UnitResourceReloader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;


@Mod(Projecteunitex.MODID)
public class Projecteunitex {
    public static final String MODID = "projecteunitex";
    public static final Logger LOGGER = LogUtils.getLogger();
    public Projecteunitex(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, ModConfig.SPEC);
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {

        }

        @SubscribeEvent
        public static void onConfigReload(ModConfigEvent.Reloading event) {
            if (event.getConfig().getType() != net.neoforged.fml.config.ModConfig.Type.CLIENT) return;
            Minecraft.getInstance().execute(() ->
                    Minecraft.getInstance().reloadResourcePacks()
            );
        }

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event) {
            event.addPackFinders(
                    ResourceLocation.fromNamespaceAndPath(MODID, "chineseunitspack"),
                    PackType.CLIENT_RESOURCES,
                    Component.literal("ProjectE Unit EX 内置中文单位资源包"),
                    PackSource.BUILT_IN,
                    false,
                    Pack.Position.TOP
            );
        }

        @SubscribeEvent
        public static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(new UnitResourceReloader());
        }
    }
}
