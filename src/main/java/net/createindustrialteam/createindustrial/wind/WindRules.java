package net.createindustrialteam.createindustrial.wind;



/** Pure wind calculations: no world, client, time-of-day, randomness, or network state. */
public final class WindRules {
    public static final int ABSOLUTE_MAX_RPM = 64;

    public static double materialMultiplier(int industrialSails, int totalSails) {
        if (totalSails <= 0) return 1;
        return 1 + Math.clamp((double) industrialSails / totalSails, 0, 1);
    }

    public static double heightMultiplier(int y, int low, int high, double lowFactor, double highFactor) {
        double lower = boundedFactor(lowFactor), upper = boundedFactor(highFactor);
        if (high <= low) return lower;
        double fraction = Math.clamp(((double) y - low) / ((double) high - low), 0, 1);
        return lower + (upper - lower) * fraction;
    }

    public static double environmentMultiplier(double biome, double altitude, boolean disabled) {
        return disabled ? 0 : boundedFactor(biome) * boundedFactor(altitude);
    }

    public static float generatedSpeed(float createSpeed, int industrialSails, int totalSails,
                                       double environment, int maxRpm) {
        if (!Float.isFinite(createSpeed) || !Double.isFinite(environment) || totalSails <= 0) return 0;
        double result = createSpeed * materialMultiplier(industrialSails, totalSails)
                * Math.clamp(environment, 0, 4);
        int limit = Math.clamp(maxRpm, 1, ABSOLUTE_MAX_RPM);
        return (float) Math.clamp(result, -limit, limit);
    }

    public static double boundedFactor(double value) {
        return Double.isFinite(value) ? Math.clamp(value, 0, 2) : 0;
    }

    private WindRules() {}
}
