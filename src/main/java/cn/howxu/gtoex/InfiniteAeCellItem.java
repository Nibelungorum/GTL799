package cn.howxu.gtoex;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

public final class InfiniteAeCellItem extends Item implements ICellHandler {
    private final boolean basicFluids;

    public InfiniteAeCellItem(Properties properties) {
        this(properties, false);
    }

    private InfiniteAeCellItem(Properties properties, boolean basicFluids) {
        super(properties.stacksTo(1));
        this.basicFluids = basicFluids;
    }

    public static InfiniteAeCellItem basicFluids(Properties properties) {
        return new InfiniteAeCellItem(properties, true);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        if (!basicFluids) lines.add(Component.translatable("tooltip.gtoex.infinite_ae_cell").withStyle(ChatFormatting.GREEN));
    }

    @Override
    public boolean isCell(ItemStack stack) {
        return stack.is(this);
    }

    @Override
    public @Nullable StorageCell getCellInventory(ItemStack stack, @Nullable ISaveProvider host) {
        if (!isCell(stack)) return null;
        return basicFluids ? basicFluidInventory(stack) : new Inventory(stack, AEKeyType.items(), Catalog.KEYS);
    }

    // The first mount is after item registration. All drives then share these exact, untagged keys.
    private static final class Catalog {
        static final Set<AEItemKey> KEYS = resolveCatalog(BuiltInRegistries.ITEM::getOptional);
    }

    private static final class BasicFluids {
        static final Set<AEFluidKey> KEYS = Set.of(AEFluidKey.of(Fluids.WATER), AEFluidKey.of(Fluids.LAVA));
    }

    static Inventory basicFluidInventory(ItemStack stack) {
        return new Inventory(stack, AEKeyType.fluids(), BasicFluids.KEYS);
    }

    static Set<AEItemKey> resolveCatalog(Function<ResourceLocation, Optional<Item>> lookup) {
        var keys = new HashSet<AEItemKey>();
        for (String id : List.of(
                "ae2:blank_pattern", "ae2:pattern_provider", "ae2:creative_energy_cell", "ae2:fluix_smart_cable",
                "ae2:drive", "ae2:storage_bus", "ae2:import_bus", "ae2:export_bus", "ae2:speed_card",
                "ae2:item_storage_cell_256k", "ae2:fluid_storage_cell_256k",
                "gtocore:me_extend_pattern_buffer_ultra", "expatternprovider:ex_io_port",
                "ae2lt:overloaded_frequency_card", "ae2lt:overloaded_pattern_provider",
                "ae2lt:extended_overloaded_pattern_provider", "ae2lt:overloaded_interface",
                "ae2lt:advanced_wireless_overloaded_controller", "ae2lt:overloaded_wireless_connect_tool",
                "expatternprovider:wireless_connect", "expatternprovider:wireless_hub",
                "expatternprovider:ingredient_buffer", "expatternprovider:wireless_tool",
                "extendedae_plus:wireless_transceiver", "extendedae_plus:labeled_wireless_transceiver")) {
            lookup.apply(ResourceLocation.parse(id)).ifPresent(item -> keys.add(AEItemKey.of(item)));
        }
        return Set.copyOf(keys);
    }

    record Inventory(ItemStack stack, AEKeyType<?> keyType, Set<? extends AEKey> keys) implements StorageCell {
        @Override public CellState getStatus() { return CellState.NOT_EMPTY; }
        @Override public double getIdleDrain() { return 32; }
        @Override public Component getDescription() { return stack.getHoverName(); }
        @Override public void persist() { }

        @Override public boolean supportsKeyType(AEKeyType<?> type) { return type == keyType; }
        @Override public int operationTime() { return 1; }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return amount > 0 && keys.contains(what) ? amount : 0;
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return amount > 0 && keys.contains(what) ? amount : 0;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            for (var key : keys) out.add(key, Long.MAX_VALUE);
        }
    }
}
