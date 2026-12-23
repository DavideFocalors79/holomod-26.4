package com.example.examplemod;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(HoloMod.MODID)
public class HoloMod {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "holomod";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "holomod" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "holomod" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "holomod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredBlock<Block> HOLMIUM_ORE = BLOCKS.registerSimpleBlock("holmium_ore",
            properties -> properties.mapColor(MapColor.STONE).strength(3.0F, 3.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> HOLMIUM_ORE_ITEM = ITEMS.registerSimpleBlockItem("holmium_ore", HOLMIUM_ORE);
    public static final DeferredBlock<Block> DEEPSLATE_HOLMIUM_ORE = BLOCKS.registerSimpleBlock("deepslate_holmium_ore",
            properties -> properties.mapColor(MapColor.DEEPSLATE).strength(4.5F, 3.0F).requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> DEEPSLATE_HOLMIUM_ORE_ITEM =
            ITEMS.registerSimpleBlockItem("deepslate_holmium_ore", DEEPSLATE_HOLMIUM_ORE);
    public static final DeferredItem<Item> RAW_HOLMIUM = ITEMS.registerSimpleItem("raw_holmium");
    public static final DeferredItem<Item> HOLMIUM_INGOT = ITEMS.registerSimpleItem("holmium_ingot");
    public static final DeferredItem<Item> NUOSAGI =
            ITEMS.registerItem("nuosagi", properties -> new Item(properties.durability(100)));
    public static final DeferredBlock<KfpGeneratorBlock> KFP_GENERATOR =
            BLOCKS.registerBlock("kfp_generator", properties -> new KfpGeneratorBlock(
                    properties.mapColor(MapColor.METAL).strength(4.0F, 6.0F).requiresCorrectToolForDrops()));
    public static final DeferredItem<BlockItem> KFP_GENERATOR_ITEM =
            ITEMS.registerSimpleBlockItem("kfp_generator", KFP_GENERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KfpGeneratorBlockEntity>> KFP_GENERATOR_BLOCK_ENTITY =
            BLOCK_ENTITIES.register("kfp_generator", () -> new BlockEntityType<>(
                    KfpGeneratorBlockEntity::new, KFP_GENERATOR.get()));
    public static final DeferredHolder<MenuType<?>, MenuType<KfpGeneratorMenu>> KFP_GENERATOR_MENU =
            MENUS.register("kfp_generator", () -> new MenuType<>(
                    KfpGeneratorMenu::new, FeatureFlags.VANILLA_SET));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> HOLO_TAB = CREATIVE_MODE_TABS.register("holo_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.holomod")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> HOLMIUM_INGOT.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(HOLMIUM_ORE.get());
                output.accept(DEEPSLATE_HOLMIUM_ORE.get());
                output.accept(RAW_HOLMIUM.get());
                output.accept(HOLMIUM_INGOT.get());
                output.accept(NUOSAGI.get());
                output.accept(KFP_GENERATOR.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public HoloMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        BLOCK_ENTITIES.register(modEventBus);
        MENUS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        modEventBus.addListener(HoloMod::registerCapabilities);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (HoloMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Energy.BLOCK, KFP_GENERATOR_BLOCK_ENTITY.get(), (entity, side) -> entity.getEnergyHandler());
        event.registerBlockEntity(
                Capabilities.Item.BLOCK, KFP_GENERATOR_BLOCK_ENTITY.get(), (entity, side) -> entity.getItemHandler());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
