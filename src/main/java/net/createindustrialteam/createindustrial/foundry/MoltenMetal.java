package net.createindustrialteam.createindustrial.foundry;

import com.simibubi.create.AllItems;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import java.util.function.Supplier;
import net.createindustrialteam.createindustrial.CIItems;

/** Single-metal melt tank type. Expand here without changing the Welder or GUI. */
public enum MoltenMetal implements StringRepresentable {
    NONE("none", () -> Items.AIR, 0, 0),
    IMPURE_SILICON("impure_silicon", CIItems.IMPURE_SILICON_DUST, 1414, 0xD6A66A),
    IRON("iron", () -> Items.IRON_INGOT, 1538, 0xD6A66A),
    ALUMINA("aluminium", CIItems.ALUMINA_DUST, 1220, 0xD6A66A),
    COPPER("copper", () -> Items.COPPER_INGOT, 1085, 0xE57948),
    GOLD("gold", () -> Items.GOLD_INGOT, 1064, 0xF8CE56),
    ZINC("zinc", AllItems.ZINC_INGOT, 420, 0xE5D5AD),
    STEEL("steel", CIItems.STEEL_INGOT, 1450, 0xF5B578);

    private final String id;
    private final Supplier<Item> castItem;
    private final int meltingPoint;
    private final int color;

    MoltenMetal(String id, Supplier<Item> castItem, int meltingPoint, int color) {
        this.id = id;
        this.castItem = castItem;
        this.meltingPoint = meltingPoint;
        this.color = color;
    }

    @Override public String getSerializedName() { return id; }
    public Item castItem() { return castItem.get(); }
    public int meltingPoint() { return meltingPoint; }
    public int color() { return color; }

    public static MoltenMetal byId(String id) {
        for (MoltenMetal metal : values()) if (metal.id.equals(id)) return metal;
        return NONE;
    }
    public static MoltenMetal byIndex(int index) {
        return index >= 0 && index < values().length ? values()[index] : NONE;
    }
}
