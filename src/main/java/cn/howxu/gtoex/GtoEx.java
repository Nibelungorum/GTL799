package cn.howxu.gtoex;

import appeng.api.client.StorageCellModels;
import appeng.api.storage.StorageCells;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod("gtoex")
public final class GtoEx {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "gtoex");
    static final RegistryObject<VajraWrench> WRENCH = ITEMS.register("neutronium_wrench", VajraWrench::new);
    static final RegistryObject<Item> CIRCUIT_CELL = ITEMS.register("infinite_circuit_cell",
            () -> new Item(new Item.Properties().stacksTo(1)));

    static final RegistryObject<InfiniteAeCellItem> AE_CELL = ITEMS.register("infinite_ae_cell",
            () -> new InfiniteAeCellItem(new Item.Properties()));
    static final RegistryObject<InfiniteAeCellItem> FLUID_CELL = ITEMS.register("infinite_basic_fluid_cell",
            () -> InfiniteAeCellItem.basicFluids(new Item.Properties()));

    public GtoEx(FMLJavaModLoadingContext context) {
        var bus = context.getModEventBus();
        ITEMS.register(bus);
        bus.addListener(this::setup);
        bus.addListener(this::creativeTab);
    }

    private void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            StorageCells.addCellHandler(new CircuitCell.Handler());
            var driveModel = ResourceLocation.fromNamespaceAndPath("ae2lt", "block/drive/cells/infinite_storage_cell");
            for (var cell : java.util.List.of(AE_CELL.get(), FLUID_CELL.get())) {
                StorageCells.addCellHandler(cell);
                StorageCellModels.registerModel(cell, driveModel);
            }
        });
    }

    private void creativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WRENCH.get());
            event.accept(CIRCUIT_CELL.get());
            event.accept(AE_CELL.get());
            event.accept(FLUID_CELL.get());
        }
    }
}
