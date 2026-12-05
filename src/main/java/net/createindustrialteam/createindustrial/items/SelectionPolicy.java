package net.createindustrialteam.createindustrial.items;

/** Pure, testable selection limits. Does not depend on Minecraft classes. */
public final class SelectionPolicy {
    /** A selection expires after 45 seconds of world time (900 game ticks). */
    public static final long MAX_AGE_TICKS = 20L * 45L;

    private SelectionPolicy() {}

    public static boolean isFresh(long createdAt, long now) {
        return createdAt >= 0 && now >= createdAt && now - createdAt <= MAX_AGE_TICKS;
    }

    public static boolean withinBounds(int dx, int dy, int dz, int axisLimit, int maxDistance) {
        if (axisLimit < 2 || maxDistance < 2) return false;
        if (dx == 0 && dy == 0 && dz == 0) return false;
        if (dx < 0 || dy < 0 || dz < 0 || dx >= axisLimit || dy >= axisLimit || dz >= axisLimit) return false;
        long squaredDistance = (long) dx * dx + (long) dy * dy + (long) dz * dz;
        return squaredDistance <= (long) maxDistance * maxDistance;
    }
}
