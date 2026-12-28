package net.createindustrialteam.createindustrial.foundry;

import net.minecraft.ChatFormatting;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/** Pure numeric foundry rules, independently unit-tested without Minecraft. */
public final class FurnaceRules {

    //TODO: Move from this to enums or something else
    public static final NavigableMap<Integer, String> HEAT_PROCENT_COLOR_MAP = new TreeMap<>(Map.of(
            0,   "§7",//ChatFormatting.GRAY,
            5,   "§4",//ChatFormatting.DARK_RED,
            20,  "§c",//ChatFormatting.RED,
            40,  "§6",//ChatFormatting.GOLD,
            65,  "§e",//ChatFormatting.YELLOW,
            85,  "§f"//ChatFormatting.WHITE
    ));
    public static final int CAPACITY_MB = 2880;
    public static final int INGOT_MB = 144;
    public static final int AMBIENT_C = 20;
    public static final int MAX_C = 1700;
    public static final int PROCESS_TICKS = 100;
    public static final int MAX_PROCESS_TICKS = PROCESS_TICKS * 9;
    public static final int HAZARD_C = 450;
    public static final int NATURAL_DRAFT_MAX_C = 1100;
    public static final int REDUCTION_C = 1200;
    public static final int SLAG_PER_INGOT_MB = 36;
    public static final int FLUX_CHARGES = 16;

    public static int capacity(boolean large) { return CAPACITY_MB * (large ? 4 : 1); }

    private FurnaceRules() {}

    public static int fillLevel(int amount) {
        return fillLevel(amount, CAPACITY_MB);
    }
    public static int fillLevel(int amount, int capacity) {
        if (amount <= 0) return 0;
        return Math.min(4, Math.max(1, (amount * 4 + capacity - 1) / capacity));
    }

    public static boolean canAccept(int currentAmount, int incoming, boolean sameMetal) {
        return canAccept(currentAmount,incoming,sameMetal,CAPACITY_MB);
    }
    public static boolean canAccept(int currentAmount, int incoming, boolean sameMetal, int capacity) {
        return sameMetal && incoming > 0 && currentAmount >= 0
                && incoming <= capacity - currentAmount;
    }

    public static int nextTemperature(int current, boolean fuelBurning, long gameTime) {
        return nextTemperature(current,fuelBurning,gameTime,true,false,true);
    }
    public static int nextTemperature(int current, boolean burning, long time,
                                      boolean forcedDraft, boolean large, boolean exhaustOpen) {
        int limit = exhaustOpen ? (forcedDraft ? MAX_C : NATURAL_DRAFT_MAX_C) : 800;
        if (burning && current < limit) return Math.min(limit,current+(large ? 3 : 4));
        int period = large ? 6 : 3;
        return Math.max(AMBIENT_C,current-(time%period==0 ? 1 : 0));
    }

    public static boolean canCast(int amount, int heat, int meltingPoint) {
        return amount >= INGOT_MB && heat >= meltingPoint;
    }
}
