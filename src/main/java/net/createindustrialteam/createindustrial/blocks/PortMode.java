package net.createindustrialteam.createindustrial.blocks;

import net.minecraft.util.StringRepresentable;

/** Directional machine IO faces. These are formed from ordinary refractory bricks. */
public enum PortMode implements StringRepresentable {
    ITEM_IN("item_in", true, false),
    ITEM_OUT("item_out", false, false),
    FLUID_IN("fluid_in", true, true),
    FLUID_OUT("fluid_out", false, true);

    private final String id;
    private final boolean input;
    private final boolean fluid;

    PortMode(String id, boolean input, boolean fluid) {
        this.id = id;
        this.input = input;
        this.fluid = fluid;
    }

    public boolean isInput() { return input; }
    public boolean isFluid() { return fluid; }
    @Override public String getSerializedName() { return id; }
}
