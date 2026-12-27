package net.createindustrialteam.createindustrial.logic;

import java.util.Map;
import net.createindustrialteam.createindustrial.logic.LogicRules.Operation;

public final class LogicRulesTest {
    public static void main(String[] args) {
        // Bits correspond to rear/side inputs 00, 01, 10 and 11.
        var tables = Map.of(
                Operation.AND, 0b1000, Operation.OR, 0b1110, Operation.XOR, 0b0110,
                Operation.NOT, 0b0011, Operation.NAND, 0b0111,
                Operation.NOR, 0b0001, Operation.XNOR, 0b1001);

        for (Operation gate : Operation.values()) {
            for (int rear = 0; rear <= 15; rear++) {
                for (int side = 0; side <= 15; side++) {
                    int index = (rear > 0 ? 2 : 0) + (side > 0 ? 1 : 0);
                    int expected = (tables.get(gate) >> index & 1) * 15;
                    if (LogicRules.output(gate, rear, side) != expected) {
                        throw new AssertionError(gate + " failed for " + rear + ", " + side);
                    }
                }
            }
        }
        System.out.println("LogicRulesTest: PASS");
    }
}
