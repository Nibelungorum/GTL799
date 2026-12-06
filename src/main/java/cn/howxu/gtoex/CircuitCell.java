package cn.howxu.gtoex;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class CircuitCell implements StorageCell {
    private static final Set<AEItemKey> CIRCUITS = IntStream.rangeClosed(0, IntCircuitBehaviour.CIRCUIT_MAX)
            .mapToObj(IntCircuitBehaviour::stack).map(AEItemKey::of).collect(Collectors.toUnmodifiableSet());

    static final class Handler implements ICellHandler {
        @Override
        public boolean isCell(ItemStack stack) {
            return stack.is(GtoEx.CIRCUIT_CELL.get());
        }

        @Override
        public StorageCell getCellInventory(ItemStack stack, ISaveProvider host) {
            return isCell(stack) ? new CircuitCell() : null;
        }
    }

    @Override
    public long extract(AEKey key, long amount, Actionable mode, IActionSource source) {
        return amount > 0 && CIRCUITS.contains(key) ? amount : 0;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        CIRCUITS.forEach(key -> out.add(key, Long.MAX_VALUE));
    }

    @Override public boolean supportsKeyType(AEKeyType<?> type) { return type == AEKeyType.items(); }
    @Override public int operationTime() { return 1; }
    @Override public CellState getStatus() { return CellState.TYPES_FULL; }
    @Override public double getIdleDrain() { return 0; }
    @Override public boolean canFitInsideCell() { return false; }
    @Override public Component getDescription() { return GtoEx.CIRCUIT_CELL.get().getDescription(); }
    @Override public void persist() {} // Fixed-output cell: nothing to save.
}
