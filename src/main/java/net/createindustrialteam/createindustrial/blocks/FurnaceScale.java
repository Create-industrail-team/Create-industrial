package net.createindustrialteam.createindustrial.blocks;

import net.minecraft.util.StringRepresentable;

/** Saved on the hatch so formed machines always know which blueprint owns them. */
public enum FurnaceScale implements StringRepresentable {
    SMALL("small", 3, 4, 1),
    LARGE("large", 5, 7, 2);

    private final String id;
    private final int width, height, controllerFrontOffset;

    FurnaceScale(String id, int width, int height, int controllerFrontOffset) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.controllerFrontOffset = controllerFrontOffset;
    }

    public int width() { return width; }
    public int height() { return height; }
    public int frontOffset() { return controllerFrontOffset; }
    @Override public String getSerializedName() { return id; }
}
