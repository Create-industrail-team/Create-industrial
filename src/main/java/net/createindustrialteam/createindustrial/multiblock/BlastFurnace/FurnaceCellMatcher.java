package net.createindustrialteam.createindustrial.multiblock.BlastFurnace;

/**
 * The actual cell rules for both in-world blast furnaces. Keep this independent
 * of Minecraft so the same conditions are exercised in fast offline tests.
 *
 * A visual molten pool is NOT a broken furnace wall. The optional central
 * hearth brick in a small furnace is deliberately allowed to be empty.
 */
public final class FurnaceCellMatcher {
    public enum Material { AIR, FIRECLAY, HATCH, OWNED_MOLTEN, OTHER }

    private FurnaceCellMatcher() {}

    /** Potential molten display cells; the caller must also verify ownership. */
    public static boolean isChamberCell(boolean large, int x, int y, int z) {
        return large ? y == 1 && Math.abs(x) <= 1 && Math.abs(z) <= 1
                : x == 0 && z == 0 && (y == 1 || y == 2);
    }

    public static boolean matches(boolean large, int x, int y, int z, char expected,
                                  boolean assembled, Material material) {
        boolean optionalSmallHearth = !large && x == 0 && y == 1 && z == 0;
        if (assembled && material == Material.OWNED_MOLTEN
                && isChamberCell(large, x, y, z) && (expected == '.' || optionalSmallHearth))
            return true;
        // Both 29-brick (solid hearth) and 28-brick (hollow hearth) layouts
        // are valid. The furnace never silently fills the optional space.
        if (!large && x == 0 && y == 1 && z == 0 && expected == 'B'
                && material == Material.AIR) return true;
        return switch (expected) {
            case '.' -> material == Material.AIR;
            case 'B' -> material == Material.FIRECLAY;
            case 'C' -> material == Material.HATCH;
            default -> false;
        };
    }
}
