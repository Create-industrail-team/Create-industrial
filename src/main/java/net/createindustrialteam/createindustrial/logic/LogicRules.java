package net.createindustrialteam.createindustrial.logic;

import java.util.Objects;

public final class LogicRules {
    public enum Operation {
        AND, OR, XOR, NOT, NAND, NOR, XNOR
    }

    public static boolean evaluate(Operation operation, int LSidePower, int RSidePower, int BackSidePower) {
        Objects.requireNonNull(operation, "operation");
        boolean left = LSidePower > 0;
        boolean right = RSidePower > 0;
        boolean back = BackSidePower > 0;
        return switch (operation) {
            case AND -> left && right;
            case OR -> left || right;
            case XOR -> left != right;
            case NOT -> !back;
            case NAND -> !(left && right);
            case NOR -> !(left || right);
            case XNOR -> left == right;
        };
    }

    public static int output(Operation operation, int LSidePower, int RSidePower, int BackSidePower) {
        return evaluate(operation, LSidePower, RSidePower, BackSidePower) ? 15 : 0;
    }

    private LogicRules() {}
}
