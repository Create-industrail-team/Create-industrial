package net.createindustrialteam.createindustrial.foundry;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.blocks.BlastFurnaceHatchBlock;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIBlockEntities;
import net.createindustrialteam.createindustrial.blocks.FurnaceScale;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceLayout;
import net.minecraft.core.*;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.ChatFormatting;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;

import java.io.Console;
import java.util.List;
import net.createindustrialteam.createindustrial.multiblock.MachineRegistry;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceMultiblock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.apache.logging.log4j.core.jmx.Server;

/** Server-owned inventory, temperature, melt tank and safe visual-surface lifecycle. */
public final class BlastFurnaceBlockEntity extends BlockEntity implements WorldlyContainer, IHaveGoggleInformation {
    public static final int INPUT = 0, FUEL = 1, OUTPUT = 2, FLUX = 3;
    private static final int[] INPUT_SLOTS = { INPUT, FUEL, FLUX };
    private static final int[] AUTOMATION_SLOTS = { INPUT, FUEL, FLUX, OUTPUT };
    private static final int[] NO_AUTOMATION_SLOTS = {};
    private static final BlastFurnaceMultiblock SMALL_STRUCTURE = new BlastFurnaceMultiblock(FurnaceScale.SMALL);
    private static final BlastFurnaceMultiblock LARGE_STRUCTURE = new BlastFurnaceMultiblock(FurnaceScale.LARGE);
    private final NonNullList<ItemStack> inventory = NonNullList.withSize(4, ItemStack.EMPTY);

    private MoltenMetal metal = MoltenMetal.NONE;
    private int amountMb;
    private int temperatureC = FurnaceRules.AMBIENT_C;
    private int burnTicks;
    private int meltProgress;
    private int slagAmountMb;
    private int fluxCharges;
    private String processingItem = "";
    private boolean forcedDraft;
    private boolean exhaustOpen = true;
    private static final net.minecraft.tags.TagKey<net.minecraft.world.item.Item> FLUXES = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ITEM,net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                    net.createindustrialteam.createindustrial.CreateIndustrial.MODID,"blast_furnace_fluxes"));

    private final FurnaceItemHandler itemAutomation = new FurnaceItemHandler(this);
    private final FurnaceFluidHandler fluidAutomation = new FurnaceFluidHandler(this);

    public BlastFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(CIBlockEntities.BLAST_FURNACE.get(), pos, state);
    }

    public boolean assembled() {
        return getBlockState().hasProperty(BlastFurnaceHatchBlock.ASSEMBLED)
                && getBlockState().getValue(BlastFurnaceHatchBlock.ASSEMBLED);
    }

    public FurnaceScale scale() {
        return getBlockState().getValue(BlastFurnaceHatchBlock.SCALE);
    }
    public boolean large() { return scale() == FurnaceScale.LARGE; }
    public int temperature() { return temperatureC; }
    public int amount() { return amountMb; }
    public MoltenMetal metal() { return metal; }
    public int capacity() { return FurnaceRules.capacity(large()); }
    public int slagAmount() { return slagAmountMb; }
    public int fluxCharges() { return fluxCharges; }
    public int progress() { return meltProgress; }
    public boolean forcedDraft() { return forcedDraft; }
    public boolean exhaustOpen() { return exhaustOpen; }
    public static boolean isFlux(ItemStack stack) { return stack.is(FLUXES); }
    public static boolean isFuel(ItemStack stack) { return defaultFuelTicks(stack)>0; }
    public FluidStack slagFluid() { return slagAmountMb>0 ? new FluidStack(ModMoltenFluids.SLAG.get(),slagAmountMb) : FluidStack.EMPTY; }
    public FluidStack drainSlag(int maximum, boolean execute) {
        if (!automationAvailable() || temperatureC<1000) return FluidStack.EMPTY;
        int drained = FurnaceTransferRules.extracted(slagAmountMb, maximum);
        if (drained == 0) return FluidStack.EMPTY;
        FluidStack result=new FluidStack(ModMoltenFluids.SLAG.get(),drained);
        if(execute && !level.isClientSide()) { slagAmountMb-=result.getAmount();syncSurface((ServerLevel)level);setChanged(); }
        return result;
    }

    /** Cached Create/Hopper handlers must stop working immediately after unwelding,
     * replacing the hatch, or unloading its chunk. Never force-load a chunk.
     */
    public boolean automationAvailable() {
        return assembled() && level != null && level.hasChunkAt(worldPosition)
                && level.getBlockEntity(worldPosition) == this;
    }
    public boolean automationCanWrite() { return automationAvailable() && !level.isClientSide(); }
    public FurnaceItemHandler itemAutomation() { return itemAutomation; }
    public FurnaceFluidHandler fluidAutomation() { return fluidAutomation; }
    public FluidStack moltenFluid() {
        return amountMb > 0 && metal != MoltenMetal.NONE
                ? new FluidStack(ModMoltenFluids.of(metal),amountMb) : FluidStack.EMPTY;
    }
    public boolean canCastNow() {
        return assembled() && metal != MoltenMetal.NONE
                && FurnaceRules.canCast(amountMb,temperatureC,metal.meltingPoint())
                && (inventory.get(OUTPUT).isEmpty() ||
                    (inventory.get(OUTPUT).is(metal.castItem()) &&
                     inventory.get(OUTPUT).getCount() < inventory.get(OUTPUT).getMaxStackSize()));
    }
    public int acceptMolten(FluidStack resource, boolean execute) {
        MoltenMetal incoming = ModMoltenFluids.metalOf(resource.getFluid());
        if (!automationAvailable() || incoming == MoltenMetal.NONE) return 0;
        int moved = FurnaceTransferRules.accepted(amountMb, resource.getAmount(), capacity(),
                metal == MoltenMetal.NONE || metal == incoming);
        if (moved <= 0) return 0;
        if (execute && !level.isClientSide()) {
            metal = incoming;
            amountMb += moved;
            // A hot pipe transfer contributes heat in proportion to its amount.
            int thermalMass=Math.max(1,capacity()/4 + amountMb - moved);
            temperatureC=(int)(((long)temperatureC*thermalMass+(long)(incoming.meltingPoint()+50)*moved)/(thermalMass+moved));
            syncSurface((ServerLevel) level);
            setChanged();
        }
        return moved;
    }
    public FluidStack drainMolten(int maximum, boolean execute) {
        if (!automationAvailable() || !isMolten()) return FluidStack.EMPTY;
        int drained = FurnaceTransferRules.extracted(amountMb, maximum);
        if (drained == 0) return FluidStack.EMPTY;
        FluidStack result = new FluidStack(ModMoltenFluids.of(metal),drained);
        if (execute && !level.isClientSide()) {
            amountMb -= result.getAmount();
            if (amountMb == 0) metal = MoltenMetal.NONE;
            syncSurface((ServerLevel)level);
            setChanged();
        }
        return result;
    }
    /** Item/coal feeding through the hatch, without opening any screen. */
    public boolean acceptHeld(net.minecraft.world.entity.player.Player player, InteractionHand hand) {
        if (!assembled() || !(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) return false;        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) return false;
        int slot;
        if (canPlaceItem(FUEL,held)) slot = FUEL;
        else if (canPlaceItem(FLUX,held)) slot = FLUX;
        else if (canPlaceItem(INPUT,held)) slot = INPUT;
        else return false;
        ItemStack inside = inventory.get(slot);
        if (!inside.isEmpty() && !ItemStack.isSameItemSameComponents(inside,held)) return false;
        if (inside.getCount() >= held.getMaxStackSize()) return false;
        if (inside.isEmpty()) inventory.set(slot,held.copyWithCount(1));
        else inside.grow(1);
        if (!player.getAbilities().instabuild) held.shrink(1);
        setChanged();
        Direction facing = getBlockState().getValue(BlastFurnaceHatchBlock.FACING);
        Vec3i normal = facing.getNormal();
        RandomSource random = level.random;

        int particleCount = 12;

        for (int i = 0; i < particleCount; i++) {
            double spreadX = (normal.getX() == 0) ? (random.nextDouble() - 0.5) * 0.7 : 0;
            double spreadY = (random.nextDouble() - 0.5) * 0.7;
            double spreadZ = (normal.getZ() == 0) ? (random.nextDouble() - 0.5) * 0.7 : 0;

            double spawnX = worldPosition.getX() + 0.5 + (normal.getX() * 0.55) + spreadX;
            double spawnY = worldPosition.getY() + 0.5 + spreadY;
            double spawnZ = worldPosition.getZ() + 0.5 + (normal.getZ() * 0.55) + spreadZ;

            double speed = 0.08 + (random.nextDouble() * 0.12);
            double speedX = normal.getX() * speed + (random.nextDouble() - 0.5) * 0.03;
            double speedY = 0.02 + (random.nextDouble() * 0.04);
            double speedZ = normal.getZ() * speed + (random.nextDouble() - 0.5) * 0.03;


            ItemParticleOption blockParticle = new ItemParticleOption(
                    ParticleTypes.ITEM,
                    held.copyWithCount(1)
            );
            serverLevel.sendParticles(
                    i % 3 == 0 ? blockParticle : ParticleTypes.ASH,
                    spawnX, spawnY, spawnZ,
                    0,
                    speedX, speedY, speedZ,
                    1.0
            );
        }


        /*System.out.println("Trying to spawn particles at:" + "\n" +
                worldPosition.getX() + "\n"+
                worldPosition.getY() + "\n"+
                worldPosition.getZ()); */



        level.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundSource.BLOCKS,0.35f,0.78f);




        return true;
    }
    /** Bare-hand click takes an existing ingot, or casts one directly if hot. */
    public boolean takeOutput(net.minecraft.world.entity.player.Player player) {
        if (!assembled() || level == null || level.isClientSide()) return false;
        if (inventory.get(OUTPUT).isEmpty() && !castIngot()) return false;
        ItemStack result = removeItem(OUTPUT, 1);
        if (result.isEmpty()) return false;
        if (!player.getInventory().add(result)) player.drop(result,false);
        level.playSound(null,worldPosition,net.minecraft.sounds.SoundEvents.ANVIL_PLACE,
                SoundSource.BLOCKS,0.25f,0.95f);
        return true;
    }

    // Progressbar

    public static String makeProgressBar(int length, int MaxValue, int Value) {
        int filled = Math.clamp(length, 0, Mth.roundToward(Value * 100 / MaxValue, 1) / length);
        // i think this is the math sry
        // i failed school math as yall can tell
        return "█".repeat(filled) + "▒".repeat(length - filled);
    }

        @Override public boolean addToGoggleTooltip(List<Component> tooltip, boolean sneaking) {
        if (!assembled()) return false;

            tooltip.add(
                    Component.literal("      ").append(

                                    Component.translatable(CreateIndustrial.MODID + ".blast_furnace.size." + (large() ? "big" : "normal"))

                            )
                            .withStyle(ChatFormatting.GOLD)
            );
        int HeatProcent = Math.round((float) (temperatureC * 100) /FurnaceRules.MAX_C);
        ChatFormatting HeatColor = FurnaceRules.HEAT_PROCENT_COLOR_MAP.floorEntry(HeatProcent).getValue() ;

        tooltip.add(Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.heat").withStyle(HeatColor));

        //TODO: figure out how to make proper spacings
        tooltip.add(Component.literal( "   " +makeProgressBar(10, FurnaceRules.MAX_C, temperatureC)).withStyle(HeatColor));


        String MetalAmountPrefix = (metal == MoltenMetal.NONE ? " " : amountMb + " / " + capacity() + " mB");
        String MoltenMetalName =  metal.getSerializedName().substring(0, 1).toUpperCase() + metal.getSerializedName().substring(1);;

            Component MoltenTooltip = (metal != MoltenMetal.NONE)
                    ? Component.translatable(
                    CreateIndustrial.MODID + ".blast_furnace.tooltip.molten_metal_tooltip",
                    MoltenMetalName)
                    : Component.translatable(
                    CreateIndustrial.MODID + ".blast_furnace.tooltip.molten_metal_tooltip.empty");

            tooltip.add(MoltenTooltip.copy().withStyle(ChatFormatting.YELLOW));

            tooltip.add(Component.literal("Fuel: " + (burnTicks > 0 ? "Burning" : "Empty"))
                    .withStyle(ChatFormatting.DARK_GRAY));


        // Removed for now
        //tooltip.add(Component.literal("Draft:  " + (forcedDraft ? "Forced air" : "Natural")
                //+ (exhaustOpen ? "" : " / Exhaust blocked")).withStyle(exhaustOpen ? ChatFormatting.AQUA : ChatFormatting.RED));

            tooltip.add(Component.translatable(
                            CreateIndustrial.MODID + ".blast_furnace.tooltip.flux_and_slag",
                            fluxCharges,
                            slagAmountMb,
                            capacity())
                    .withStyle(ChatFormatting.GRAY));



        var recipe=FurnaceRecipes.find(inventory.get(INPUT));
        if (recipe!=null) {
            Component status = !exhaustOpen ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.exaust_blocked")
                    : recipe.reduction() && !forcedDraft ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.needs_air_blast")
                    : recipe.reduction() && fluxCharges<recipe.charges() && !isFlux(inventory.get(FLUX)) ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.missing_flux")
                    : slagAmountMb+recipe.slagMb()>capacity() ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.tap_slag")
                    : amountMb+recipe.amountMb()>capacity() ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.slag_amount")
                    : metal!=MoltenMetal.NONE && metal!=recipe.metal() ? Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.drain_prev_metal")
                    : temperatureC<recipe.requiredTemperature() ?
                    Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.heating")
                    :
                    Component.translatable(CreateIndustrial.MODID + ".blast_furnace.tooltip.processing");
            tooltip.add(status.copy()
                    .withStyle(ChatFormatting.RED).withStyle(ChatFormatting.BOLD)
                    .append(Component.literal("  " +
                            Math.min(100, meltProgress * 100 / recipe.ticks()) + "%")
                            .withStyle(ChatFormatting.RED).withStyle(ChatFormatting.BOLD)));
        }
        return true;
    }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider lookup) {
        return saveWithoutMetadata(lookup);
    }

    public boolean isMolten() {
        return amountMb > 0 && metal != MoltenMetal.NONE && temperatureC >= metal.meltingPoint();
    }
    public boolean dangerouslyHot() {
        return assembled() && isMolten() && temperatureC >= FurnaceRules.HAZARD_C;
    }

    public BlockPos chamberPos() {
        Direction front = getBlockState().getValue(BlastFurnaceHatchBlock.FACING);
        BlockPos lower = worldPosition.relative(front.getOpposite(), scale().frontOffset());
        if (level != null && level.hasChunkAt(lower)) {
            BlockState state = level.getBlockState(lower);
            if (state.isAir() || state.is(CIBlocks.MOLTEN_SURFACE.get())) return lower;
        }
        return lower.above();
    }
    public boolean ownsSurface(BlockPos pos) {
        BlockPos center=chamberPos();int radius=large()?1:0;
        return pos.getY()==center.getY() && Math.abs(pos.getX()-center.getX())<=radius
                && Math.abs(pos.getZ()-center.getZ())<=radius;
    }

    public void removeSurfaces(ServerLevel level) {
        Direction front = getBlockState().getValue(BlastFurnaceHatchBlock.FACING);
        BlockPos lower = worldPosition.relative(front.getOpposite(), scale().frontOffset());
        int radius=large()?1:0;
        for (int y = 0; y < 2; y++) for(int x=-radius;x<=radius;x++) for(int z=-radius;z<=radius;z++) {
            BlockPos pos = lower.offset(x,y,z);
            if (level.hasChunkAt(pos) && level.getBlockState(pos).is(CIBlocks.MOLTEN_SURFACE.get()))
                level.removeBlock(pos,false);
        }
    }

    private void setBurning(ServerLevel level, boolean burning) {
        BlockState current = level.getBlockState(worldPosition);
        if (current.is(CIBlocks.BLAST_FURNACE_HATCH.get())
                && current.getValue(BlastFurnaceHatchBlock.LIT) != burning)
            level.setBlock(worldPosition,current.setValue(BlastFurnaceHatchBlock.LIT,burning),3);
    }

    /** Never force-load an adjacent chunk to display molten metal. */
    public void syncSurface(ServerLevel level) {
        BlockPos chamber = chamberPos();
        if (!level.hasChunkAt(chamber)) return;
        int fill = assembled() && isMolten() ? FurnaceRules.fillLevel(amountMb,capacity()) : 0;
        int radius=large()?1:0;
        for(int x=-radius;x<=radius;x++) for(int z=-radius;z<=radius;z++) {
        BlockPos surface=chamber.offset(x,0,z);
        if(!level.hasChunkAt(surface)) continue;
        BlockState current = level.getBlockState(surface);
        if (fill == 0) {
            if (current.is(CIBlocks.MOLTEN_SURFACE.get())) level.removeBlock(surface, false);
            continue;
        }
        if (!current.isAir() && !current.is(CIBlocks.MOLTEN_SURFACE.get())) continue;
        BlockState next = CIBlocks.MOLTEN_SURFACE.get().defaultBlockState()
                .setValue(net.createindustrialteam.createindustrial.blocks.MoltenSurfaceBlock.METAL, metal)
                .setValue(net.createindustrialteam.createindustrial.blocks.MoltenSurfaceBlock.LEVEL, fill)
                .setValue(net.createindustrialteam.createindustrial.blocks.MoltenSurfaceBlock.SLAG,slagAmountMb>0);
        if (current != next) level.setBlock(surface, next, 3);
        level.scheduleTick(surface, CIBlocks.MOLTEN_SURFACE.get(), 100);
        }
    }

    public void assemblyChanged(ServerLevel level) {
        if (!assembled()) {
            burnTicks = 0;
            meltProgress = 0;
            removeSurfaces(level);
            setBurning(level,false);
        }
        syncSurface(level);
        setChanged();
    }

    public static void tick(Level level, BlockPos pos, BlockState state, BlastFurnaceBlockEntity furnace) {
        if (!(level instanceof ServerLevel server)) return;
        if (!furnace.assembled()) {
            furnace.temperatureC = FurnaceRules.nextTemperature(furnace.temperatureC,false,level.getGameTime(),false,furnace.large(),true);
            furnace.burnTicks = 0;
            furnace.meltProgress = 0;
            if (level.getGameTime() % 20 == 0) { furnace.removeSurfaces(server); furnace.setBurning(server,false); furnace.setChanged(); }
            return;
        }
        // Paused while neighboring chunks are unloaded; never manufacture items
        // from an unverified or half-loaded structure.
        if (!(furnace.large() ? LARGE_STRUCTURE : SMALL_STRUCTURE).regionLoaded(server, pos)) return;
        if (level.getGameTime() % 20 == 0 && !MachineRegistry.verifyController(server, pos)) return;
        if(level.getGameTime()%10==0) furnace.updateDraft(server);

        boolean burning = furnace.burnTicks > 0;
        if (!burning && furnace.canBurnNewFuel()) {
            ItemStack fuel = furnace.inventory.get(FUEL);
            int ticks = furnace.defaultFuelTicks(fuel);
            if (ticks > 0) {
                furnace.burnTicks = ticks;
                fuel.shrink(1);
                furnace.setChanged();
                burning = true;
            }
        }
        if (burning) furnace.burnTicks--;
        furnace.setBurning(server,burning);
        int oldTemp = furnace.temperatureC;
        furnace.temperatureC = FurnaceRules.nextTemperature(oldTemp,burning,level.getGameTime(),furnace.forcedDraft,furnace.large(),furnace.exhaustOpen);

        FurnaceRecipes.MeltRecipe recipe = FurnaceRecipes.find(furnace.inventory.get(INPUT));
        String inputId=recipe==null ? "" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(recipe.input()).toString();
        if(!inputId.equals(furnace.processingItem)) { furnace.meltProgress=0;furnace.processingItem=inputId; }
        if(recipe!=null && recipe.reduction() && furnace.fluxCharges<recipe.charges()
                && furnace.temperatureC>=recipe.requiredTemperature() && furnace.forcedDraft && furnace.exhaustOpen
                && isFlux(furnace.inventory.get(FLUX)) && furnace.fluxCharges+FurnaceRules.FLUX_CHARGES<=64) {
            furnace.inventory.get(FLUX).shrink(1);
            furnace.fluxCharges+=FurnaceRules.FLUX_CHARGES;
            furnace.setChanged();
        }
        if (furnace.canMelt(recipe)) {
            furnace.meltProgress++;
            if (furnace.meltProgress >= recipe.ticks()) {
                furnace.inventory.get(INPUT).shrink(1);
                furnace.meltProgress = 0;
                furnace.metal = recipe.metal();
                furnace.amountMb += recipe.amountMb();
                if(recipe.reduction()) { furnace.fluxCharges-=recipe.charges();furnace.slagAmountMb+=recipe.slagMb(); }
                furnace.temperatureC=Math.max(recipe.metal().meltingPoint(),furnace.temperatureC-recipe.charges()*8);
                furnace.setChanged();
                furnace.syncSurface(server);
                server.sendParticles(ParticleTypes.LAVA, furnace.chamberPos().getX() + .5,
                        furnace.chamberPos().getY() + .55, furnace.chamberPos().getZ() + .5,
                        3, .22, .06, .22, .005);
            }
        }

        if (burning && level.getGameTime() % 100 == 0) {
            server.playSound(null, pos, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS,
                    .22f, .94f + server.random.nextFloat() * .1f);
        }
        if (burning && level.getGameTime() % 8 == 0) {
            BlockPos plume = pos.above(furnace.large() ? 6 : 2)
                    .relative(state.getValue(BlastFurnaceHatchBlock.FACING).getOpposite(), furnace.scale().frontOffset());
            // World-side plume, eight times denser than the original subtle smoke.
            int smoke = net.createindustrialteam.createindustrial.Config.BLAST_SMOKE.get();
            if (smoke > 0) server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    plume.getX() + .5, plume.getY() + .2, plume.getZ() + .5,
                    smoke, .32, .35, .32, .025);
            if (level.getGameTime() % 24 == 0)
                server.sendParticles(ParticleTypes.LARGE_SMOKE,
                        plume.getX() + .5, plume.getY() + .45, plume.getZ() + .5,
                        5, .28, .20, .28, .012);
        }
        if (furnace.isMolten() && level.getGameTime() % 26 == 0) {
            BlockPos chamber = furnace.chamberPos();
            server.sendParticles(ParticleTypes.SMOKE,
                    chamber.getX() + .5, chamber.getY() + .8, chamber.getZ() + .5,
                    1, .10, .03, .10, .008);
        }
        if (level.getGameTime() % 40 == 0) furnace.syncSurface(server);
        if (level.getGameTime() % 20 == 0) {
            furnace.setChanged();

            // Client goggles read the real server temperature and molten tank.
            server.sendBlockUpdated(pos,server.getBlockState(pos),server.getBlockState(pos),3);
        }
    }

    private static int defaultFuelTicks(ItemStack stack) {
        if (stack.is(Items.COAL_BLOCK)) return 14400;
        if (stack.is(Items.BLAZE_ROD)) return 2400;
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        return 0;
    }

    private boolean canBurnNewFuel() {
        if(!exhaustOpen || defaultFuelTicks(inventory.get(FUEL))<=0) return false;
        var recipe=FurnaceRecipes.find(inventory.get(INPUT));
        int target=forcedDraft ? FurnaceRules.MAX_C : FurnaceRules.NATURAL_DRAFT_MAX_C;
        if(recipe!=null && (slagAmountMb+recipe.slagMb()>capacity() || amountMb+recipe.amountMb()>capacity()
                || (metal!=MoltenMetal.NONE && metal!=recipe.metal()))) return false;
        return temperatureC<target-30 || (amountMb>0 && temperatureC<metal.meltingPoint()+40);
    }

    private boolean canMelt(FurnaceRecipes.MeltRecipe recipe) {
        return recipe != null && exhaustOpen && temperatureC >= recipe.requiredTemperature()
                && (!recipe.reduction() || (forcedDraft && fluxCharges>=recipe.charges()))
                && slagAmountMb+recipe.slagMb()<=capacity()
                && FurnaceRules.canAccept(amountMb, recipe.amountMb(),
                metal == MoltenMetal.NONE || metal == recipe.metal(),capacity());
    }

    /** Hot blast enters through the controller face; no forced chunk loads or airflow through blocks. */
    public void updateDraft(ServerLevel server) {
        forcedDraft=false;
        Direction front=getBlockState().getValue(BlastFurnaceHatchBlock.FACING);
        for(int distance=1;distance<=4;distance++) {
            BlockPos at=worldPosition.relative(front,distance);
            if(!server.hasChunkAt(at)) break;
            if(server.getBlockEntity(at) instanceof com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity fan) {
                forcedDraft=Math.abs(fan.getSpeed())>=64 && fan.getAirFlowDirection()==front.getOpposite();
                break;
            }
            if(!server.getBlockState(at).getCollisionShape(server,at).isEmpty()) break;
        }
        BlockPos center=worldPosition.relative(front.getOpposite(),scale().frontOffset());
        exhaustOpen=true;
        int outlet=large() ? 6 : 2;
        for(int y=outlet;y<=outlet+2;y++) {
            BlockPos at=center.above(y);
            if(!server.hasChunkAt(at) || !server.getBlockState(at).getCollisionShape(server,at).isEmpty()) { exhaustOpen=false;break; }
        }
    }

    /** Called only from the validated, server-side menu button. */
    public boolean castIngot() {
        if (!assembled() || level == null || level.isClientSide() || metal == MoltenMetal.NONE
                || !FurnaceRules.canCast(amountMb, temperatureC, metal.meltingPoint())) return false;
        ItemStack out = inventory.get(OUTPUT);
        if (!out.isEmpty() && (!out.is(metal.castItem()) || out.getCount() >= out.getMaxStackSize())) return false;
        if (out.isEmpty()) inventory.set(OUTPUT, new ItemStack(metal.castItem()));
        else out.grow(1);
        amountMb -= FurnaceRules.INGOT_MB;
        if (amountMb == 0) metal = MoltenMetal.NONE;
        syncSurface((ServerLevel) level);
        setChanged();
        return true;
    }

    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.saveAdditional(tag, lookup);
        ContainerHelper.saveAllItems(tag, inventory, lookup);
        tag.putInt("AmountMb", amountMb);
        tag.putString("Metal", metal.getSerializedName());
        tag.putInt("TemperatureC", temperatureC);
        tag.putInt("BurnTicks", burnTicks);
        tag.putInt("MeltProgress", meltProgress);
        tag.putString("ProcessingItem",processingItem);
        tag.putInt("SlagMb",slagAmountMb);
        tag.putInt("FluxCharges",fluxCharges);
        tag.putBoolean("ForcedDraft",forcedDraft);
        tag.putBoolean("ExhaustOpen",exhaustOpen);
    }

    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider lookup) {
        super.loadAdditional(tag, lookup);
        for (int i = 0; i < inventory.size(); i++) inventory.set(i, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, inventory, lookup);
        amountMb = Math.max(0, Math.min(capacity(), tag.getInt("AmountMb")));
        metal = amountMb == 0 ? MoltenMetal.NONE : MoltenMetal.byId(tag.getString("Metal"));
        if (metal == MoltenMetal.NONE) amountMb = 0;
        temperatureC = Math.clamp(tag.getInt("TemperatureC"), FurnaceRules.AMBIENT_C, FurnaceRules.MAX_C);
        burnTicks = Math.clamp(tag.getInt("BurnTicks"), 0, 14400);
        meltProgress = Math.clamp(tag.getInt("MeltProgress"), 0, FurnaceRules.MAX_PROCESS_TICKS);
        processingItem=tag.contains("ProcessingItem") ? tag.getString("ProcessingItem")
                : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(inventory.get(INPUT).getItem()).toString();
        slagAmountMb=Math.max(0,Math.min(capacity(),tag.getInt("SlagMb")));
        fluxCharges= Math.clamp(tag.getInt("FluxCharges"), 0, 64);
        forcedDraft=tag.getBoolean("ForcedDraft");
        exhaustOpen=!tag.contains("ExhaustOpen") || tag.getBoolean("ExhaustOpen");
    }

    @Override public int getContainerSize() { return inventory.size(); }
    @Override public boolean isEmpty() { return inventory.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return inventory.get(slot); }
    @Override public ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(inventory, slot, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        ItemStack taken = ContainerHelper.takeItem(inventory, slot);
        if (!taken.isEmpty()) setChanged();
        return taken;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) { return Container.stillValidBlockEntity(this, player); }
    @Override public void clearContent() { for (int i = 0; i < inventory.size(); i++) inventory.set(i, ItemStack.EMPTY); setChanged(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return switch (slot) {
            case INPUT -> FurnaceRecipes.find(stack) != null;
            case FUEL -> defaultFuelTicks(stack) > 0;
            case FLUX -> isFlux(stack);
            default -> false;
        };
    }
    @Override public int[] getSlotsForFace(Direction side) {
        return automationAvailable() ? AUTOMATION_SLOTS : NO_AUTOMATION_SLOTS;
    }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return automationCanWrite() && slot != OUTPUT && canPlaceItem(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return automationAvailable() && slot == OUTPUT;
    }
}
