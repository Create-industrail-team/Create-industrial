package net.createindustrialteam.createindustrial.foundry;

/**
 * Server-safe transfer arithmetic shared by item and fluid handlers.
 *
 * This is intentionally Minecraft-independent: negative, overflowing, and
 * incompatible requests must never insert or extract anything, including in
 * automation simulations. Real handlers perform the mutations only on EXECUTE.
 */
public final class FurnaceTransferRules {
    private FurnaceTransferRules() {}

    public static int accepted(int stored, int offered, int capacity, boolean compatible) {
        if (!compatible || stored < 0 || offered <= 0 || capacity <= 0 || stored > capacity)
            return 0;
        return Math.min(offered, capacity - stored);
    }

    public static int extracted(int stored, int requested) {
        if (stored <= 0 || requested <= 0) return 0;
        return Math.min(stored, requested);
    }
}
