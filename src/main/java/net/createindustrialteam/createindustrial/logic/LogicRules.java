package net.createindustrialteam.createindustrial.logic;

import java.util.Objects;

/** Truth tables for 0-15 redstone inputs and 0/15 output. */
public final class LogicRules {
    public enum Operation {
        AND, OR, XOR, NOT, NAND, NOR, XNOR
    }

    public static boolean evaluate(Operation operation, int rearPower, int sidePower) {
        Objects.requireNonNull(operation, "operation");
        boolean rear = rearPower > 0;
        boolean side = sidePower > 0;
        return switch (operation) {
            case AND -> rear && side;
            case OR -> rear || side;
            case XOR -> rear != side;
            case NOT -> !rear;
            case NAND -> !(rear && side);
            case NOR -> !(rear || side);
            case XNOR -> rear == side;
        };
    }

    public static int output(Operation operation, int rearPower, int sidePower) {
        return evaluate(operation, rearPower, sidePower) ? 15 : 0;
    }

    private LogicRules() {}
}
