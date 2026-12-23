package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.DeferredRegister;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = HoloMod.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = HoloMod.MODID, value = Dist.CLIENT)
public class HoloModClient {
    private static final DeferredRegister<MenuScreens.ScreenConstructor<?, ?>> MENU_SCREENS =
            DeferredRegister.create(ClientRegistries.MENU_SCREEN, HoloMod.MODID);

    static {
        MENU_SCREENS.<MenuScreens.ScreenConstructor<KfpGeneratorMenu, KfpGeneratorScreen>>register(
                "kfp_generator", () -> KfpGeneratorScreen::new);
    }

    public HoloModClient(ModContainer container, IEventBus modEventBus) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        MENU_SCREENS.register(modEventBus);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        HoloMod.LOGGER.info("HELLO FROM CLIENT SETUP");
        HoloMod.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }
}
