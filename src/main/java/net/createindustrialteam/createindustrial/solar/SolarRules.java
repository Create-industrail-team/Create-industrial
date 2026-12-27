package net.createindustrialteam.createindustrial.solar;

/** Pure production rules: capacity is a total in SU, never a per-RPM value. */
public final class SolarRules {
    public static final int MAX_PANELS = 33;
    public static final int MAX_CAPACITY = 8192;
    public static final int RPM = 32;
    public static final int CHECK_INTERVAL = 20;

    private SolarRules() {}

    public static int capacity(double effectivePanels) {
        if (!Double.isFinite(effectivePanels) || effectivePanels <= 0) return 0;
        return (int) Math.min(MAX_CAPACITY, Math.floor(MAX_CAPACITY * Math.min(MAX_PANELS, effectivePanels) / MAX_PANELS));
    }

    public static float capacityPerRpm(int totalCapacity) {
        return Math.clamp(totalCapacity, 0, MAX_CAPACITY) / (float) RPM;
    }

    /** Vanilla sun angle, with a short smooth dawn/dusk ramp; artificial light is absent. */
    public static double sunlight(boolean dimensionHasSkylight, boolean daytime, double sunAngle,
                                  double rain, double thunder) {
        if (!dimensionHasSkylight || !daytime) return 0;
        double elevation = Math.cos(sunAngle);
        double daylight = Math.clamp(elevation * 4, 0, 1);
        double weather = (1 - .65 * Math.clamp(rain, 0, 1)) * (1 - .5 * Math.clamp(thunder, 0, 1));
        return daylight * weather;
    }
}
