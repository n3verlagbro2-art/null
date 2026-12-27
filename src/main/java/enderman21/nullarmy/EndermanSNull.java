package enderman21.nullarmy;

import enderman21.nullarmy.entity.NullWarrior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(EndermanSNull.MOD_ID)
public final class EndermanSNull {
    public static final String MOD_ID = "endermans_null";

    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MOD_ID);
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<EntityType<NullWarrior>> NULL_WARRIOR = ENTITIES.register("null_warrior",
            () -> EntityType.Builder.of(NullWarrior::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F).clientTrackingRange(10).build(MOD_ID + ":null_warrior"));
    public static final RegistryObject<Item> TOTEM = ITEMS.register("totem",
            () -> new NullTotemItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public EndermanSNull() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        NullNetwork.register();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        bus.addListener((EntityAttributeCreationEvent e) ->
                e.put(NULL_WARRIOR.get(), NullWarrior.createAttributes().build()));
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.COMBAT) e.accept(TOTEM);
        });
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> NullCommands.register(e.getDispatcher()));
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
