package net.createindustrialteam.createindustrial.solar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.createindustrialteam.createindustrial.solar.SolarTopology.Cell;
import net.createindustrialteam.createindustrial.solar.SolarTopology.Output;

public final class SolarTopologyTest {
    private static final class World implements SolarTopology.Access {
        final Set<Cell> panels = new HashSet<>();
        final Map < Cell, List<Output> > outputs = new HashMap<>();
        int queries;
        public boolean panel(Cell cell) {
            queries++;
            return panels.contains(cell);
        }

        public List<Output> outputsTouching(Cell cell) {
            queries++;
            return outputs.getOrDefault(cell, List.of());
        }
        void output(Cell panel, Output output) {
            outputs.computeIfAbsent(panel, c -> new ArrayList<>()).add(output);
        }
    }

    public static void main(String[] args) {
        for (int size : new int[]{1, 2, 16, 33, 34, 10000}) {
            World world = new World();
            for (int x = 0; x < size; x++) world.panels.add(new Cell(x, 0));
            var selected = SolarTopology.selected(world, List.of(new Cell(0, 0)));
            expect(selected.size() == Math.min(33, size), "panel cap at " + size);
            expect(world.queries < 150, "large arrays must not require complete traversal");
        }
        World irregular = new World();
        irregular.panels.addAll(List.of(new Cell(0, 0), new Cell(1, 0), new Cell(1, 1), new Cell(2, 1), new Cell(2, 2), new Cell(8, 8)));
        expect(SolarTopology.selected(irregular, List.of(new Cell(0, 0))).size() == 5, "connected irregular array; isolated decoration ignored");
        irregular.panels.remove(new Cell(1, 1));
        expect(SolarTopology.selected(irregular, List.of(new Cell(0, 0))).size() == 2, "breaking a bridge removes downstream panels");
        World line = new World();
        for (int x = 0; x < 33; x++) line.panels.add(new Cell(x, 0));
        Output left = new Output(0, -1, 0), right = new Output(32, -1, 0);
        line.output(new Cell(0, 0), left);
        line.output(new Cell(32, 0), right);
        int ownLeft = 0, ownRight = 0;
        for (int x = 0; x < 33; x++) {
            Output owner = SolarTopology.owner(line, new Cell(x, 0));
            if (left.equals(owner)) ownLeft++;
            else if (right.equals(owner)) ownRight++;
            else throw new AssertionError("missing owner");
        }
        expect(ownLeft == 17 && ownRight == 16, "nearest output and deterministic coordinate tiebreak");
        expect(ownLeft + ownRight == 33, "each panel counted once across outputs");
        line.outputs.remove(new Cell(0, 0));
        expect(SolarTopology.owner(line, new Cell(0, 0)).equals(right), "ownership transfers when output removed");
        line.outputs.clear();
        expect(SolarTopology.owner(line, new Cell(0, 0)) == null, "decorative panels have no owner");
        World boundary = new World();
        for (int x = 0; x < 34; x++) boundary.panels.add(new Cell(x, 0));
        boundary.output(new Cell(33, 0), new Output(33, -1, 0));
        expect(SolarTopology.owner(boundary, new Cell(0, 0)) == null, "ownership search stops at32 panel steps");
        World grid = new World();
        for (int x = 0; x < 100; x++) for (int z = 0; z < 100; z++) grid.panels.add(new Cell(x, z));
        List<Cell> first = SolarTopology.selected(grid, List.of(new Cell(50, 50), new Cell(49, 50)));
        List<Cell> second = SolarTopology.selected(grid, List.of(new Cell(49, 50), new Cell(50, 50)));
        expect(first.equals(second), "selection cannot depend on seed/insertion order");
        System.out.println("SolarTopologyTest: PASS");
    }

    private static void expect(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
