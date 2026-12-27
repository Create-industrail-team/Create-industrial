package net.createindustrialteam.createindustrial.solar;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Bounded planar connectivity, independent of Minecraft so ownership can be tested exhaustively. */
public final class SolarTopology {
    public record Cell(int x, int z) implements Comparable<Cell> {
        public List<Cell> neighbors() {
            return List.of(new Cell(x - 1, z), new Cell(x, z - 1), new Cell(x, z + 1), new Cell(x + 1, z));
        }

        @Override
        public int compareTo(Cell other) {
            int c = Integer.compare(x, other.x);
            return c == 0 ? Integer.compare(z, other.z) : c;
        }
    }

    public record Output(int x, int y, int z) implements Comparable<Output> {
        @Override
        public int compareTo(Output other) {
            int c = Integer.compare(x, other.x);
            if (c != 0) return c;
            c = Integer.compare(y, other.y);
            return c == 0 ? Integer.compare(z, other.z) : c;
        }
    }

    public interface Access {
        boolean panel(Cell cell);
        List<Output> outputsTouching(Cell cell);
    }

    private SolarTopology() {}

    /** Select the first 33 nearest connected panels; equal-distance cells use world coordinates. */
    public static List<Cell> selected(Access world, List<Cell> seeds) {
        List<Cell> selected = new ArrayList<>();
        Set<Cell> seen = new HashSet<>();
        List<Cell> frontier = seeds.stream().filter(world::panel).distinct().sorted().toList();
        while (!frontier.isEmpty() && selected.size() < SolarRules.MAX_PANELS) {
            List<Cell> next = new ArrayList<>();
            for (Cell cell : frontier) {
                if (!seen.add(cell)) continue;
                selected.add(cell);
                if (selected.size() == SolarRules.MAX_PANELS) break;
                for (Cell adjacent : cell.neighbors()) {
                    if (!seen.contains(adjacent) && world.panel(adjacent)) next.add(adjacent);
                }
            }
            frontier = next.stream().distinct().sorted().toList();
        }
        return List.copyOf(selected);
    }

    /** Closest eligible output wins. A 33-panel chain can reach at most 32 panel-to-panel steps. */
    public static Output owner(Access world, Cell panel) {
        Set<Cell> seen = new HashSet<>();
        List<Cell> frontier = List.of(panel);
        for (int distance = 0; distance < SolarRules.MAX_PANELS && !frontier.isEmpty(); distance++) {
            List<Cell> next = new ArrayList<>();
            List<Output> owners = new ArrayList<>();
            for (Cell cell : frontier) {
                if (!seen.add(cell)) continue;
                owners.addAll(world.outputsTouching(cell));
                for (Cell adjacent : cell.neighbors()) {
                    if (!seen.contains(adjacent) && world.panel(adjacent)) next.add(adjacent);
                }
            }
            if (!owners.isEmpty()) return owners.stream().min(Comparator.naturalOrder()).orElseThrow();
            frontier = next.stream().distinct().toList();
        }
        return null;
    }
}
