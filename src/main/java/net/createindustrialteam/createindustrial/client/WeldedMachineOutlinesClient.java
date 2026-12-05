package net.createindustrialteam.createindustrial.client;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.items.WelderItem;
import net.createindustrialteam.createindustrial.multiblock.MachineDefinition;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Silent, diegetic view of the machines actually welded in the world.
 * No server packets, fake glue entities, chat messages or persistent renderer
 * state. The hatch's synced ASSEMBLED blockstate is the source of truth.
 *
 * Only refreshes controller positions every 10 ticks; each outline uses the
 * machine definition's actual voxel members, including open-air cutouts.
 */
public final class WeldedMachineOutlinesClient {
    private static final int HORIZONTAL_RANGE = 80;
    private static final int VERTICAL_RANGE = 48;
    private static final int UPDATE_INTERVAL = 10;
    private static final int MAX_VISIBLE = 256; // bounded even in large factory worlds
    private static final int WELD_YELLOW = 0xFFD22F;
    private static final int FOCUS_YELLOW = 0xFFF4A1;
    private static final int FOCUS_FRAME = 0xFFB60B;

    private static ClientLevel activeLevel;
    private static long nextRefreshTick;
    private static List<VisibleMachine> nearby = List.of();
    private static final Map<BlockPos, OutlineKeys> keys = new HashMap<>();

    private WeldedMachineOutlinesClient() {}

    private static final class OutlineKeys {
        private final Object edges = new Object();
        private final Object halo = new Object();
        private final Object frame = new Object();
    }

    private record VisibleMachine(MachineDefinition definition, BlockPos controller,
                                  Set<BlockPos> members, AABB bounds, OutlineKeys key) {}

    public static void invalidate() { nextRefreshTick = 0L; }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.player.isSpectator()
                || !(mc.player.getMainHandItem().getItem() instanceof WelderItem
                || mc.player.getOffhandItem().getItem() instanceof WelderItem)) {
            forget();
            return;
        }

        if (activeLevel != level) {
            forget();
            activeLevel = level;
        }
        long time = level.getGameTime();
        if (time >= nextRefreshTick) {
            refresh(level, mc.player.blockPosition());
            nextRefreshTick = time + UPDATE_INTERVAL;
        }

        BlockPos hovered = mc.hitResult instanceof BlockHitResult hit
                && mc.hitResult.getType() == HitResult.Type.BLOCK
                ? hit.getBlockPos() : null;

        // Only assembled machines appear. The cluster follows the exact
        // occupied block geometry rather than pretending the hollow is solid.
        for (VisibleMachine view : nearby) {
            if (!level.hasChunkAt(view.controller())) continue;
            BlockState state = level.getBlockState(view.controller());
            if (!view.definition().isController(state)
                    || !view.definition().isAssembled(state)) continue;

            boolean focused = hovered != null && view.definition()
                    .containsMember(level, view.controller(), hovered);
            // Every assembled machine in loaded nearby chunks remains visible
            // as long as the player is holding the Welder (not only on hover).
            // A broad amber under-stroke creates a mild gold glow without shaders.
            Outliner.getInstance().showCluster(view.key().halo, view.members())
                    .colored(0x9A6B08).disableLineNormals().lineWidth(focused ? 1 / 11f : 1 / 20f);
            Outliner.getInstance().showCluster(view.key().edges, view.members())
                    .colored(focused ? FOCUS_YELLOW : WELD_YELLOW)
                    .disableLineNormals().lineWidth(focused ? 1 / 18f : 1 / 30f);
            if (focused) {
                Outliner.getInstance().showAABB(view.key().frame, view.bounds())
                        .colored(FOCUS_FRAME).disableLineNormals().lineWidth(1 / 32f);
            }
        }
    }

    private static void refresh(ClientLevel level, BlockPos around) {
        List<VisibleMachine> found = new ArrayList<>();
        int minCX = (around.getX() - HORIZONTAL_RANGE) >> 4;
        int maxCX = (around.getX() + HORIZONTAL_RANGE) >> 4;
        int minCZ = (around.getZ() - HORIZONTAL_RANGE) >> 4;
        int maxCZ = (around.getZ() + HORIZONTAL_RANGE) >> 4;
        for (int cx = minCX; cx <= maxCX; cx++) for (int cz = minCZ; cz <= maxCZ; cz++) {
            var chunk = level.getChunkSource().getChunk(cx,cz,
                    net.minecraft.world.level.chunk.status.ChunkStatus.FULL,false);
            if (chunk == null) continue;
            // getBlockEntities() alone omits packed/uninstantiated controllers
            // after loading a chunk. getBlockEntitiesPos includes both forms.
            for (BlockPos pos : chunk.getBlockEntitiesPos()) {
                if (Math.abs(pos.getY()-around.getY()) > VERTICAL_RANGE) continue;
                if (Math.abs(pos.getX()-around.getX()) > HORIZONTAL_RANGE
                        || Math.abs(pos.getZ()-around.getZ()) > HORIZONTAL_RANGE) continue;
                BlockState state = level.getBlockState(pos);
                for (MachineDefinition definition : MachineRegistry.definitions()) {
                    if (!definition.isController(state) || !definition.isAssembled(state)) continue;
                    Set<BlockPos> members = definition.outlineMembers(level,pos);
                    if (members.isEmpty()) continue;
                    BlockPos immutable = pos.immutable();
                    OutlineKeys slots = keys.computeIfAbsent(immutable, ignored -> new OutlineKeys());
                    found.add(new VisibleMachine(definition,immutable,members,
                            definition.outlineBounds(level,immutable),slots));
                    break;
                }
            }
        }
        found.sort(Comparator.comparingDouble(view -> distanceSqr(around, view.controller())));
        nearby = List.copyOf(found.subList(0, Math.min(MAX_VISIBLE, found.size())));
        // Retain identity-stable outline keys for only loaded machines in range.
        // Distant machine farms cannot grow the renderer's persistent cache.
        keys.keySet().retainAll(nearby.stream().map(VisibleMachine::controller).toList());
    }

    private static double distanceSqr(BlockPos a, BlockPos b) {
        double x = a.getX() - b.getX();
        double y = a.getY() - b.getY();
        double z = a.getZ() - b.getZ();
        return x*x + y*y + z*z;
    }

    private static void forget() {
        activeLevel = null;
        nextRefreshTick = 0L;
        nearby = List.of();
        keys.clear();
    }
}
