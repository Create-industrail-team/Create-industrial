package net.createindustrialteam.createindustrial.foundry;

import net.createindustrialteam.createindustrial.CreateIndustrial;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** Pipe-only molten fluids, never placed as ordinary world source blocks. */
public final class ModMoltenFluids {
    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, CreateIndustrial.MODID);
    private static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(BuiltInRegistries.FLUID, CreateIndustrial.MODID);

    public static final DeferredHolder<FluidType, FluidType> IRON_TYPE = TYPES.register("molten_iron",
            () -> new FluidType(FluidType.Properties.create().density(6600).viscosity(6000).temperature(1811)));
    public static final DeferredHolder<Fluid, FlowingFluid> IRON = FLUIDS.register("molten_iron",
            () -> new BaseFlowingFluid.Source(ironProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> IRON_FLOW = FLUIDS.register("flowing_molten_iron",
            () -> new BaseFlowingFluid.Flowing(ironProperties()));
    private static BaseFlowingFluid.Properties ironProperties() {
        return new BaseFlowingFluid.Properties(IRON_TYPE, IRON, IRON_FLOW);
    }

    public static final DeferredHolder<FluidType, FluidType> SILICON_TYPE = TYPES.register("molten_silicon",
            () -> new FluidType(FluidType.Properties.create().density(6600).viscosity(6000).temperature(1811)));
    public static final DeferredHolder<Fluid, FlowingFluid> SILICON = FLUIDS.register("molten_silicon",
            () -> new BaseFlowingFluid.Source(siliconProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> SILICON_FLOW = FLUIDS.register("flowing_molten_silica",
            () -> new BaseFlowingFluid.Flowing(siliconProperties()));
    private static BaseFlowingFluid.Properties siliconProperties() {
        return new BaseFlowingFluid.Properties(SILICON_TYPE, SILICON, SILICON_FLOW);
    }

    public static final DeferredHolder<FluidType, FluidType> COPPER_TYPE = TYPES.register("molten_copper",
            () -> new FluidType(FluidType.Properties.create().density(8000).viscosity(5500).temperature(1358)));
    public static final DeferredHolder<Fluid, FlowingFluid> COPPER = FLUIDS.register("molten_copper",
            () -> new BaseFlowingFluid.Source(copperProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> COPPER_FLOW = FLUIDS.register("flowing_molten_copper",
            () -> new BaseFlowingFluid.Flowing(copperProperties()));
    private static BaseFlowingFluid.Properties copperProperties() {
        return new BaseFlowingFluid.Properties(COPPER_TYPE, COPPER, COPPER_FLOW);
    }

    public static final DeferredHolder<FluidType, FluidType> GOLD_TYPE = TYPES.register("molten_gold",
            () -> new FluidType(FluidType.Properties.create().density(17000).viscosity(6000).temperature(1337)));
    public static final DeferredHolder<Fluid, FlowingFluid> GOLD = FLUIDS.register("molten_gold",
            () -> new BaseFlowingFluid.Source(goldProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> GOLD_FLOW = FLUIDS.register("flowing_molten_gold",
            () -> new BaseFlowingFluid.Flowing(goldProperties()));
    private static BaseFlowingFluid.Properties goldProperties() {
        return new BaseFlowingFluid.Properties(GOLD_TYPE, GOLD, GOLD_FLOW);
    }

    public static final DeferredHolder<FluidType, FluidType> ALUMINIUM_TYPE = TYPES.register("molten_aluminium",
            () -> new FluidType(FluidType.Properties.create().density(6570).viscosity(4000).temperature(693)));
    public static final DeferredHolder<Fluid, FlowingFluid> ALUMINIUM = FLUIDS.register("molten_aluminium",
            () -> new BaseFlowingFluid.Source(aluminiumProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> ALUMINIUM_FLOW = FLUIDS.register("flowing_molten_aluminium",
            () -> new BaseFlowingFluid.Flowing(aluminiumProperties()));
    private static BaseFlowingFluid.Properties aluminiumProperties() {
        return new BaseFlowingFluid.Properties(ALUMINIUM_TYPE, ALUMINIUM, ALUMINIUM_FLOW);
    }

    public static final DeferredHolder<FluidType, FluidType> ZINC_TYPE = TYPES.register("molten_zinc",
            () -> new FluidType(FluidType.Properties.create().density(6570).viscosity(4000).temperature(693)));
    public static final DeferredHolder<Fluid, FlowingFluid> ZINC = FLUIDS.register("molten_zinc",
            () -> new BaseFlowingFluid.Source(zincProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> ZINC_FLOW = FLUIDS.register("flowing_molten_zinc",
            () -> new BaseFlowingFluid.Flowing(zincProperties()));
    private static BaseFlowingFluid.Properties zincProperties() {
        return new BaseFlowingFluid.Properties(ZINC_TYPE, ZINC, ZINC_FLOW);
    }

    /** Additional metals share one implementation, retaining the existing fluid registry IDs. */
    private static final class MetalFluid {
        final DeferredHolder<FluidType, FluidType> type;
        final DeferredHolder<Fluid, FlowingFluid> source;
        final DeferredHolder<Fluid, FlowingFluid> flowing;
        MetalFluid(MoltenMetal metal) {
            String name="molten_"+metal.getSerializedName();
            type=TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                    .density(7000).viscosity(5500).temperature(metal.meltingPoint()+273)));
            source=FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties()));
            flowing=FLUIDS.register("flowing_"+name, () -> new BaseFlowingFluid.Flowing(properties()));
        }
        BaseFlowingFluid.Properties properties() { return new BaseFlowingFluid.Properties(type,source,flowing); }
    }
    private static final MetalFluid STEEL = new MetalFluid(MoltenMetal.STEEL);

    public static final DeferredHolder<FluidType, FluidType> SLAG_TYPE = TYPES.register("molten_slag",
            () -> new FluidType(FluidType.Properties.create().density(2600).viscosity(9000).temperature(1473)));
    public static final DeferredHolder<Fluid, FlowingFluid> SLAG = FLUIDS.register("molten_slag", () -> new BaseFlowingFluid.Source(slagProperties()));
    public static final DeferredHolder<Fluid, FlowingFluid> SLAG_FLOW = FLUIDS.register("flowing_molten_slag", () -> new BaseFlowingFluid.Flowing(slagProperties()));
    private static BaseFlowingFluid.Properties slagProperties() { return new BaseFlowingFluid.Properties(SLAG_TYPE,SLAG,SLAG_FLOW); }
    public static FluidType typeOf(MoltenMetal metal) {
        return switch(metal) {
            case IMPURE_SILICON -> SILICON_TYPE.get();
            case IRON -> IRON_TYPE.get();
            case COPPER -> COPPER_TYPE.get();
            case GOLD -> GOLD_TYPE.get();
            case ZINC -> ZINC_TYPE.get();
            case ALUMINA -> ALUMINIUM_TYPE.get();
            case STEEL -> STEEL.type.get();
            case NONE -> throw new IllegalArgumentException("No fluid type for an empty tank");
        };
    }
    public static Fluid of(MoltenMetal metal) {
        return switch (metal) {
            case IMPURE_SILICON -> SILICON_FLOW.get();
            case ALUMINA -> ALUMINIUM_FLOW.get();
            case IRON -> IRON.get();
            case COPPER -> COPPER.get();
            case GOLD -> GOLD.get();
            case ZINC -> ZINC.get();
            case STEEL -> STEEL.source.get();
            case NONE -> net.minecraft.world.level.material.Fluids.EMPTY;
        };
    }
    public static MoltenMetal metalOf(Fluid fluid) {
        if (fluid == IRON.get() || fluid == IRON_FLOW.get()) return MoltenMetal.IRON;
        if (fluid == COPPER.get() || fluid == COPPER_FLOW.get()) return MoltenMetal.COPPER;
        if (fluid == GOLD.get() || fluid == GOLD_FLOW.get()) return MoltenMetal.GOLD;
        if (fluid == ZINC.get() || fluid == ZINC_FLOW.get()) return MoltenMetal.ZINC;
        if (fluid == STEEL.source.get() || fluid == STEEL.flowing.get()) return MoltenMetal.STEEL;
        return MoltenMetal.NONE;
    }
    public static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); }
    private ModMoltenFluids() {}
}
