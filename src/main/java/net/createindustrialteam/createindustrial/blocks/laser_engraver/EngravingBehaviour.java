package net.createindustrialteam.createindustrial.blocks.laser_engraver;

import com.simibubi.create.content.kinetics.belt.behaviour.BeltProcessingBehaviour;
import com.simibubi.create.content.kinetics.belt.behaviour.TransportedItemStackHandlerBehaviour;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createindustrialteam.createindustrial.CIModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class EngravingBehaviour extends BeltProcessingBehaviour {

    public final int x = blockEntity.getBlockPos().getX();
    public final int y = blockEntity.getBlockPos().getY();
    public final int z = blockEntity.getBlockPos().getZ();

    public static final int minSpeed = 32;

    public static final int CYCLE = 240;
    public static final int ENTITY_SCAN = 10;

    EngraverBehaviourSpecifics specifics;
    public float laserWidth;
    public float laserTransition;
    public int prevRunningTicks;
    public int runningTicks;
    public boolean running;
    public boolean finished;
    Mode mode;

    int entityScanCooldown;

    public interface EngraverBehaviourSpecifics {

        public boolean tryProcessOnBelt(TransportedItemStack input, List<ItemStack> outputList, boolean simulate);

        public boolean tryProcessInWorld(ItemEntity itemEntity, boolean simulate);

        public void onEngravingCompleted();

        public int getParticleAmount();

        public float getKineticSpeed();
    }

    public <T extends SmartBlockEntity & EngraverBehaviourSpecifics> EngravingBehaviour(T be) {
        super(be);
        this.specifics = be;
        mode = Mode.WORLD;
        entityScanCooldown = ENTITY_SCAN;
        whenItemEnters((s, i) -> BeltEngravingCallbacks.onItemReceived(s, i, this));
        whileItemHeld((s, i) -> BeltEngravingCallbacks.whenItemHeld(s, i, this));
    }

    @Override
    public void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        running = compound.getBoolean("Running");
        mode = EngravingBehaviour.Mode.values()[compound.getInt("Mode")];
        finished = compound.getBoolean("Finished");
        prevRunningTicks = runningTicks = compound.getInt("Ticks");
        super.read(compound, registries, clientPacket);

        if (clientPacket) {
            //NBTHelper.iterateCompoundList(compound.getList("ParticleItems", Tag.TAG_COMPOUND),
            //        c -> particleItems.add(ItemStack.parseOptional(registries, c)));
            //spawnParticles();
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putBoolean("Running", running);
        compound.putInt("Mode", mode.ordinal());
        compound.putBoolean("Finished", finished);
        compound.putInt("Ticks", runningTicks);
        super.write(compound, registries, clientPacket);

        if (clientPacket) {
            //compound.put("ParticleItems", NBTHelper.writeCompoundList(particleItems, s -> (CompoundTag) s.saveOptional(registries)));
            //particleItems.clear();
        }
    }

    public float getRenderedLaserWidth(float partialTicks) {
        if (running)
            laserWidth += partialTicks;

        if (running) {
            laserTransition = Mth.lerp(0.1f,laserTransition,1.0f);;
        } else {
            laserTransition = Mth.lerp(0.2f,laserTransition,0.0f);;
        }

        return ((float)Math.sin(laserWidth / 10f) * 0.25f + 0.75f) * laserTransition;
    }

    public boolean isVisible() {
        return laserTransition > 0;
    }

    public void start(Mode mode) {
        this.mode = mode;
        running = true;
        prevRunningTicks = 0;
        runningTicks = 0;
        laserWidth = 0;

        blockEntity.sendData();

    }

    public boolean inWorld() {
        return mode == Mode.WORLD;
    }

    @Override
    public void tick() {
        super.tick();

        Level level = getWorld();
        BlockPos worldPosition = getPos();

        if (!running || level == null) {
            if (level != null && !level.isClientSide) {

                if (specifics.getKineticSpeed() == 0)
                    return;
                if (entityScanCooldown > 0)
                    entityScanCooldown--;
                if (entityScanCooldown <= 0) {
                    entityScanCooldown = ENTITY_SCAN;

                    if (BlockEntityBehaviour.get(level, worldPosition.below(2),
                            TransportedItemStackHandlerBehaviour.TYPE) != null)
                        return;

                    for (ItemEntity itemEntity : level.getEntitiesOfClass(ItemEntity.class,
                            new AABB(worldPosition.below()).deflate(.2499f))) {
                        if (!itemEntity.isAlive() || !itemEntity.onGround())
                            continue;
                        if (!specifics.tryProcessInWorld(itemEntity, true))
                            continue;
                        start(Mode.WORLD);
                        return;
                    }
                }

            }
            return;
        }




        if (running && specifics.getKineticSpeed() == 0) {
            running = false;
            blockEntity.sendData();
            return;
        }

        if (level.isClientSide && runningTicks == -CYCLE) {
            prevRunningTicks = CYCLE;
            return;
        }

        if (runningTicks == CYCLE && specifics.getKineticSpeed() != 0) {

            if (inWorld())
                applyInWorld();

            if (!level.isClientSide)
                blockEntity.sendData();
        }

        if (!level.isClientSide && runningTicks > CYCLE) {
            finished = true;
            running = false;
            specifics.onEngravingCompleted();
            assert blockEntity.getLevel() != null;

            blockEntity.getLevel().playLocalSound(
                    x+0.5,
                    y-1.4,
                    z+0.5,
                    CIModSounds.LASER_ENGRAVER_SOUND.get(), SoundSource.BLOCKS, 0.1f, 2.0f, false );


            blockEntity.sendData();
            return;
        }

        prevRunningTicks = runningTicks;
        runningTicks += getRunningTickSpeed();


        if (prevRunningTicks < CYCLE && runningTicks >= CYCLE) {
            assert blockEntity.getLevel() != null;
            blockEntity.getLevel().playLocalSound(
                    x+0.5,
                    y-1.4,
                    z+0.5,
                    CIModSounds.LASER_ENGRAVER_SOUND.get(), SoundSource.BLOCKS, 0.1f, 2.0f, true );


            runningTicks = CYCLE;
            // Pause the ticks until a packet is received
            if (level.isClientSide && !blockEntity.isVirtual())
                runningTicks = -CYCLE;
        }
    }

    protected void applyInWorld() {
        Level level = getWorld();
        BlockPos worldPosition = getPos();
        AABB bb = new AABB(worldPosition.below(1));

        if (level.isClientSide)
            return;

        for (Entity entity : level.getEntities(null, bb)) {

            if (!(entity instanceof ItemEntity itemEntity))
                continue;
            if (!entity.isAlive() || !entity.onGround())
                continue;

            entityScanCooldown = 0;
            if (specifics.tryProcessInWorld(itemEntity, false))
                blockEntity.sendData();
            break;
        }
    }

    public int getRunningTickSpeed() {
        float speed = specifics.getKineticSpeed();
        if (speed == 0)
            return 0;
        return (int) Mth.lerp(Mth.clamp(Math.abs(speed) / 512f, 0, 1), 1, 60);
    }

    public enum Mode {
        WORLD(18f / 16f), BELT(21f / 16f);

        public float laserOffset;

        Mode(float laserOffset) {
            this.laserOffset = laserOffset;
        }
    }
}
