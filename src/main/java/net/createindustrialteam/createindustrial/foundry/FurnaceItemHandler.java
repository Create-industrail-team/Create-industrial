package net.createindustrialteam.createindustrial.foundry;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** Shared bidirectional item automation through ANY exposed casing or hatch face.
 * Slots: 0 ore, 1 fuel, 2 flux, 3 finished ingot. Only the output can be extracted.
 */
public final class FurnaceItemHandler implements IItemHandler {
    private final BlastFurnaceBlockEntity machine;
    FurnaceItemHandler(BlastFurnaceBlockEntity machine) { this.machine = machine; }

    @Override public int getSlots() { return 4; }
    private int slotId(int slot) {
        return switch (slot) {
            case 0 -> BlastFurnaceBlockEntity.INPUT;
            case 1 -> BlastFurnaceBlockEntity.FUEL;
            case 2 -> BlastFurnaceBlockEntity.FLUX;
            case 3 -> BlastFurnaceBlockEntity.OUTPUT;
            default -> -1;
        };
    }
    @Override public ItemStack getStackInSlot(int slot) {
        int id = slotId(slot);
        if (id < 0 || !machine.automationAvailable()) return ItemStack.EMPTY;
        ItemStack stored = machine.getItem(id);
        if (!stored.isEmpty()) return stored.copy();
        // Expose one virtual castable ingot. A simulated pull does not melt anything.
        return slot == 3 && machine.canCastNow() ? new ItemStack(machine.metal().castItem()) : ItemStack.EMPTY;
    }
    @Override public ItemStack insertItem(int slot, ItemStack incoming, boolean simulate) {
        int id = slotId(slot);
        if (id < 0 || slot == 3 || incoming.isEmpty() || !machine.automationAvailable()
                || !machine.canPlaceItem(id, incoming)) return incoming;
        ItemStack current = machine.getItem(id);
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, incoming)) return incoming;
        int capacity = Math.min(machine.getMaxStackSize(), incoming.getMaxStackSize());
        int transfer = FurnaceTransferRules.accepted(current.getCount(),incoming.getCount(),capacity,true);
        if (transfer <= 0) return incoming;
        if (!simulate) {
            if (!machine.automationCanWrite()) return incoming;
            ItemStack updated = current.isEmpty() ? incoming.copyWithCount(transfer) : current.copy();
            if (!current.isEmpty()) updated.grow(transfer);
            machine.setItem(id, updated);
        }
        ItemStack remainder = incoming.copy();
        remainder.shrink(transfer);
        return remainder;
    }
    @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot != 3 || !machine.automationAvailable()) return ItemStack.EMPTY;
        ItemStack offered = getStackInSlot(3);
        if (offered.isEmpty()) return ItemStack.EMPTY;
        int transfer = FurnaceTransferRules.extracted(offered.getCount(),amount);
        if (transfer == 0) return ItemStack.EMPTY;
        if (simulate) return offered.copyWithCount(transfer);
        if (!machine.automationCanWrite()) return ItemStack.EMPTY;
        if (machine.getItem(BlastFurnaceBlockEntity.OUTPUT).isEmpty() && !machine.castIngot()) return ItemStack.EMPTY;
        return machine.removeItem(BlastFurnaceBlockEntity.OUTPUT, transfer);
    }
    @Override public int getSlotLimit(int slot) { return slotId(slot) >= 0 ? 64 : 0; }
    @Override public boolean isItemValid(int slot, ItemStack stack) {
        int id = slotId(slot);
        return id >= 0 && slot != 3 && machine.automationAvailable() && machine.canPlaceItem(id, stack);
    }
}
