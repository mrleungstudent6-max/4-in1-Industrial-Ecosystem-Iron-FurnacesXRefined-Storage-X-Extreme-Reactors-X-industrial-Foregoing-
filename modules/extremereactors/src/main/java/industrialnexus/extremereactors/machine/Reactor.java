package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.GameData;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.Reactant;
import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.AccessPortEntity;
import industrialnexus.extremereactors.entity.ControlRodEntity;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.entity.PowerPortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns fuel into waste and heat, and heat into energy or steam. The formulas and constants are those of Extreme Reactors 2
 * and Big Reactors before it (MIT).
 */
public class Reactor extends Machine implements FluidUser {
    private static final int FUEL_PER_ROD = 4 * Reactant.INGOT;
    /** FE to heat one block by one degree. */
    private static final double ENERGY_PER_BLOCK_DEGREE = 10;
    private static final double ENERGY_PER_RADIATION = 10;
    private static final double AMBIENT = 20;
    private static final float CASING_CONDUCTIVITY = 0.6f;
    private static final int ENERGY_PER_STEAM = 4;
    private static final int FLUID_PER_PART = 1000;
    private static final int MAX_FLUID = 200_000;
    private static final double STEAM_EFFICIENCY = 0.85;

    /** One fuel rod block and the control rod above it. */
    private record Rod(BlockPos pos, ControlRodEntity control) {
    }

    private final List<Rod> rods = new ArrayList<>();
    private final Set<BlockPos> rodPositions = new HashSet<>();
    private Direction rodDirection = Direction.DOWN;
    private int nextRod;
    private boolean cooled;
    /** How well the neighbours of all fuel rods carry heat away. */
    private double fuelToReactor;

    private final EnergyStore energy = new EnergyStore();
    private final Tank coolant = new Tank(0, fluid -> fluid.builtInRegistryHolder().is(FluidTags.WATER));
    private final Tank vapor = new Tank(0, fluid -> fluid.builtInRegistryHolder().is(Content.STEAM_TAG));

    private double fuelHeat = AMBIENT;
    private double reactorHeat = AMBIENT;
    private float fertility = 1;
    private @Nullable Reactant fuelType;
    private @Nullable Reactant wasteType;
    private int fuel;
    private int waste;
    /** Used fuel that does not add up to a whole mB yet. */
    private float burnt;
    private boolean autoEject = true;

    private double generated;
    private float fuelUsed;

    // --- structure ---

    @Override
    protected int maxSide() {
        return Math.min(Config.REACTOR_SIZE.get(), tier.maxSide);
    }

    @Override
    protected int maxHeight() {
        return Math.min(Config.REACTOR_HEIGHT.get(), tier.maxSide);
    }

    @Override
    protected void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem {
        if (part != null) {
            rodPositions.add(pos);
        } else if (GameData.moderator(state) == null) {
            throw new Problem(pos, key("invalid_block_for_interior"), Problem.name(state.getBlock()));
        }
    }

    @Override
    protected void checkWhole() throws Problem {
        if (count(PartType.CONTROLLER) == 0) {
            throw new Problem(null, key("too_few_controllers"));
        }
        List<PartEntity> controls = parts(PartType.CONTROL_ROD);
        if (controls.isEmpty()) {
            throw new Problem(null, key("too_few_rods"));
        }
        Direction side = outward(controls.getFirst().getBlockPos()).iterator().next();
        rodDirection = side.getOpposite();
        for (PartEntity control : controls) {
            BlockPos pos = control.getBlockPos();
            if (!outward(pos).contains(side)) {
                throw new Problem(pos, key("invalid_control_side"));
            }
            for (BlockPos at = pos.relative(rodDirection); outward(at).isEmpty(); at = at.relative(rodDirection)) {
                if (!rodPositions.contains(at)) {
                    throw new Problem(at, key("invalid_block_in_fuel_assembly"));
                }
                rods.add(new Rod(at, (ControlRodEntity) control));
            }
            BlockPos end = pos.relative(rodDirection, width(rodDirection.getAxis()) - 1);
            if (!(level.getBlockState(end).getBlock() instanceof PartBlock part) || part.part.type() != PartType.CASING) {
                throw new Problem(end, key("invalid_base_for_fuel_assembly"));
            }
        }
        if (rods.size() != rodPositions.size()) {
            rods.forEach(rod -> rodPositions.remove(rod.pos));
            throw new Problem(rodPositions.iterator().next(), key("invalid_fuel_rods"));
        }
    }

    @Override
    protected BlockState dress(BlockPos pos, BlockState state) {
        return state.hasProperty(InnerBlock.FuelRod.AXIS) ? state.setValue(InnerBlock.FuelRod.AXIS, rodDirection.getAxis()) : state;
    }

    @Override
    protected void prepare() {
        cooled = count(PartType.FLUID_PORT, PartType.FLUID_PORT_ACTIVE) > 0;
        int fluid = Math.min(MAX_FLUID, (outerVolume() - volume()) * FLUID_PER_PART);
        coolant.setCapacity(cooled ? fluid : 0);
        vapor.setCapacity(cooled ? fluid : 0);
        energy.setCapacity((long) (tier.reactorEnergyPerPart * (double) partCount * multiplier()));
        measureConductivity();
    }

    private static double multiplier() {
        return Config.POWER.get() * Config.REACTOR_POWER.get();
    }

    private void measureConductivity() {
        fuelToReactor = 0;
        for (Rod rod : rods) {
            for (Direction side : Direction.values()) {
                if (side.getAxis() != rodDirection.getAxis()) {
                    BlockPos next = rod.pos.relative(side);
                    if (rodPositions.contains(next)) {
                        fuelToReactor += GameData.AIR.conductivity();
                    } else if (!outward(next).isEmpty()) {
                        fuelToReactor += CASING_CONDUCTIVITY;
                    } else {
                        GameData.Moderator moderator = GameData.moderator(level.getBlockState(next));
                        fuelToReactor += (moderator == null ? GameData.AIR : moderator).conductivity();
                    }
                }
            }
        }
    }

    @Override
    protected void broken() {
        fertility = 1;
    }

    // --- running ---

    @Override
    protected void tick() {
        generated = 0;
        fuelUsed = 0;
        if (age % 40 == 0) {
            measureConductivity(); // fluids inside may have moved
        }
        if (active) {
            irradiate();
        }
        fertility = Math.max(0, fertility - Math.max(0.1f, fertility / (active ? 20 : 4000)));
        if (autoEject) {
            eject(false, null, false);
        }
        refuel();
        moveHeat();
        if (!cooled) {
            distributeEnergy(energy, parts.stream().filter(PowerPortEntity.class::isInstance).map(PowerPortEntity.class::cast).toList());
        }
        if (age % 10 == 0) {
            showRods();
        }
    }

    private float fertilityModifier() {
        return fertility <= 1 ? 1 : (float) Math.log10(fertility) + 1;
    }

    private void irradiate() {
        if (rods.isEmpty() || fuelType == null || fuel <= 0) {
            return;
        }
        Reactant type = fuelType;
        nextRod = (nextRod + 1) % rods.size();
        Rod source = rods.get(nextRod);
        int controls = count(PartType.CONTROL_ROD);

        // How much radiation the fuel makes: hot fuel makes less, more control rods share it better.
        double penalty = Math.exp(-15 * Math.exp(-0.0025 * fuelHeat));
        double baseFuel = fuel + waste / 100.0;
        double raw = baseFuel * type.fissionEventsPerFuel;
        double scaled = Math.pow(raw, type.reactivity);
        scaled = Math.pow(scaled / controls, type.reactivity) * controls;
        double free = (100 - source.control.insertion()) / 100.0;
        raw *= free;
        scaled *= free;
        double effective = scaled * (1 + (-0.95 * Math.exp(-10 * Math.exp(-0.0012 * fuelHeat))));
        double hardness = 0.2 + 0.8 * penalty;

        float used = (float) (type.fuelPerFissionEvent * raw / fertilityModifier() * Config.FUEL_USAGE.get());
        double fuelEnergy = ENERGY_PER_RADIATION * effective;
        double hullEnergy = 0;
        double absorbedByFuel = 0;

        effective *= 0.25;
        for (Direction direction : Direction.values()) {
            if (direction.getAxis() == rodDirection.getAxis()) {
                continue;
            }
            double intensity = effective;
            double hard = hardness;
            BlockPos at = source.pos;
            for (int step = 0; step < 4 && intensity > 0.0001; step++) {
                at = at.relative(direction);
                if (!outward(at).isEmpty() || !contains(at)) {
                    break; // the hull stops radiation
                }
                if (rodPositions.contains(at)) {
                    Rod rod = rodAt(at);
                    double inserted = rod == null ? 0 : rod.control.insertion() / 100.0;
                    double base = (1 - 0.95 * Math.exp(-10 * Math.exp(-0.0022 * fuelHeat))) * (1 - hard / type.hardnessDivisor);
                    double absorption = Math.min(1, base * type.absorption);
                    double toFuel = (absorption + (1 - absorption) * inserted * 0.5) * intensity;
                    double toFertility = (absorption - absorption * inserted * 0.5) * intensity;
                    intensity = Math.max(0, intensity - toFuel);
                    hard /= type.moderation + type.moderation * inserted + inserted;
                    fuelEnergy += toFuel * ENERGY_PER_RADIATION;
                    absorbedByFuel += toFertility;
                } else {
                    GameData.Moderator moderator = GameData.moderator(level.getBlockState(at));
                    if (moderator == null) {
                        moderator = GameData.AIR;
                    }
                    double absorbed = intensity * moderator.absorption() * (1 - hard);
                    intensity = Math.max(0, intensity - absorbed);
                    hard /= moderator.moderation();
                    hullEnergy += moderator.heatEfficiency() * absorbed * ENERGY_PER_RADIATION;
                }
            }
        }

        fertility += (float) absorbedByFuel;
        fuelHeat += fuelEnergy / (rods.size() * ENERGY_PER_BLOCK_DEGREE);
        reactorHeat += hullEnergy / (volume() * ENERGY_PER_BLOCK_DEGREE);
        burn(type, used);
    }

    private final java.util.Map<BlockPos, Rod> rodIndex = new java.util.HashMap<>();

    private @Nullable Rod rodAt(BlockPos pos) {
        if (rodIndex.isEmpty()) {
            rods.forEach(rod -> rodIndex.put(rod.pos, rod));
        }
        return rodIndex.get(pos);
    }

    private void burn(Reactant type, float amount) {
        if (!Float.isFinite(amount) || amount <= 0) {
            return;
        }
        fuelUsed = amount;
        burnt += amount;
        if (burnt >= 1) {
            int whole = Math.min(fuel, (int) burnt);
            burnt = fuel <= whole ? 0 : burnt - whole;
            fuel -= whole;
            if (waste == 0 || wasteType == type.waste) {
                wasteType = type.waste;
                waste += whole;
            } // the waste of another fuel is still inside: the new waste is lost, as there is room for one kind only
            if (fuel == 0) {
                fuelType = null;
            }
        }
    }

    private int fuelCapacity() {
        return rods.size() * FUEL_PER_ROD;
    }

    private void refuel() {
        for (PartEntity part : parts) {
            if (!(part instanceof AccessPortEntity port) || port.isOutput()) {
                continue;
            }
            Reactant type = port.fuel();
            int space = fuelCapacity() - fuel - waste;
            if (type == null || space <= 0 || fuel > 0 && fuelType != type) {
                continue;
            }
            int taken = port.takeFuel(space);
            if (taken > 0) {
                fuelType = type;
                fuel += taken;
            }
        }
    }

    /**
     * Moves fuel or waste into the outlet of the access ports.
     *
     * @param only     the port to use, or null for all ports in outlet mode
     * @param voidRest whether to destroy what does not fit
     */
    public void eject(boolean ejectFuel, @Nullable AccessPortEntity only, boolean voidRest) {
        Reactant type = ejectFuel ? fuelType : wasteType;
        int amount = ejectFuel ? fuel : waste;
        if (type == null || amount <= 0) {
            return;
        }
        for (PartEntity part : parts) {
            if (part instanceof AccessPortEntity port && (only == null ? port.isOutput() : port == only) && amount > 0) {
                amount -= port.give(type, amount);
            }
        }
        if (voidRest) {
            amount = 0;
        }
        if (ejectFuel) {
            fuel = amount;
            fuelType = amount == 0 ? null : fuelType;
        } else {
            waste = amount;
            wasteType = amount == 0 ? null : wasteType;
        }
    }

    private void moveHeat() {
        // fuel to reactor
        double difference = fuelHeat - reactorHeat;
        if (difference > 0.01) {
            double fuelEnergy = fuelHeat * rods.size() * ENERGY_PER_BLOCK_DEGREE;
            double reactorEnergy = reactorHeat * volume() * ENERGY_PER_BLOCK_DEGREE;
            double moved = Math.min(difference * fuelToReactor, fuelEnergy);
            fuelHeat = (fuelEnergy - moved) / (rods.size() * ENERGY_PER_BLOCK_DEGREE);
            reactorHeat = (reactorEnergy + moved) / (volume() * ENERGY_PER_BLOCK_DEGREE);
        }

        // reactor to coolant or to the energy buffer
        double hull = volume() * ENERGY_PER_BLOCK_DEGREE;
        double coolantHeat = !cooled ? AMBIENT : coolant.amount() > 0 ? Math.min(reactorHeat, 100) : reactorHeat;
        difference = reactorHeat - coolantHeat;
        if (difference > 0.01) {
            int x = width(Direction.Axis.X) - 2, y = width(Direction.Axis.Y) - 2, z = width(Direction.Axis.Z) - 2;
            double transfer = difference * CASING_CONDUCTIVITY * 2 * (x * y + x * z + y * z);
            if (cooled) {
                int steam = (int) Math.min(Math.min(coolant.amount(), vapor.space()), transfer / ENERGY_PER_STEAM);
                coolant.setAmount(coolant.amount() - steam);
                int made = (int) Math.round(steam * STEAM_EFFICIENCY);
                vapor.produce(Content.STEAM.source().get(), made);
                generated = made;
                transfer = (double) steam * ENERGY_PER_STEAM;
            } else {
                transfer *= 0.2;
                generated = transfer * 0.5 * multiplier() * tier.efficiency;
                energy.generate(generated);
            }
            reactorHeat -= transfer / hull;
        }

        // reactor to the world
        difference = reactorHeat - AMBIENT;
        if (difference > 0.000001) {
            int x = width(Direction.Axis.X), y = width(Direction.Axis.Y), z = width(Direction.Axis.Z);
            double lost = Math.max(1, difference * 0.001 * 2 * (x * y + x * z + y * z));
            reactorHeat = Math.max(0, reactorHeat - lost / hull);
        }
        fuelHeat = Double.isFinite(fuelHeat) ? Math.max(0, fuelHeat) : AMBIENT;
        reactorHeat = Double.isFinite(reactorHeat) ? Math.max(0, reactorHeat) : AMBIENT;
    }

    /** Lets the control rods draw what is in the fuel rods. */
    private void showRods() {
        int capacity = Math.max(1, fuelCapacity());
        int height = width(rodDirection.getAxis()) - 2;
        // Steps of a tenth of a block are enough for the eye.
        int fuelStep = (int) Math.ceil((double) fuel / capacity * height * 10);
        int wasteStep = (int) Math.ceil((double) waste / capacity * height * 10);
        CompoundTag tag = new CompoundTag();
        tag.putInt("length", height);
        if (hasGlass) {
            tag.putInt("fuel", fuelStep);
            tag.putInt("waste", wasteStep);
            tag.putInt("fuel_color", fuelType == null ? 0 : fuelType.color);
            tag.putInt("waste_color", wasteType == null ? 0 : wasteType.color);
        }
        for (PartEntity control : parts(PartType.CONTROL_ROD)) {
            control.showClients(tag);
        }
    }

    // --- use ---

    @Override
    public EnergyStore energy() {
        return energy;
    }

    @Override
    public int chargeRate() {
        return tier.reactorCharge;
    }

    @Override
    public Tank fluidIn() {
        return coolant;
    }

    @Override
    public Tank fluidOut() {
        return vapor;
    }

    public void setInsertion(int insertion) {
        for (PartEntity part : parts(PartType.CONTROL_ROD)) {
            ((ControlRodEntity) part).setInsertion(insertion);
        }
    }

    public void addInsertion(int change) {
        for (PartEntity part : parts(PartType.CONTROL_ROD)) {
            ControlRodEntity rod = (ControlRodEntity) part;
            rod.setInsertion(rod.insertion() + change);
        }
    }

    public List<ControlRodEntity> controlRods() {
        return parts(PartType.CONTROL_ROD).stream().map(ControlRodEntity.class::cast).toList();
    }

    public double fuelHeat() {
        return fuelHeat;
    }

    public double reactorHeat() {
        return reactorHeat;
    }

    public int fuel() {
        return fuel;
    }

    public int waste() {
        return waste;
    }

    public double richness() {
        return fuel + waste == 0 ? 0 : (double) fuel / (fuel + waste);
    }

    public double generated() {
        return generated;
    }

    @Override
    public void action(ServerPlayer player, String action, int value) {
        switch (action) {
            case "auto_eject" -> autoEject = value != 0;
            case "scram" -> {
                setInsertion(100);
                setActive(false);
            }
            case "eject_waste" -> eject(false, null, value != 0);
            case "void" -> {
                fuel = waste = 0;
                fuelType = wasteType = null;
            }
            default -> super.action(player, action, value);
        }
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putDouble("fuel_heat", fuelHeat);
        tag.putDouble("reactor_heat", reactorHeat);
        tag.putInt("fuel", fuel);
        tag.putInt("waste", waste);
        tag.putInt("fuel_capacity", fuelCapacity());
        tag.putInt("fuel_color", fuelType == null ? 0 : fuelType.color);
        tag.putInt("waste_color", wasteType == null ? 0 : wasteType.color);
        tag.putInt("rods", rods.size());
        tag.putFloat("fuel_used", fuelUsed);
        tag.putFloat("fertility", fertilityModifier());
        tag.putBoolean("auto_eject", autoEject);
        tag.putBoolean("cooled", cooled);
        tag.putDouble("generated", generated);
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        coolant.gui(tag, "coolant");
        vapor.gui(tag, "vapor");
    }

    @Override
    protected void save(ValueOutput output) {
        output.putDouble("fuelHeat", fuelHeat);
        output.putDouble("reactorHeat", reactorHeat);
        output.putFloat("fertility", fertility);
        output.putString("fuelType", fuelType == null ? "" : fuelType.id);
        output.putString("wasteType", wasteType == null ? "" : wasteType.id);
        output.putInt("fuel", fuel);
        output.putInt("waste", waste);
        output.putFloat("burnt", burnt);
        output.putBoolean("autoEject", autoEject);
        output.putLong("energy", energy.amount());
        coolant.serialize(output.child("coolant"));
        vapor.serialize(output.child("vapor"));
    }

    @Override
    protected void load(ValueInput input) {
        fuelHeat = input.getDoubleOr("fuelHeat", AMBIENT);
        reactorHeat = input.getDoubleOr("reactorHeat", AMBIENT);
        fertility = input.getFloatOr("fertility", 1);
        fuelType = Reactant.byId(input.getStringOr("fuelType", ""));
        wasteType = Reactant.byId(input.getStringOr("wasteType", ""));
        fuel = fuelType == null ? 0 : Math.clamp(input.getIntOr("fuel", 0), 0, fuelCapacity());
        waste = wasteType == null ? 0 : Math.clamp(input.getIntOr("waste", 0), 0, fuelCapacity() - fuel);
        burnt = input.getFloatOr("burnt", 0);
        autoEject = input.getBooleanOr("autoEject", true);
        energy.set(input.getLongOr("energy", 0));
        loadTank(input, "coolant", coolant);
        loadTank(input, "vapor", vapor);
    }
}
