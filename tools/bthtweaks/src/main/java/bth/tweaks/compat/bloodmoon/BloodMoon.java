package bth.tweaks.compat.bloodmoon;

import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Blood moons at random instead of on schedule (see ServerLunarForecastMixin), and the dial that shows the chance. */
public final class BloodMoon {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "bthtweaks");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "bthtweaks");
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, "bthtweaks");

    public static final RegistryObject<Block> DIAL = BLOCKS.register("blood_moon_dial", BloodMoonDialBlock::new);
    public static final RegistryObject<Item> DIAL_ITEM = ITEMS.register("blood_moon_dial", () -> new BlockItem(DIAL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BloodMoonDialBlockEntity>> DIAL_ENTITY = ENTITIES.register("blood_moon_dial",
        DialEntityType::new);

    /** Overrides create because the factory interface BlockEntityType normally takes is private to the compiler. */
    private static final class DialEntityType extends BlockEntityType<BloodMoonDialBlockEntity> {
        private DialEntityType() {
            super(null, Set.of(DIAL.get()), null);
        }

        @Override
        public BloodMoonDialBlockEntity m_155264_(BlockPos pos, BlockState state) {
            return new BloodMoonDialBlockEntity(pos, state);
        }
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, BloodMoonConfig.SPEC, "bthtweaks-blood-moon.toml");
        if (ModList.get().isLoaded("enhancedcelestials")) {
            modBus.addListener(BloodMoon::addToCreativeTab);
        }
    }

    private static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.f_257028_) {
            event.accept(DIAL_ITEM);
        }
    }

    private BloodMoon() {}
}
