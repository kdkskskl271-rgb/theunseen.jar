package com.unseen;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(TheUnseen.ID)
public class TheUnseen {
    public static final String ID = "unseen";
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ID);

    public static final RegistryObject<Item>
            CAMERA = ITEMS.register("vhs_camera", () -> new CameraItem(new Item.Properties().durability(300))),
            BLANK = ITEMS.register("blank_tape", () -> new Item(new Item.Properties().stacksTo(16))),
            TAPE = ITEMS.register("vhs_tape", () -> new Items.Tape(new Item.Properties().stacksTo(1))),
            BATTERY = ITEMS.register("battery", () -> new Items.Battery(new Item.Properties().stacksTo(16))),
            NOTE = ITEMS.register("note", () -> new Items.Note(new Item.Properties().stacksTo(1))),
            RECORDER = ITEMS.register("audio_recorder", () -> new Items.Player(new Item.Properties().stacksTo(1), "whisper")),
            MYSTERY = ITEMS.register("mystery_tape", () -> new Items.Player(new Item.Properties().stacksTo(1), "radio"));

    public static final RegistryObject<Block> SYMBOL = BLOCKS.register("symbol",
            () -> new CarpetBlock(BlockBehaviour.Properties.of().noCollission().instabreak()));
    public static final RegistryObject<Feature<?>> RELIC = FEATURES.register("relic", RelicFeature::new);

    public static final RegistryObject<SoundEvent>
            STATIC = sound("static"), WHISPER = sound("whisper"), STEP = sound("step"), RADIO = sound("radio"),
            CAM_START = sound("cam_start"), CAM_STOP = sound("cam_stop"), DRONE = sound("drone"), CALL = sound("call");

    private static RegistryObject<SoundEvent> sound(String n) {
        return SOUNDS.register(n, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, n)));
    }

    public static final ForgeConfigSpec CONFIG;
    public static final ForgeConfigSpec.DoubleValue INTENSITY, FREQUENCY, VHS_STRENGTH, VOLUME, VISUAL;
    public static final ForgeConfigSpec.IntValue QUALITY;
    public static final ForgeConfigSpec.BooleanValue WORLD_EVENTS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        INTENSITY = b.defineInRange("intensity", 1.0, 0.0, 2.0);
        FREQUENCY = b.defineInRange("eventFrequency", 1.0, 0.5, 4.0);
        VHS_STRENGTH = b.defineInRange("vhsStrength", 1.0, 0.0, 2.0);
        VOLUME = b.defineInRange("soundVolume", 0.7, 0.0, 1.0);
        VISUAL = b.defineInRange("visualEffects", 1.0, 0.0, 2.0);
        QUALITY = b.defineInRange("cameraQuality", 1, 0, 2);
        WORLD_EVENTS = b.define("worldEvents", true);
        CONFIG = b.build();
    }

    public TheUnseen() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        FEATURES.register(bus);
        Net.register();
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                e.accept(CAMERA); e.accept(BLANK); e.accept(BATTERY);
                e.accept(NOTE); e.accept(RECORDER); e.accept(MYSTERY);
            }
        });
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CONFIG);
    }
}
