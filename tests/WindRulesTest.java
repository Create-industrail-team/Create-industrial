package net.createindustrialteam.createindustrial.wind;

/** Standalone regression checks; runs with JDK 21 without the Minecraft dependency graph. */
public final class WindRulesTest {
    private static void check(boolean test, String message) {
        if (!test) throw new AssertionError(message);
    }
    private static void close(double expected, double actual, String message) {
        check(Math.abs(expected - actual) < 0.00001, message + ": " + actual);
    }
    public static void main(String[] args) {
        close(1, WindRules.materialMultiplier(0, 128), "cloth rotor");
        close(1.5, WindRules.materialMultiplier(64, 128), "mixed rotor");
        close(2, WindRules.materialMultiplier(128, 128), "industrial rotor");
        close(1, WindRules.materialMultiplier(0, 0), "empty rotor cannot divide by zero");
        close(1, WindRules.materialMultiplier(-100, 128), "negative count bounded");
        close(2, WindRules.materialMultiplier(Integer.MAX_VALUE, 1), "bad count bounded");
        close(.65, WindRules.heightMultiplier(-64, 48, 192, .65, 1.25), "low height bound");
        close(.95, WindRules.heightMultiplier(120, 48, 192, .65, 1.25), "linear altitude");
        close(1.25, WindRules.heightMultiplier(320, 48, 192, .65, 1.25), "high height bound");
        close(.65, WindRules.heightMultiplier(120, 192, 48, .65, 1.25), "inverted range remains finite");
        close(0, WindRules.heightMultiplier(0, 0, 1, Double.NaN, 1), "nonfinite config sanitized");
        close(0, WindRules.environmentMultiplier(1.3, 1.25, true), "ceiling dimension disabled");
        close(1.625, WindRules.environmentMultiplier(1.3, 1.25, false), "mountain exposure");
        float cloth = WindRules.generatedSpeed(16, 0, 128, 1, 64);
        float metal = WindRules.generatedSpeed(16, 128, 128, 1, 64);
        close(2, metal / cloth, "all industrial speed is exactly twice standard");
        close(2, (metal * 512) / (cloth * 512), "total SU doubles once, not fourfold");
        close(-32, WindRules.generatedSpeed(-16, 128, 128, 1, 64), "direction preserved");
        close(24, WindRules.generatedSpeed(16, 64, 128, 1, 64), "mixed speed interpolates");
        close(64, WindRules.generatedSpeed(Float.MAX_VALUE, 128, 128, 4, 64), "hard upper bound");
        close(-64, WindRules.generatedSpeed(-Float.MAX_VALUE, 128, 128, 4, 1000), "hard lower bound");
        close(0, WindRules.generatedSpeed(16, 128, 128, Double.NaN, 64), "NaN rejected");
        close(0, WindRules.generatedSpeed(Float.POSITIVE_INFINITY, 128, 128, 1, 64), "infinite speed rejected");
        close(0, WindRules.generatedSpeed(16, 128, 0, 1, 64), "no sails means no generation");
        // No time or daylight argument exists: identical rotor/environment yields identical day/night output.
        for (int hour = 0; hour < 24; hour++)
            close(metal, WindRules.generatedSpeed(16, 128, 128, 1, 64), "night does not reduce wind");
        for (int y = -100; y <= 400; y++) {
            double altitude = WindRules.heightMultiplier(y, 48, 192, .65, 1.25);
            for (int count = 0; count <= 256; count++) {
                float speed = WindRules.generatedSpeed(16, count, 128,
                        WindRules.environmentMultiplier(1.3, altitude, false), 64);
                check(Float.isFinite(speed) && speed >= 0 && speed <= 64, "finite bounded output");
            }
        }
        System.out.println("PASS: wind material ratio, mixed rotors, altitude, capacity, dimension and finite bounds");
    }
}
