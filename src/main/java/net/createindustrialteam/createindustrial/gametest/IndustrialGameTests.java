package net.createindustrialteam.createindustrial.gametest;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.createindustrialteam.createindustrial.CIBlocks;
import net.createindustrialteam.createindustrial.CIItems;
import net.createindustrialteam.createindustrial.blocks.*;
import net.createindustrialteam.createindustrial.foundry.*;
import net.createindustrialteam.createindustrial.items.*;
import net.createindustrialteam.createindustrial.multiblock.*;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceLayout;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.BlastFurnaceMultiblock;
import net.createindustrialteam.createindustrial.multiblock.BlastFurnace.LargeBlastFurnaceLayout;
import net.createindustrialteam.createindustrial.network.WelderClickRequest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Real registry, item-hook, block-entity and world-tick tests. Run with runGameTestServer. */
@GameTestHolder(CreateIndustrial.MODID)
@PrefixGameTestTemplate(false)
public final class IndustrialGameTests {
    private static String status(BlastFurnaceBlockEntity f) {
        var center=f.getBlockPos().relative(f.getBlockState().getValue(BlastFurnaceHatchBlock.FACING).getOpposite(),f.scale().frontOffset());
        String flue="";
        for(int y=(f.large()?6:2);y<=(f.large()?8:4);y++) flue+=" "+y+":"+f.getLevel().getBlockState(center.above(y));
        return " [assembled="+f.assembled()+", scale="+f.scale()+", heat="+f.temperature()+", amount="+f.amount()
                +", slag="+f.slagAmount()+", flux="+f.fluxCharges()+", progress="+f.progress()+", blast="+f.forcedDraft()
                +", exhaust="+f.exhaustOpen()+", input="+f.getItem(BlastFurnaceBlockEntity.INPUT)+", fuel="+f.getItem(BlastFurnaceBlockEntity.FUEL)+", flue="+flue+"]";
    }
    private static void heat(BlastFurnaceBlockEntity furnace, ServerLevel level, int temperature) {
        var tag=furnace.saveWithoutMetadata(level.registryAccess());tag.putInt("TemperatureC",temperature);
        furnace.loadWithComponents(tag,level.registryAccess());
    }
    private static void blast(GameTestHelper h, BlockPos hatch) {
        var level=h.getLevel();
        Direction front=level.getBlockState(hatch).getValue(BlastFurnaceHatchBlock.FACING);
        BlockPos fanPos=hatch.relative(front,2), motorPos=fanPos.relative(front);
        level.setBlock(hatch.relative(front),Blocks.AIR.defaultBlockState(),3);
        level.setBlock(fanPos,com.simibubi.create.AllBlocks.ENCASED_FAN.getDefaultState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,front.getOpposite()),3);
        level.setBlock(motorPos,com.simibubi.create.AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(
                net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING,front.getOpposite()),3);
        var motor=(com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity)level.getBlockEntity(motorPos);
        motor.generatedSpeed.setValue(128);motor.updateGeneratedRotation();
        h.runAfterDelay(5,()->{
            var fan=(com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity)level.getBlockEntity(fanPos);
            if(fan.getAirFlowDirection()!=front.getOpposite()) { motor.generatedSpeed.setValue(-128);motor.updateGeneratedRotation(); }
        });
    }
    private static BlockPos build(GameTestHelper h, Direction facing, boolean hollow) {
        ServerLevel level=h.getLevel();
        BlockPos base=h.absolutePos(new BlockPos(4,2,4));
        for (int y=0;y<4;y++) for (int z=-1;z<=1;z++) for (int x=-1;x<=1;x++)
            level.setBlock(base.offset(x,y,z),Blocks.AIR.defaultBlockState(),3);
        for (int y=0;y<4;y++) for (int z=-1;z<=1;z++) for (int x=-1;x<=1;x++) {
            var cell= BlastFurnaceLayout.at(x,y,z,facing.getStepX(),facing.getStepZ());
            if (hollow && x==0 && y==1 && z==0) continue;
            if (cell==BlastFurnaceLayout.Cell.FIRECLAY)
                level.setBlock(base.offset(x,y,z),CIBlocks.REFRACTORY_BRICKS.get().defaultBlockState(),3);
            else if (cell==BlastFurnaceLayout.Cell.HATCH)
                level.setBlock(base.offset(x,y,z),CIBlocks.BLAST_FURNACE_HATCH.get().defaultBlockState()
                        .setValue(BlastFurnaceHatchBlock.FACING,facing),3);
        }
        return base.above().relative(facing);
    }
    /** Test the 5x5x7 blueprint exactly; its four-row foundation is not padded with bricks. */
    private static BlockPos buildBig(GameTestHelper h, Direction facing) {
        ServerLevel level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(4,2,4));
        for (int y=0; y<7; y++) for (int x=-2; x<=2; x++) for (int z=-2; z<=2; z++)
            level.setBlock(base.offset(x,y,z), Blocks.AIR.defaultBlockState(),3);
        for (int y=0; y<7; y++) for (int x=-2; x<=2; x++) for (int z=-2; z<=2; z++) {
            char cell = LargeBlastFurnaceLayout.at(x,y,z,facing.getStepX(),facing.getStepZ());
            if (cell == 'C')
                level.setBlock(base.offset(x,y,z),CIBlocks.BLAST_FURNACE_HATCH.get().defaultBlockState()
                        .setValue(BlastFurnaceHatchBlock.FACING,facing),3);
            else if (cell != '.')
                level.setBlock(base.offset(x,y,z),CIBlocks.REFRACTORY_BRICKS.get().defaultBlockState(),3);
        }
        return base.above().relative(facing,2);
    }

    private static boolean formed(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getValue(BlastFurnaceHatchBlock.ASSEMBLED);
    }
    private static FakePlayer player(GameTestHelper h, BlockPos target) {
        FakePlayer player=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"FactoryTest"));
        player.getAbilities().mayBuild=true;
        player.getAbilities().instabuild=false;
        player.setPos(target.getX()+.5,target.getY(),target.getZ()+2.5);
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(CIItems.WELDER.get()));
        return player;
    }
    private static InteractionResult click(FakePlayer p, InteractionHand hand, BlockPos pos) {
        p.setPos(pos.getX()+.5,pos.getY(),pos.getZ()+2.5);
        p.getCooldowns().removeCooldown(CIItems.WELDER.get());
        UseOnContext context=new UseOnContext(p,hand,
                new BlockHitResult(Vec3.atCenterOf(pos),Direction.SOUTH,pos,false));
        return p.getItemInHand(hand).getItem().onItemUseFirst(p.getItemInHand(hand),context);
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void allOrientations(GameTestHelper h) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos hatch=build(h,direction,false);
            h.assertTrue(MachineRegistry.tryAssembleAt(h.getLevel(),hatch),"29-brick shape must assemble: "+direction);
            h.assertTrue(formed(h.getLevel(),hatch),"assembled state missing");
            h.assertTrue(MachineRegistry.tryDisassembleAt(h.getLevel(),hatch),"cannot disassemble");
            hatch=build(h,direction,true);
            h.assertTrue(MachineRegistry.tryAssembleAt(h.getLevel(),hatch),"28-brick hollow shape must assemble");
            MachineRegistry.tryDisassembleAt(h.getLevel(),hatch);
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=120)
    public static void largeFurnaceAllOrientations(GameTestHelper h) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos hatch = buildBig(h,direction);
            h.assertTrue(MachineRegistry.tryAssembleAt(h.getLevel(),hatch),
                    "large 7-layer blueprint failed " + direction);
            h.assertTrue(h.getLevel().getBlockState(hatch).getValue(BlastFurnaceHatchBlock.SCALE)
                    == FurnaceScale.LARGE,"large variant not saved on hatch");
            h.assertTrue(MachineRegistry.tryDisassembleAt(h.getLevel(),hatch),
                    "large cannot release " + direction);
            h.assertTrue(!formed(h.getLevel(),hatch),"large kept assembled marker");
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void actualItemHookAndUndo(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        FakePlayer p=player(h,hatch);
        h.assertTrue(click(p,InteractionHand.MAIN_HAND,hatch)==InteractionResult.SUCCESS,"early hook not consumed");
        h.assertTrue(formed(h.getLevel(),hatch),"real Welder click did not assemble");
        h.assertTrue(p.getMainHandItem().getDamageValue()==1,"charge must be paid once");
        click(p,InteractionHand.MAIN_HAND,hatch);
        h.assertTrue(p.getMainHandItem().getDamageValue()==1,"already formed must not spend durability");
        p.setShiftKeyDown(true);
        click(p,InteractionHand.MAIN_HAND,hatch);
        h.assertTrue(!formed(h.getLevel(),hatch),"sneak Welder click did not undo");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void serverboundWelderClick(GameTestHelper h) {
        BlockPos hatch = build(h, Direction.SOUTH, false);
        FakePlayer user = player(h, hatch);
        // The fake player's eye line must actually see the hatch for the
        // serverbound request's anti-through-wall validation to accept it.
        user.setPos(hatch.getX() + .5, hatch.getY() - 1.1, hatch.getZ() + 2.5);
        var click = new net.createindustrialteam.createindustrial.network.WelderClickRequest(
                0, hatch, Direction.SOUTH,
                Vec3.atCenterOf(hatch).add(0, 0, 0.5), false, false, false);
        net.createindustrialteam.createindustrial.network.WelderClickRequest.apply(user, click);
        h.assertTrue(formed(h.getLevel(), hatch), "serverbound right click did not assemble");
        user.setShiftKeyDown(false);
        // The new packet carries the intended action even if the crouch state
        // arrives a tick after the click packet in real multiplayer.
        var undo = new WelderClickRequest(0, hatch, Direction.SOUTH,
                Vec3.atCenterOf(hatch).add(0, 0, 0.5), false, false, true);
        net.createindustrialteam.createindustrial.network.WelderClickRequest.apply(user, undo);
        h.assertTrue(!formed(h.getLevel(), hatch), "serverbound sneak click did not disassemble");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void offhandAndProtectedPlayer(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        FakePlayer p=player(h,hatch);
        p.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(CIItems.WELDER.get()));
        p.getAbilities().mayBuild=false;
        click(p,InteractionHand.OFF_HAND,hatch);
        h.assertTrue(!formed(h.getLevel(),hatch),"no-build player must not assemble");
        p.getAbilities().mayBuild=true;
        click(p,InteractionHand.OFF_HAND,hatch);
        h.assertTrue(formed(h.getLevel(),hatch),"offhand weld failed");
        h.assertTrue(p.getOffhandItem().getDamageValue()==1,"wrong hand charged");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void selectionUsesWholeBox(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        BlockPos first=h.absolutePos(new BlockPos(2,1,2));
        BlockPos second=h.absolutePos(new BlockPos(6,6,6));
        h.getLevel().setBlock(first,Blocks.STONE.defaultBlockState(),3);
        h.getLevel().setBlock(second,Blocks.STONE.defaultBlockState(),3);
        FakePlayer p=player(h,first);
        click(p,InteractionHand.MAIN_HAND,first);
        h.assertTrue(!formed(h.getLevel(),hatch),"click 1 must not form an unrelated machine");
        h.assertTrue(WeldSelection.first(p.getMainHandItem(),h.getLevel().dimension().location().toString(),
                h.getLevel().getGameTime()).equals(first),"first corner not saved");
        click(p,InteractionHand.MAIN_HAND,second);
        h.assertTrue(formed(h.getLevel(),hatch),"outside corner blocks must select the enclosed furnace");
        h.assertTrue(p.getMainHandItem().getDamageValue()==1,"region charged incorrectly");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void missingBrickAndMining(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        BlockPos top=h.absolutePos(new BlockPos(4,5,3));
        ItemStack pickaxe = Items.IRON_PICKAXE.getDefaultInstance();
        h.assertTrue(pickaxe.isCorrectToolForDrops(h.getLevel().getBlockState(top)),
                "a pickaxe should harvest the refractory casing");
        h.assertTrue(pickaxe.isCorrectToolForDrops(h.getLevel().getBlockState(hatch)),
                "a pickaxe should harvest the furnace hatch");
        h.getLevel().destroyBlock(top,false);
        h.assertTrue(!MachineRegistry.tryAssembleAt(h.getLevel(),hatch),"incomplete furnace formed");
        var inspection=new BlastFurnaceMultiblock().inspect(h.getLevel(),hatch);
        h.assertTrue(inspection.missing().contains(top),"missing-block preview does not identify the gap");
        h.getLevel().setBlock(top,CIBlocks.REFRACTORY_BRICKS.get().defaultBlockState(),3);
        h.assertTrue(MachineRegistry.tryAssembleAt(h.getLevel(),hatch),"repaired shape failed");
        h.getLevel().destroyBlock(top,false);
        h.assertTrue(!formed(h.getLevel(),hatch),"mining a part left a ghost assembly");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void inwardHatchAutoOrients(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        h.getLevel().setBlock(hatch,h.getLevel().getBlockState(hatch).setValue(BlastFurnaceHatchBlock.FACING,Direction.NORTH),3);
        FakePlayer p=player(h,hatch);
        click(p,InteractionHand.MAIN_HAND,hatch);
        h.assertTrue(formed(h.getLevel(),hatch),"inward hatch did not recover");
        h.assertTrue(h.getLevel().getBlockState(hatch).getValue(BlastFurnaceHatchBlock.FACING)==Direction.SOUTH,"hatch not turned outward");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=850)
    public static void meltingCastingAndSurface(GameTestHelper h) {
        BlockPos hatch=buildBig(h,Direction.SOUTH);
        MachineRegistry.tryAssembleAt(h.getLevel(),hatch);
        var furnace=(BlastFurnaceBlockEntity)h.getLevel().getBlockEntity(hatch);
        furnace.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Items.RAW_COPPER));
        furnace.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.COAL));
        furnace.setItem(BlastFurnaceBlockEntity.FLUX,new ItemStack(Items.CALCITE));
        blast(h,hatch);
        h.runAfterDelay(650,()->{
            h.assertTrue(furnace.amount()==FurnaceRules.INGOT_MB,"one raw copper did not melt into 144 mB"+status(furnace));
            h.assertTrue(furnace.isMolten(),"metal is not hot");
            h.assertTrue(h.getLevel().getBlockState(furnace.chamberPos()).is(CIBlocks.MOLTEN_SURFACE.get()),"molten surface absent");
            h.assertTrue(h.getLevel().getBlockState(hatch).getValue(BlastFurnaceHatchBlock.LIT),"burning hatch is not lit");
            h.assertTrue(furnace.castIngot(),"casting failed");
            h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.OUTPUT).is(Items.COPPER_INGOT),"wrong cast output");
            h.assertTrue(furnace.amount()==0,"casting duplicated metal");
            h.assertTrue(!h.getLevel().getBlockState(furnace.chamberPos()).is(CIBlocks.MOLTEN_SURFACE.get()),"empty pool not removed");
            h.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void automationCapability(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,false);
        h.assertTrue(MachineRegistry.tryAssembleAt(h.getLevel(),hatch),"small assembly failed");
        var top=h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,hatch,Direction.UP);
        var bottom=h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK,hatch,Direction.DOWN);
        h.assertTrue(top!=null && bottom!=null,"controller item inlet not exposed");
        h.assertTrue(top.insertItem(0,new ItemStack(Items.RAW_IRON),false).isEmpty(),
                "raw item insertion failed");
        h.assertTrue(top.insertItem(1,new ItemStack(Items.COAL),false).isEmpty(),
                "coal insertion via input slot 1 failed");
        h.assertTrue(bottom.extractItem(0,1,false).isEmpty(),
                "small furnace leaked an output on its hatch");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=120)
    public static void smallFurnaceAnyFaceFunnelAndPipe(GameTestHelper h) {
        BlockPos hatch = build(h, Direction.SOUTH, false);
        ServerLevel level = h.getLevel();
        BlockPos brick = hatch.relative(Direction.EAST);
        h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, brick, Direction.EAST) == null,
                "Unassembled fireclay leaked a machine inventory");
        h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "small assembly failed");
        h.assertTrue(level.getBlockState(brick).is(CIBlocks.REFRACTORY_BRICKS.get()),
                "Assembling changed the brick into a dedicated port");
        // Every material face is accessible, not only an old canonical port position.
        int brickCount = 0;
        for (BlockPos casing : new BlastFurnaceMultiblock(FurnaceScale.SMALL).outlineMembers(level, hatch)) {
            if (!level.getBlockState(casing).is(CIBlocks.REFRACTORY_BRICKS.get())) continue;
            brickCount++;
            for (Direction side : Direction.values()) {
                h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, casing, side) != null,
                        "Small furnace casing missing item connection at " + casing + " on " + side);
                h.assertTrue(level.getCapability(Capabilities.FluidHandler.BLOCK, casing, side) != null,
                        "Small furnace casing missing pipe connection at " + casing + " on " + side);
            }
        }
        h.assertTrue(brickCount >= 20, "Small furnace has too few active brick faces");
        for (Direction side : Direction.values()) {
            var items = level.getCapability(Capabilities.ItemHandler.BLOCK, brick, side);
            var fluid = level.getCapability(Capabilities.FluidHandler.BLOCK, brick, side);
            h.assertTrue(items != null && fluid != null,
                    "A Create funnel or pipe cannot access casing from " + side);
        }
        var item = level.getCapability(Capabilities.ItemHandler.BLOCK, brick, Direction.NORTH);
        h.assertTrue(item.getSlots() == 4, "Shared handler did not expose input, fuel, flux and output");
        h.assertTrue(item.insertItem(0, new ItemStack(Items.RAW_IRON), true).isEmpty(),
                "Input item simulation rejected valid ore");
        var furnace = (BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.INPUT).isEmpty(),
                "Simulated insertion modified furnace");
        h.assertTrue(item.insertItem(0, new ItemStack(Items.RAW_IRON), false).isEmpty(), "ore rejected");
        h.assertTrue(item.insertItem(1, new ItemStack(Items.COAL), false).isEmpty(), "fuel rejected");
        h.assertTrue(item.insertItem(3, new ItemStack(Items.IRON_INGOT), false).getCount() == 1,
                "Output slot accepted input items");
        h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.FUEL).is(Items.COAL), "fuel not stored");
        // Same furnace inventory on a completely different face (no ghost copy).
        var controller = level.getCapability(Capabilities.ItemHandler.BLOCK, hatch, Direction.UP);
        h.assertTrue(controller != null && controller.getStackInSlot(0).is(Items.RAW_IRON),
                "Controller does not expose shared backing inventory");
        h.assertTrue(MachineRegistry.tryDisassembleAt(level, hatch), "small unweld failed");
        h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, brick, Direction.EAST) == null
                && level.getCapability(Capabilities.FluidHandler.BLOCK, hatch, Direction.UP) == null,
                "Capability cache survived disassembly");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=140)
    public static void bigFurnaceEveryCasingFaceAndTransfer(GameTestHelper h) {
        BlockPos hatch = buildBig(h, Direction.SOUTH);
        ServerLevel level = h.getLevel();
        h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "large furnace assembly failed");
        var machine = (BlastFurnaceBlockEntity) level.getBlockEntity(hatch);
        heat(machine, level, 1700);
        var structure = new BlastFurnaceMultiblock(FurnaceScale.LARGE);
        int casings = 0;
        for (BlockPos at : structure.outlineMembers(level, hatch)) {
            if (!level.getBlockState(at).is(CIBlocks.REFRACTORY_BRICKS.get())) continue;
            casings++;
            for (Direction side : Direction.values()) {
                h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, at, side) != null,
                        "Casing item capability missing from " + side + " at " + at);
                h.assertTrue(level.getCapability(Capabilities.FluidHandler.BLOCK, at, side) != null,
                        "Casing fluid capability missing from " + side + " at " + at);
            }
        }
        h.assertTrue(casings > 35, "Missing large furnace casing positions");
        // Four arbitrary former port spots must also remain ordinary fireclay.
        var legacy = BlastFurnaceMultiblock.legacyPortPositions(hatch, Direction.SOUTH, FurnaceScale.LARGE);
        for (BlockPos at : legacy.values())
            h.assertTrue(level.getBlockState(at).is(CIBlocks.REFRACTORY_BRICKS.get()), "Old port spawned");
        var item = level.getCapability(Capabilities.ItemHandler.BLOCK, hatch, Direction.DOWN);
        h.assertTrue(item.insertItem(0,new ItemStack(Items.RAW_COPPER),false).isEmpty(), "funnel insertion failed");
        h.assertTrue(item.insertItem(1,new ItemStack(Items.COAL),false).isEmpty(), "fuel insertion failed");
        h.assertTrue(machine.getItem(BlastFurnaceBlockEntity.INPUT).is(Items.RAW_COPPER), "not same inventory");
        BlockPos brick = legacy.get(PortMode.ITEM_OUT);
        var pipe = level.getCapability(Capabilities.FluidHandler.BLOCK,brick,Direction.EAST);
        var otherPipe = level.getCapability(Capabilities.FluidHandler.BLOCK,hatch,Direction.WEST);
        var copper = new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.COPPER.get(),288);
        h.assertTrue(pipe.fill(copper,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE)==288 && machine.amount()==0,
                "Simulated pipe fill mutated storage");
        h.assertTrue(pipe.fill(copper,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE)==288, "pipe fill failed");
        h.assertTrue(otherPipe.getFluidInTank(0).getAmount()==288,"other face saw different tank");
        h.assertTrue(otherPipe.drain(144,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE).getAmount()==144 && machine.amount()==288,
                "Simulated pipe drain mutated metal");
        h.assertTrue(otherPipe.drain(144,net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).getAmount()==144 && machine.amount()==144,
                "pipe drain failed");
        h.assertTrue(item.extractItem(0,64,false).isEmpty(),"ore slot allowed extraction");
        var output = level.getCapability(Capabilities.ItemHandler.BLOCK,brick,Direction.WEST);
        h.assertTrue(output.extractItem(3,1,true).is(Items.COPPER_INGOT) && machine.amount()==144,
                "simulated output should be side-effect free");
        h.assertTrue(output.extractItem(3,1,false).is(Items.COPPER_INGOT) && machine.amount()==0,
                "Output funnel failed to cast exactly one ingot");
        h.assertTrue(MachineRegistry.tryDisassembleAt(level,hatch),"big unweld failed");
        h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK,brick,Direction.WEST)==null,
                "Unformed casing still exposes furnace");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=140)
    public static void oldPortWorldMigratesToSeamlessBrickCasing(GameTestHelper h) {
        BlockPos hatch = buildBig(h,Direction.SOUTH);
        ServerLevel level = h.getLevel();
        h.assertTrue(MachineRegistry.tryAssembleAt(level,hatch),"legacy setup assembly failed");
        var legacy = BlastFurnaceMultiblock.legacyPortPositions(hatch,Direction.SOUTH,FurnaceScale.LARGE);
        for (var entry : legacy.entrySet()) {
            var at=entry.getValue();
            level.setBlock(at,CIBlocks.INDUSTRIAL_PORT.get().defaultBlockState()
                    .setValue(IndustrialPortBlock.MODE,entry.getKey()),3);
        }
        h.assertTrue(MachineRegistry.verifyController(level,hatch),"legacy ports invalidated assembled furnace");
        for (var at : legacy.values()) {
            h.assertTrue(level.getBlockState(at).is(CIBlocks.REFRACTORY_BRICKS.get()),
                    "V18 port was not migrated into a normal brick");
            h.assertTrue(level.getCapability(Capabilities.FluidHandler.BLOCK,at,Direction.UP)!=null,
                    "migrated casing missing fluid handler");
        }
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=1500)
    public static void storageBlockMeltingKeepsProgressAfterReload(GameTestHelper h) {
        BlockPos hatch=buildBig(h,Direction.SOUTH);
        var level=h.getLevel();
        h.assertTrue(MachineRegistry.tryAssembleAt(level,hatch),"large furnace failed");
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        furnace.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Blocks.COPPER_BLOCK));
        furnace.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.COAL,2));
        h.runAfterDelay(600,()->{
            var save=furnace.saveWithoutMetadata(level.registryAccess());
            int progress=save.getInt("MeltProgress");
            h.assertTrue(progress>FurnaceRules.PROCESS_TICKS,"block melt did not progress beyond ingot duration"+status(furnace));
            furnace.loadWithComponents(save,level.registryAccess());
            h.assertTrue(furnace.saveWithoutMetadata(level.registryAccess()).getInt("MeltProgress")==progress,
                    "reload truncated long block-processing progress");
        });
        h.runAfterDelay(1350,()->{
            h.assertTrue(furnace.amount()==FurnaceRules.INGOT_MB*9,
                    "one copper block did not yield exactly nine ingots of fluid" + status(furnace));
            h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.INPUT).isEmpty(),"melt did not consume its block");
            h.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=1900)
    public static void realOreReductionInBothFurnaceSizes(GameTestHelper h) {
        BlockPos small=build(h,Direction.SOUTH,true);
        MachineRegistry.tryAssembleAt(h.getLevel(),small);
        var first=(BlastFurnaceBlockEntity)h.getLevel().getBlockEntity(small);
        first.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Items.RAW_IRON));
        first.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.COAL_BLOCK));
        first.setItem(BlastFurnaceBlockEntity.FLUX,new ItemStack(Items.CALCITE));
        blast(h,small);
        h.runAfterDelay(700,()->{
            h.assertTrue(first.forcedDraft(),"Create motor/fan did not deliver a real air blast");
            h.assertTrue(first.metal()==MoltenMetal.IRON && first.amount()==144,"small raw iron must reduce to molten iron");
            h.assertTrue(first.slagAmount()==36 && first.fluxCharges()==15,"small slag/flux mass balance");
            var simulatedIngot = first.itemAutomation().extractItem(3, 1, true);
            h.assertTrue(simulatedIngot.is(Items.IRON_INGOT) && first.amount() == FurnaceRules.INGOT_MB,
                    "previewing the small furnace output must preserve the molten iron");
            var out=first.fluidAutomation();
            var simulate=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
            var execute=net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
            h.assertTrue(out.drain(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.SLAG.get(),36),simulate).getAmount()==36
                    && first.slagAmount()==36,"simulated slag tap mutated state");
            h.assertTrue(out.drain(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.SLAG.get(),36),execute).getAmount()==36,"slag cannot drain through a filtered fluid port");
            h.assertTrue(out.drain(144,execute).getAmount()==144 && first.amount()==0,"small metal tap did not conserve fluid");
            MachineRegistry.tryDisassembleAt(h.getLevel(),small);
            BlockPos big=buildBig(h,Direction.SOUTH);
            MachineRegistry.tryAssembleAt(h.getLevel(),big);
            var second=(BlastFurnaceBlockEntity)h.getLevel().getBlockEntity(big);
            second.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Items.RAW_IRON));
            second.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.CHARCOAL));
            second.setItem(BlastFurnaceBlockEntity.FLUX,new ItemStack(Items.CALCITE));
            blast(h,big);
            h.runAfterDelay(700,()->{
                h.assertTrue(second.capacity()==11520 && second.amount()==144 && second.slagAmount()==36,"large furnace reduction/capacity failed"+status(second));
                h.assertTrue(second.castIngot() && second.amount()==0,"large furnace iron casting failed");
                h.assertTrue(second.getItem(BlastFurnaceBlockEntity.OUTPUT).is(
                        Items.IRON_INGOT),"wrong reduced iron product");
                h.succeed();
            });
        });
    }

    @GameTest(template="empty",timeoutTicks=600)
    public static void airFluxAndExhaustAreRequired(GameTestHelper h) {
        BlockPos hatch=buildBig(h,Direction.SOUTH);var level=h.getLevel();
        MachineRegistry.tryAssembleAt(level,hatch);
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        heat(furnace,level,1700);
        furnace.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Items.RAW_IRON));
        furnace.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.COAL));
        h.runAfterDelay(120,()->{
            h.assertTrue(furnace.amount()==0 && furnace.progress()==0,"raw ore reduced without forced air");
            blast(h,hatch);
        });
        h.runAfterDelay(240,()->{
            h.assertTrue(furnace.forcedDraft() && furnace.amount()==0,"raw ore reduced without flux");
            furnace.setItem(BlastFurnaceBlockEntity.FLUX,new ItemStack(Items.CALCITE));
            level.setBlock(hatch.relative(Direction.NORTH,2).above(6),Blocks.STONE.defaultBlockState(),3);
            furnace.updateDraft(level);
        });
        h.runAfterDelay(370,()->{
            h.assertTrue(!furnace.exhaustOpen() && furnace.amount()==0,"sealed exhaust allowed reduction");
            level.removeBlock(hatch.relative(Direction.NORTH,2).above(6),false);
            furnace.updateDraft(level);
        });
        h.runAfterDelay(520,()->{
            h.assertTrue(furnace.amount()==144 && furnace.slagAmount()==36,"repaired air/flux/exhaust did not resume processing");
            h.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=400)
    public static void slagBackpressureAndReloadConserveMaterials(GameTestHelper h) {
        BlockPos hatch=buildBig(h,Direction.SOUTH);var level=h.getLevel();
        MachineRegistry.tryAssembleAt(level,hatch);
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        var tag=furnace.saveWithoutMetadata(level.registryAccess());tag.putInt("TemperatureC",1700);tag.putInt("SlagMb",furnace.capacity());
        furnace.loadWithComponents(tag,level.registryAccess());
        furnace.setItem(BlastFurnaceBlockEntity.INPUT,new ItemStack(Items.RAW_IRON));
        furnace.setItem(BlastFurnaceBlockEntity.FUEL,new ItemStack(Items.COAL));
        furnace.setItem(BlastFurnaceBlockEntity.FLUX,new ItemStack(Items.CALCITE));
        blast(h,hatch);
        h.runAfterDelay(150,()->{
            h.assertTrue(furnace.amount()==0 && furnace.getItem(BlastFurnaceBlockEntity.INPUT).getCount()==1,"full slag tank ate ore");
            var saved=furnace.saveWithoutMetadata(level.registryAccess());
            furnace.loadWithComponents(saved,level.registryAccess());
            h.assertTrue(furnace.slagAmount()==furnace.capacity(),"slag lost during NBT reload");
            furnace.drainSlag(20000,true);
        });
        h.runAfterDelay(320,()->{
            h.assertTrue(furnace.amount()==144 && furnace.slagAmount()==36,"slag tapping did not release backpressure"+status(furnace));h.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void tinyHotTransferDoesNotHeatWholeHearth(GameTestHelper h) {
        BlockPos hatch=buildBig(h,Direction.SOUTH);var level=h.getLevel();
        MachineRegistry.tryAssembleAt(level,hatch);
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        furnace.acceptMolten(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.IRON.get(),1),true);
        h.assertTrue(furnace.temperature()<30 && furnace.amount()==1,"one mB created an entire furnace worth of heat");
        h.assertTrue(furnace.drainMolten(1000,true).isEmpty(),"cold solidified metal flowed into a pipe");
        heat(furnace,level,1700);
        h.assertTrue(furnace.drainMolten(1000,true).getAmount()==1,"reheated transfer lost or duplicated metal");h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=80)
    public static void resizingCannotDeleteLargerHearthContents(GameTestHelper h) {
        BlockPos hatch=build(h,Direction.SOUTH,true);var level=h.getLevel();
        level.setBlock(hatch,level.getBlockState(hatch).setValue(BlastFurnaceHatchBlock.SCALE,FurnaceScale.LARGE),3);
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        var tag=furnace.saveWithoutMetadata(level.registryAccess());
        tag.putInt("AmountMb",5000);tag.putString("Metal","iron");
        furnace.loadWithComponents(tag,level.registryAccess());
        h.assertTrue(!MachineRegistry.tryAssembleAt(level,hatch),"smaller furnace accepted an oversized stored charge");
        h.assertTrue(furnace.amount()==5000 && furnace.scale()==FurnaceScale.LARGE,"failed resize destroyed stored metal");
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=180)
    public static void largeMoltenPoolPersistsAndBurnsAtItsEdges(GameTestHelper h) {
        var level=h.getLevel();BlockPos hatch=buildBig(h,Direction.SOUTH);
        MachineRegistry.tryAssembleAt(level,hatch);
        var furnace=(BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        heat(furnace,level,1700);
        furnace.acceptMolten(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.IRON.get(),1440),true);
        var zombie=h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE,new BlockPos(3,3,3));
        // Keep normal movement/collision ticking; NoAI mobs skip the movement path that calls entityInside.
        zombie.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).setBaseValue(0);
        zombie.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(Items.LEATHER_HELMET));
        var edge=furnace.chamberPos().offset(-1,0,-1);
        zombie.setNoGravity(false);zombie.setPos(edge.getX()+.5,edge.getY()+.05,edge.getZ()+.5);
        float initial=zombie.getHealth();
        h.runAfterDelay(30,()->h.assertTrue(zombie.getHealth()<initial,"edge of the large hot pool did not inflict burn damage"
                +status(furnace)+" zombie="+zombie.position()+" ticks="+zombie.tickCount+" invulnerable="+zombie.isInvulnerable()+" fire="+zombie.getRemainingFireTicks()));
        h.runAfterDelay(125,()->{
            var center=furnace.chamberPos();
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++)
                h.assertTrue(level.getBlockState(center.offset(x,0,z)).is(CIBlocks.MOLTEN_SURFACE.get()),"large pool was incorrectly removed as an orphan");
            MachineRegistry.tryDisassembleAt(level,hatch);
            for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++)
                h.assertTrue(!level.getBlockState(center.offset(x,0,z)).is(CIBlocks.MOLTEN_SURFACE.get()),"unwelding left a molten surface behind");
            h.succeed();
        });
    }

    /** Welding and deleting the weld from a normal side casing must work in every direction. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void welderAssembleUndoAndReweldFromCasing(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos hatch = build(h, facing, true);
            BlockPos casing = hatch.above();
            h.assertTrue(level.getBlockState(casing).is(CIBlocks.REFRACTORY_BRICKS.get()),
                    "test casing missing: " + facing);
            FakePlayer player = player(h, casing);
            // A stale first corner must not block direct assembly from casing.
            WeldSelection.begin(player.getMainHandItem(), hatch,
                    level.dimension().location().toString(), level.getGameTime());
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, false);
            h.assertTrue(formed(level, hatch), "Welder cannot assemble hollow hearth from casing: " + facing);
            h.assertTrue(WeldSelection.first(player.getMainHandItem(),
                    level.dimension().location().toString(), level.getGameTime()) == null,
                    "assembly left a stale Welder corner: " + facing);
            int durability = player.getMainHandItem().getDamageValue();
            h.assertTrue(durability == 1, "assembly used incorrect durability");
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, true);
            h.assertTrue(!formed(level, hatch), "Welder cannot remove weld from side casing: " + facing);
            h.assertTrue(player.getMainHandItem().getDamageValue() == durability,
                    "unwelding must not damage the Welder");
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, false);
            h.assertTrue(formed(level, hatch), "cannot reassemble after unwelding: " + facing);
            h.assertTrue(MachineRegistry.tryDisassembleAt(level, hatch), "cleanup failed: " + facing);
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=130)
    public static void welderLargeFurnaceUndoFromCasingInFourRotations(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockPos hatch = buildBig(h, facing);
            BlockPos casing = hatch.above();
            h.assertTrue(level.getBlockState(casing).is(CIBlocks.REFRACTORY_BRICKS.get()),
                    "large side casing missing: " + facing);
            FakePlayer player = player(h, casing);
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, false);
            h.assertTrue(formed(level, hatch), "Welder failed big furnace casing assembly: " + facing);
            h.assertTrue(level.getBlockState(hatch).getValue(BlastFurnaceHatchBlock.SCALE)
                    == FurnaceScale.LARGE, "wrong furnace scale from casing: " + facing);
            player.getAbilities().mayBuild = false;
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, true);
            h.assertTrue(formed(level, hatch), "unauthorized player removed a machine: " + facing);
            player.getAbilities().mayBuild = true;
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, true);
            h.assertTrue(!formed(level, hatch), "Welder could not remove big furnace weld: " + facing);
            WelderActions.use(player, InteractionHand.MAIN_HAND, casing, facing, false);
            h.assertTrue(formed(level, hatch), "Welder could not reassemble big furnace: " + facing);
            MachineRegistry.tryDisassembleAt(level, hatch);
        }
        h.succeed();
    }

    /** The furnace's own liquid-display blocks must not destroy its assembly. */
    @GameTest(template="empty",timeoutTicks=130)
    public static void smallMoltenHearthRemainsFormedAndUnwelds(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (boolean hollow : new boolean[]{true, false}) {
            BlockPos hatch = build(h, Direction.SOUTH, hollow);
            h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "small hearth assembly failed");
            BlastFurnaceBlockEntity furnace = (BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
            heat(furnace, level, 1700);
            h.assertTrue(furnace.acceptMolten(new net.neoforged.neoforge.fluids.FluidStack(
                    ModMoltenFluids.IRON.get(), 1440), true) == 1440, "molten transfer failed");
            BlockPos surface = furnace.chamberPos();
            h.assertTrue(level.getBlockState(surface).is(CIBlocks.MOLTEN_SURFACE.get()),
                    "expected visible molten surface");
            h.assertTrue(MachineRegistry.verifyController(level, hatch) && formed(level, hatch),
                    "the mod's molten display falsely broke the small furnace");
            FakePlayer player = player(h, surface);
            // The explicit packet action also works before the sneak key's
            // normal movement synchronization catches up with the server.
            WelderActions.use(player, InteractionHand.MAIN_HAND, surface, Direction.UP, true);
            h.assertTrue(!formed(level, hatch), "cannot remove weld by clicking the molten pool");
            h.assertTrue(!level.getBlockState(surface).is(CIBlocks.MOLTEN_SURFACE.get()),
                    "removing weld left an orphaned molten surface");
            h.assertTrue(furnace.amount() == 1440, "unwelding destroyed stored metal");
            h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "reassembly after molten undo failed");
            h.assertTrue(formed(level, hatch), "reassembly state did not persist");
            MachineRegistry.tryDisassembleAt(level, hatch);
        }
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=130)
    public static void largeMoltenHearthRemainsFormedAndUnwelds(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos hatch = buildBig(h, Direction.SOUTH);
        h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "large furnace could not assemble");
        BlastFurnaceBlockEntity furnace = (BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
        heat(furnace, level, 1700);
        h.assertTrue(furnace.acceptMolten(new net.neoforged.neoforge.fluids.FluidStack(
                ModMoltenFluids.IRON.get(), 2880), true) == 2880, "large hearth molten transfer failed");
        BlockPos surface = furnace.chamberPos();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            h.assertTrue(level.getBlockState(surface.offset(x, 0, z)).is(CIBlocks.MOLTEN_SURFACE.get()),
                    "large hearth molten display missing at " + x + "," + z);
        }
        h.assertTrue(MachineRegistry.verifyController(level, hatch) && formed(level, hatch),
                "the mod's own molten pool falsely broke the large furnace");
        FakePlayer player = player(h, surface);
        WelderActions.use(player, InteractionHand.MAIN_HAND, surface, Direction.UP, true);
        h.assertTrue(!formed(level, hatch), "cannot remove a large furnace weld through its chamber");
        h.assertTrue(furnace.amount() == 2880, "large hearth unwelding lost molten metal");
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            h.assertTrue(!level.getBlockState(surface.offset(x, 0, z)).is(CIBlocks.MOLTEN_SURFACE.get()),
                    "large hearth left molten display after unwelding");
        }
        h.assertTrue(MachineRegistry.tryAssembleAt(level, hatch), "large hearth cannot reassemble");
        h.assertTrue(MachineRegistry.verifyController(level, hatch), "reassembled large hearth invalid");
        h.succeed();
    }

    /** ALT air-to-air box selection, through the same validated server packet as real users. */
    @GameTest(template="empty",timeoutTicks=100)
    public static void largeFurnaceAltAirCorners(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos hatch = buildBig(h, Direction.SOUTH);
        BlockPos base = hatch.below().relative(Direction.NORTH, 2);
        // These opposite corners are AIR in the user-provided big pattern.
        BlockPos first = base.offset(-2,0,-2);
        BlockPos last = base.offset(2,6,2);
        h.assertTrue(level.getBlockState(first).isAir() && level.getBlockState(last).isAir(),
                "Air-corner test positions must remain air");
        FakePlayer user = player(h, hatch);
        user.setPos(first.getX()+0.5,first.getY(),first.getZ()-2.0);
        WelderClickRequest.apply(user, new WelderClickRequest(0,first,Direction.UP,
                Vec3.atCenterOf(first),false,true,false));
        h.assertTrue(first.equals(WeldSelection.first(user.getMainHandItem(),
                level.dimension().location().toString(),level.getGameTime())),
                "ALT first air point was rejected");
        user.setPos(last.getX()+0.5,last.getY()-1.0,last.getZ()+2.0);
        WelderClickRequest.apply(user, new WelderClickRequest(0,last,Direction.UP,
                Vec3.atCenterOf(last),false,true,false));
        h.assertTrue(formed(level,hatch),"ALT air-to-air selection did not assemble big furnace");
        var formerPorts = BlastFurnaceMultiblock.legacyPortPositions(hatch,Direction.SOUTH,FurnaceScale.LARGE);
        for (var at : formerPorts.values()) {
            h.assertTrue(level.getBlockState(at).is(CIBlocks.REFRACTORY_BRICKS.get()),
                    "Welding should preserve brick casing, not create ports");
        }
        h.assertTrue(MachineRegistry.tryDisassembleAt(level,hatch),"unwelding failed");
        for (BlockPos at : formerPorts.values())
            h.assertTrue(level.getBlockState(at).is(CIBlocks.REFRACTORY_BRICKS.get()),
                    "unwelding failed to preserve original casing");
        h.succeed();
    }


    /** Cached Create connections must never duplicate resources across weld lifecycle. */
    @GameTest(template="empty",timeoutTicks=150)
    public static void cachedItemAndFluidHandlersStopWhenUnwelded(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (boolean large : new boolean[]{false,true}) {
            BlockPos hatch = large ? buildBig(h,Direction.SOUTH) : build(h,Direction.SOUTH,true);
            BlastFurnaceBlockEntity furnace = (BlastFurnaceBlockEntity)level.getBlockEntity(hatch);
            h.assertTrue(furnace != null && furnace.getSlotsForFace(Direction.NORTH).length == 0,
                    "Unassembled furnace exposed hopper slots");
            h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK,hatch,Direction.NORTH)==null,
                    "Unassembled controller exposed item handler");
            h.assertTrue(MachineRegistry.tryAssembleAt(level,hatch),"Assembly failed");
            var items = level.getCapability(Capabilities.ItemHandler.BLOCK,hatch,Direction.NORTH);
            var fluids = level.getCapability(Capabilities.FluidHandler.BLOCK,hatch,Direction.SOUTH);
            h.assertTrue(items != null && fluids != null,"Capabilities missing on assembled hatch");
            h.assertTrue(furnace.getSlotsForFace(Direction.NORTH).length == 4,"Hopper slots not exposed");
            ItemStack ore = new ItemStack(Items.RAW_COPPER,3);
            h.assertTrue(items.insertItem(0,ore,true).isEmpty(),"Valid simulated input was rejected");
            h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.INPUT).isEmpty(),
                    "Simulated item insertion mutated the real inventory");
            h.assertTrue(items.insertItem(0,ore,false).isEmpty(),"Ore insertion failed");
            h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.INPUT).getCount()==3,
                    "Insertion did not preserve exact stack count");
            heat(furnace,level,1700);
            var copper = new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.COPPER.get(),288);
            var other = new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.IRON.get(),144);
            var simulate = net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.SIMULATE;
            var execute = net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE;
            h.assertTrue(fluids.fill(copper,simulate)==288 && furnace.amount()==0,
                    "Simulated fluid fill modified storage");
            h.assertTrue(fluids.fill(copper,execute)==288 && furnace.amount()==288,
                    "Molten copper fill failed");
            h.assertTrue(fluids.fill(other,execute)==0 && furnace.amount()==288,
                    "Different molten metals mixed in the same tank");
            h.assertTrue(fluids.drain(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.COPPER.get(),144),simulate).getAmount()==144
                    && furnace.amount()==288,"Simulated drain changed molten quantity");
            h.assertTrue(fluids.drain(new net.neoforged.neoforge.fluids.FluidStack(ModMoltenFluids.COPPER.get(),144),execute).getAmount()==144
                    && furnace.amount()==144,"Actual drain lost or duplicated fluid");
            h.assertTrue(MachineRegistry.tryDisassembleAt(level,hatch),"Unweld failed");
            h.assertTrue(furnace.getSlotsForFace(Direction.DOWN).length==0,
                    "Vanilla hopper can still access an unwelded furnace");
            h.assertTrue(items.getStackInSlot(0).isEmpty() && items.insertItem(0,ore,false).getCount()==3,
                    "Cached item handler remained live after unwelding");
            h.assertTrue(fluids.getFluidInTank(0).isEmpty() && fluids.fill(copper,execute)==0,
                    "Cached fluid handler remained live after unwelding");
            h.assertTrue(fluids.drain(144,execute).isEmpty(),"Unwelded furnace allowed fluid extraction");
            h.assertTrue(furnace.getItem(BlastFurnaceBlockEntity.INPUT).getCount()==3
                    && furnace.amount()==144,"Unwelding discarded stored resources");
            h.assertTrue(MachineRegistry.tryAssembleAt(level,hatch),"Cannot reassemble after unwelding");
            h.assertTrue(items.getStackInSlot(0).getCount()==3 && fluids.getFluidInTank(0).getAmount()==144,
                    "Reassembly failed to reopen shared preserved storage");
            h.assertTrue(MachineRegistry.tryDisassembleAt(level,hatch),"Final cleanup failed");
        }
        h.succeed();
    }

    /** Block replacement must also invalidate cached external references. */
    @GameTest(template="empty",timeoutTicks=110)
    public static void replacedControllerClosesOldAutomationHandlers(GameTestHelper h) {
        ServerLevel level=h.getLevel();
        BlockPos hatch=build(h,Direction.SOUTH,false);
        h.assertTrue(MachineRegistry.tryAssembleAt(level,hatch),"Initial assembly failed");
        var items=level.getCapability(Capabilities.ItemHandler.BLOCK,hatch,Direction.UP);
        var fluids=level.getCapability(Capabilities.FluidHandler.BLOCK,hatch,Direction.DOWN);
        h.assertTrue(items!=null && fluids!=null,"Handlers unavailable");
        level.removeBlock(hatch,false);
        h.assertTrue(items.insertItem(0,new ItemStack(Items.RAW_COPPER),false).getCount()==1,
                "Detached inventory accepted items");
        h.assertTrue(fluids.fill(new net.neoforged.neoforge.fluids.FluidStack(
                ModMoltenFluids.COPPER.get(),144),
                net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE)==0,
                "Detached fluid tank accepted metal");
        h.assertTrue(items.extractItem(3,1,false).isEmpty() && fluids.drain(144,
                net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).isEmpty(),
                "Detached controller allowed extraction");
        h.succeed();
    }

}
