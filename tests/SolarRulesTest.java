package net.createindustrialteam.createindustrial.solar;

public final class SolarRulesTest {
    public static void main(String[] args) {
        int[] panels = {0, 1, 2, 16, 33, 34, 1000};
        int[] expected = {0, 248, 496, 3971, 8192, 8192, 8192};
        for (int i = 0; i < panels.length; i++) {
            int total = SolarRules.capacity(panels[i]);
            expect(total == expected[i], "wrong total for " + panels[i] + " panels: " + total);
            expect(SolarRules.capacityPerRpm(total) * SolarRules.RPM == total, "Create must multiply RPM exactly once");
        }
        expect(SolarRules.capacity(-5) == 0 && SolarRules.capacity(Double.NaN) == 0, "invalid contribution");
        expect(SolarRules.capacity(16.5) == 4096, "partial exposure is proportional");
        expect(SolarRules.sunlight(true, true, 0, 0, 0) == 1, "clear noon");
        expect(SolarRules.sunlight(true, false, Math.PI, 0, 0) == 0, "night");
        expect(SolarRules.sunlight(false, true, 0, 0, 0) == 0, "Nether/End or another skyless dimension");
        expect(SolarRules.sunlight(true, true, Math.PI / 2, 0, 0) < .0001, "sun below horizon");
        double dawn = SolarRules.sunlight(true, true, Math.acos(.1), 0, 0);
        expect(dawn > .39 && dawn < .41, "dawn should ramp smoothly");
        expect(SolarRules.sunlight(true, true, 0, 1, 0) == .35, "rain attenuation");
        expect(SolarRules.sunlight(true, true, 0, 1, 1) == .175, "thunder attenuation");
        for (int day = 0; day <= 1; day++) for (int p = 0; p <= 100; p++) {
            double light = SolarRules.sunlight(true, day == 1, p / 10., .5, .5);
            expect(light >= 0 && light <= 1, "sunlight range");
            expect(SolarRules.capacity(33 * light) <= 8192, "total cap");
        }
        System.out.println("SolarRulesTest: PASS");
    }

    private static void expect(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
