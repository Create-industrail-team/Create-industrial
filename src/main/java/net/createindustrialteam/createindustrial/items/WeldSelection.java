package net.createindustrialteam.createindustrial.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;

/**
 * Transient, per-tool first corner. The authoritative start is written by the
 * server and synced with the ItemStack data components. Older incomplete
 * selections are intentionally ignored, and unrelated custom data is kept.
 */
public final class WeldSelection {
    private static final String START = "CIWelderStart";
    private static final String DIMENSION = "CIWelderDimension";
    private static final String CREATED_AT = "CIWelderStartTick";

    private WeldSelection() {}

    public static BlockPos first(ItemStack stack, String dimension, long now) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.contains(START, Tag.TAG_LONG)
                || !tag.contains(CREATED_AT, Tag.TAG_LONG)
                || !dimension.equals(tag.getString(DIMENSION))
                || !SelectionPolicy.isFresh(tag.getLong(CREATED_AT), now)) {
            return null;
        }
        return BlockPos.of(tag.getLong(START));
    }

    public static void begin(ItemStack stack, BlockPos pos, String dimension, long now) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putLong(START, pos.asLong());
        tag.putLong(CREATED_AT, now);
        tag.putString(DIMENSION, dimension);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static void clear(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!tag.contains(START) && !tag.contains(DIMENSION) && !tag.contains(CREATED_AT)) return;
        tag.remove(START);
        tag.remove(DIMENSION);
        tag.remove(CREATED_AT);
        if (tag.isEmpty()) stack.remove(DataComponents.CUSTOM_DATA);
        else stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static boolean valid(BlockPos from, BlockPos to, int maxAxisSpan, int maxDistance) {
        if (from == null || to == null) return false;
        return SelectionPolicy.withinBounds(Math.abs(from.getX() - to.getX()),
                Math.abs(from.getY() - to.getY()), Math.abs(from.getZ() - to.getZ()),
                maxAxisSpan, maxDistance);
    }

    /** Inclusive box, normalized regardless of the two selected corner orders. */
    public static AABB bounds(BlockPos first, BlockPos second) {
        return new AABB(Math.min(first.getX(), second.getX()),
                Math.min(first.getY(), second.getY()),
                Math.min(first.getZ(), second.getZ()),
                Math.max(first.getX(), second.getX()) + 1,
                Math.max(first.getY(), second.getY()) + 1,
                Math.max(first.getZ(), second.getZ()) + 1);
    }
}
