package net.createindustrialteam.createindustrial.multiblock;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Minecraft-independent geometry for a controller-centered, four-directional
 * multiblock. Patterns are authored in the VoxelPattern SOUTH-facing convention.
 * All returned coordinates are offsets from the controller, not the footprint
 * center. This class does not access chunks or world state.
 */
public final class PatternGeometry {
    public record Cell(int x, int y, int z, char token) {}
    public record Extents(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {}

    private static final int[][] FACES = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
    private final char airToken;
    private final List<List<Cell>> rotations;
    private final List<VoxelPattern.Offset> controllerOffsets;
    private final List<Extents> extents;
    private final Set<Character> tokens;
    private final int searchRadius;

    public PatternGeometry(VoxelPattern pattern, char controllerToken, char airToken) {
        if (controllerToken == airToken || pattern.count(controllerToken) != 1) {
            throw new IllegalArgumentException("Exactly one non-air controller token is required");
        }
        this.airToken = airToken;
        int cx = 0, cy = 0, cz = 0;
        for (int y = 0; y < pattern.height(); y++) {
            for (int z = -pattern.depth() / 2; z <= pattern.depth() / 2; z++) {
                for (int x = -pattern.width() / 2; x <= pattern.width() / 2; x++) {
                    if (pattern.at(x, y, z, 0, 1) == controllerToken) {
                        cx = x; cy = y; cz = z;
                    }
                }
            }
        }
        List<List<Cell>> built = new ArrayList<>(4);
        List<Extents> boxes = new ArrayList<>(4);
        Set<VoxelPattern.Offset> candidates = new LinkedHashSet<>();
        Set<Character> uniqueTokens = new LinkedHashSet<>();
        int radius = 0;
        for (int[] face : FACES) {
            int fx = face[0], fz = face[1];
            List<Cell> cells = new ArrayList<>();
            int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE;
            int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
            for (int y = 0; y < pattern.height(); y++) {
                for (int z = -pattern.depth() / 2; z <= pattern.depth() / 2; z++) {
                    for (int x = -pattern.width() / 2; x <= pattern.width() / 2; x++) {
                        char token = pattern.at(x, y, z, 0, 1);
                        int dx = fz * (x - cx) + fx * (z - cz);
                        int dz = -fx * (x - cx) + fz * (z - cz);
                        int dy = y - cy;
                        cells.add(new Cell(dx, dy, dz, token));
                        uniqueTokens.add(token);
                        minX = Math.min(dx, minX); maxX = Math.max(dx, maxX);
                        minY = Math.min(dy, minY); maxY = Math.max(dy, maxY);
                        minZ = Math.min(dz, minZ); maxZ = Math.max(dz, maxZ);
                        if (token != airToken) {
                            candidates.add(new VoxelPattern.Offset(-dx, -dy, -dz));
                            radius = Math.max(radius, Math.max(Math.abs(dx),
                                    Math.max(Math.abs(dy), Math.abs(dz))));
                        }
                    }
                }
            }
            built.add(List.copyOf(cells));
            boxes.add(new Extents(minX, minY, minZ, maxX, maxY, maxZ));
        }
        this.rotations = List.copyOf(built);
        this.extents = List.copyOf(boxes);
        this.controllerOffsets = List.copyOf(candidates);
        this.tokens = Set.copyOf(uniqueTokens);
        this.searchRadius = Math.max(1, radius);
    }

    private static int index(int facingX, int facingZ) {
        for (int i = 0; i < FACES.length; i++) {
            if (FACES[i][0] == facingX && FACES[i][1] == facingZ) return i;
        }
        throw new IllegalArgumentException("Facing must be one of four horizontal cardinal directions");
    }

    public char airToken() { return airToken; }
    public int searchRadius() { return searchRadius; }
    public Set<Character> tokens() { return tokens; }
    public List<VoxelPattern.Offset> controllerOffsets() { return controllerOffsets; }
    public List<Cell> cells(int facingX, int facingZ) { return rotations.get(index(facingX, facingZ)); }
    public Extents extents(int facingX, int facingZ) { return extents.get(index(facingX, facingZ)); }

    /** Structural membership; air-only cells are not weld targets. */
    public boolean contains(int facingX, int facingZ, int x, int y, int z) {
        for (Cell cell : cells(facingX, facingZ)) {
            if (cell.x() == x && cell.y() == y && cell.z() == z) {
                return cell.token() != airToken;
            }
        }
        return false;
    }
}
