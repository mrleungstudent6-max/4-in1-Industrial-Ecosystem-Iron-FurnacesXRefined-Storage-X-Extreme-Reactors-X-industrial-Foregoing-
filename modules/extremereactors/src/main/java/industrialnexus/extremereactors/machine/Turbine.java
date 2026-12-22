package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.GameData;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.entity.PowerPortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Turns steam into a spinning rotor, and that into energy with metal coils. The formulas and constants are those of Extreme
 * Reactors 2 and Big Reactors before it (MIT).
 */
public class Turbine extends Machine implements FluidUser {
    private static final float VAPOR_ENERGY = 10;
    private static final float BLADE_DRAG = 0.00025f;
    private static final float COIL_DRAG = 0.1f;
    private static final float MASS_DRAG = 0.01f;

    public enum Vent { OVERFLOW, ALL, CLOSED }

    private final Map<BlockPos, PartType> rotor = new HashMap<>();
    private final Map<BlockPos, GameData.Coil> coils = new HashMap<>();
    private final Map<BlockPos, Direction> bladeSides = new HashMap<>();
    private Direction shaftDirection = Direction.UP;

    private int blades;
    private int mass;
    private float bladeDrag;
    private float friction;
    private float induction;
    private float inductionBonus = 1;
    private float inductorDrag;
    private int fluidPerBlade;

    private final EnergyStore energy = new EnergyStore();
    private final Tank vapor = new Tank(0, fluid -> fluid.builtInRegistryHolder().is(Content.STEAM_TAG));
    private final Tank coolant = new Tank(0, fluid -> fluid.builtInRegistryHolder().is(FluidTags.WATER));
    private float rotorEnergy;
    private boolean engaged = true;
    private Vent vent = Vent.OVERFLOW;
    private int flow;

    private double generated;
    private int vaporUsed;
    private float efficiency = 1;

    // --- structure ---

    @Override
    protected int maxSide() {
        return Math.min(Config.TURBINE_SIZE.get(), tier.maxSide);
    }

    @Override
    protected int maxHeight() {
        return Math.min(Config.TURBINE_HEIGHT.get(), tier.maxTurbineHeight);
    }

    @Override
    protected void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem {
        if (part != null) {
            rotor.put(pos, part.part.type());
        } else if (!state.isAir()) {
            GameData.Coil coil = GameData.coil(state);
            if (coil == null) {
                throw new Problem(pos, key("invalid_block_for_interior"));
            }
            coils.put(pos, coil);
        }
    }

    @Override
    protected void checkWhole() throws Problem {
        if (count(PartType.CONTROLLER) == 0) {
            throw new Problem(null, key("too_few_controllers"));
        }
        var bearings = parts(PartType.BEARING);
        if (bearings.size() != 1) {
            throw new Problem(null, key("invalid_rotor_count"));
        }
        BlockPos bearing = bearings.getFirst().getBlockPos();
        shaftDirection = outward(bearing).iterator().next().getOpposite();
        Direction.Axis axis = shaftDirection.getAxis();
        Set<BlockPos> used = new HashSet<>();
        int lastBlade = -1, firstCoil = Integer.MAX_VALUE;
        BlockPos farBlade = bearing, nearCoil = bearing;
        int length = width(axis) - 2;
        for (int distance = 1; distance <= length; distance++) {
            BlockPos shaft = bearing.relative(shaftDirection, distance);
            if (rotor.get(shaft) != PartType.SHAFT) {
                throw new Problem(shaft, key("block_must_be_rotor"));
            }
            used.add(shaft);
            for (Direction side : Direction.values()) {
                if (side.getAxis() == axis) {
                    continue;
                }
                for (BlockPos at = shaft.relative(side); rotor.get(at) == PartType.BLADE; at = at.relative(side)) {
                    used.add(at);
                    bladeSides.put(at, side);
                    lastBlade = distance;
                    farBlade = at;
                }
            }
        }
        BlockPos end = bearing.relative(shaftDirection, length + 1);
        if (!(level.getBlockState(end).getBlock() instanceof PartBlock housing) || housing.part.type() != PartType.CASING) {
            throw new Problem(end, key("invalid_rotor_end"));
        }
        for (var piece : rotor.entrySet()) {
            if (!used.contains(piece.getKey())) {
                long loose = rotor.entrySet().stream().filter(e -> e.getValue() == piece.getValue() && !used.contains(e.getKey())).count();
                throw new Problem(piece.getKey(), key(piece.getValue() == PartType.BLADE ? "found_loose_rotor_blades" : "found_loose_rotor_blocks"), (int) loose);
            }
        }
        // Coils must be joined to a piece of the shaft within their own layer.
        for (BlockPos coil : coils.keySet()) {
            int distance = Math.abs(coil.get(axis) - bearing.get(axis));
            if (distance < firstCoil) {
                firstCoil = distance;
                nearCoil = coil;
            }
        }
        if (lastBlade >= firstCoil) {
            throw new Problem(nearCoil, key("metal_too_near"));
        }
        Set<BlockPos> joined = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        for (int distance = 1; distance <= length; distance++) {
            queue.add(bearing.relative(shaftDirection, distance));
        }
        while (!queue.isEmpty()) {
            BlockPos at = queue.poll();
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    BlockPos next = switch (axis) {
                        case X -> at.offset(0, a, b);
                        case Y -> at.offset(a, 0, b);
                        case Z -> at.offset(a, b, 0);
                    };
                    if (coils.containsKey(next) && joined.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        if (joined.size() != coils.size()) {
            BlockPos loose = coils.keySet().stream().filter(c -> !joined.contains(c)).findFirst().orElseThrow();
            throw new Problem(loose, key("invalid_metals_shape"), coils.size() - joined.size());
        }
    }

    @Override
    protected BlockState dress(BlockPos pos, BlockState state) {
        Direction.Axis axis = shaftDirection.getAxis();
        if (rotor.get(pos) == PartType.SHAFT) {
            Set<Direction.Axis> sides = EnumSet.noneOf(Direction.Axis.class);
            for (Direction side : Direction.values()) {
                if (rotor.get(pos.relative(side)) == PartType.BLADE) {
                    sides.add(side.getAxis());
                }
            }
            state = state.setValue(InnerBlock.Rotor.SHAFT, InnerBlock.ShaftShape.of(axis, sides));
        } else if (rotor.get(pos) == PartType.BLADE) {
            state = state.setValue(InnerBlock.Rotor.BLADE, InnerBlock.BladeShape.of(axis, bladeSides.get(pos.immutable())));
        } else {
            return state;
        }
        return state.setValue(InnerBlock.Rotor.SPINNING, true);
    }

    @Override
    protected void prepare() {
        flow = tier.maxFlow;
        fluidPerBlade = Math.max(1, (int) (tier.fluidPerBlade * Config.TURBINE_FLUID.get()));
        blades = bladeSides.size();
        mass = rotor.size() * tier.rotorPartMass;
        friction = (float) (mass * MASS_DRAG * Config.TURBINE_MASS_DRAG.get());
        bladeDrag = (float) (BLADE_DRAG * blades * Config.TURBINE_AERO_DRAG.get());
        if (!coils.isEmpty()) {
            float efficiency = 0, bonus = 0, drag = 0;
            for (GameData.Coil coil : coils.values()) {
                efficiency += coil.efficiency();
                bonus += coil.bonus();
                drag += coil.extraction();
            }
            induction = efficiency * 0.33f / coils.size();
            inductionBonus = Math.max(1, bonus / coils.size());
            inductorDrag = (float) (drag / coils.size() * COIL_DRAG * Config.TURBINE_COIL_DRAG.get());
        }
        int fluid = Math.min(tier.turbineMaxFluid(), (outerVolume() - volume()) * tier.turbineFluidPerPart);
        vapor.setCapacity(fluid);
        coolant.setCapacity(fluid);
        energy.setCapacity((long) (tier.turbineEnergyPerPart * (double) partCount * multiplier()));
    }

    private static double multiplier() {
        return Config.POWER.get() * Config.TURBINE_POWER.get();
    }

    @Override
    protected void broken() {
        rotorEnergy = 0;
    }

    // --- running ---

    public float rpm() {
        return blades == 0 || mass == 0 ? 0 : rotorEnergy / (blades * mass);
    }

    @Override
    protected void tick() {
        generated = 0;
        vaporUsed = 0;
        efficiency = 1;
        int intake = 0;
        if (active) {
            intake = Math.min(flow, vapor.amount());
            if (vent == Vent.CLOSED) {
                intake = Math.min(intake, coolant.space());
            }
        }
        if (intake > 0 || rotorEnergy > 0) {
            float speed = rpm();
            float lift = 0;
            if (intake > 0) {
                int caught = Math.min(blades * fluidPerBlade, intake);
                lift = caught * VAPOR_ENERGY;
                if (caught < intake) {
                    // Too few blades: the rest of the vapor works less well.
                    int needed = Math.max(1, intake / fluidPerBlade);
                    lift += (intake - caught) * VAPOR_ENERGY * (1 - (float) (needed - blades) / needed);
                }
                efficiency = lift / (intake * VAPOR_ENERGY);
            }
            float torque = engaged ? speed * inductorDrag * coils.size() : 0;
            float raw = (float) Math.pow(torque, inductionBonus) * induction;
            if (raw > 0) {
                float match = (float) (0.25 * Math.cos(speed / (45.5 * Math.PI))) + 0.75f;
                if (speed < 500) {
                    match = Math.min(0.5f, match);
                }
                generated = raw * match * multiplier();
                energy.generate(generated);
            }
            float next = rotorEnergy + lift - torque - speed * bladeDrag - friction;
            rotorEnergy = Float.isFinite(next) ? Math.max(0, next) : 0;
            if (intake > 0) {
                vapor.setAmount(vapor.amount() - intake);
                vaporUsed = intake;
                if (vent != Vent.ALL) {
                    coolant.produce(Fluids.WATER, intake);
                }
            }
        }
        distributeEnergy(energy, parts.stream().filter(PowerPortEntity.class::isInstance).map(PowerPortEntity.class::cast).toList());
        if (age % 10 == 0) {
            showRotor();
        }
    }

    private void showRotor() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("length", width(shaftDirection.getAxis()) - 2);
        int reach = 0;
        for (BlockPos blade : bladeSides.keySet()) {
            Direction side = bladeSides.get(blade);
            BlockPos shaft = parts(PartType.BEARING).getFirst().getBlockPos();
            reach = Math.max(reach, Math.abs(blade.get(side.getAxis()) - shaft.get(side.getAxis())));
        }
        tag.putInt("reach", reach);
        tag.putInt("rpm", Math.round(rpm() / 10) * 10);
        tag.putBoolean("visible", hasGlass);
        parts(PartType.BEARING).getFirst().showClients(tag);
    }

    // --- use ---

    @Override
    public EnergyStore energy() {
        return energy;
    }

    @Override
    public int chargeRate() {
        return tier.turbineCharge;
    }

    @Override
    public Tank fluidIn() {
        return vapor;
    }

    @Override
    public Tank fluidOut() {
        return coolant;
    }

    public int mass() {
        return mass;
    }

    public double generated() {
        return generated;
    }

    public void setEngaged(boolean engaged) {
        this.engaged = engaged;
    }

    public boolean engaged() {
        return engaged;
    }

    public int flow() {
        return flow;
    }

    public void setFlow(int flow) {
        this.flow = Math.clamp(flow, 0, tier.maxFlow);
    }

    public void setVent(Vent vent) {
        this.vent = vent;
    }

    @Override
    public void action(ServerPlayer player, String action, int value) {
        switch (action) {
            case "coils" -> engaged = value != 0;
            case "flow" -> setFlow(value);
            case "vent" -> vent = Vent.values()[Math.clamp(value, 0, 2)];
            default -> super.action(player, action, value);
        }
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putFloat("rpm", rpm());
        tag.putInt("max_rpm", tier.maxRpm);
        tag.putInt("blades", blades);
        tag.putInt("blade_capacity", blades * fluidPerBlade);
        tag.putFloat("efficiency", efficiency);
        tag.putInt("vapor_used", vaporUsed);
        tag.putInt("flow", flow);
        tag.putInt("max_flow", tier.maxFlow);
        tag.putInt("vent", vent.ordinal());
        tag.putBoolean("coils", engaged);
        tag.putDouble("generated", generated);
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        vapor.gui(tag, "vapor");
        coolant.gui(tag, "coolant");
    }

    @Override
    protected void save(ValueOutput output) {
        output.putFloat("rotorEnergy", rotorEnergy);
        output.putBoolean("engaged", engaged);
        output.putInt("vent", vent.ordinal());
        output.putInt("flow", flow);
        output.putLong("energy", energy.amount());
        vapor.serialize(output.child("vapor"));
        coolant.serialize(output.child("coolant"));
    }

    @Override
    protected void load(ValueInput input) {
        rotorEnergy = Math.max(0, input.getFloatOr("rotorEnergy", 0));
        engaged = input.getBooleanOr("engaged", true);
        vent = Vent.values()[Math.clamp(input.getIntOr("vent", 0), 0, 2)];
        setFlow(input.getIntOr("flow", tier.maxFlow));
        energy.set(input.getLongOr("energy", 0));
        loadTank(input, "vapor", vapor);
        loadTank(input, "coolant", coolant);
    }
}
