package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.FluidInjectorEntity;
import industrialnexus.extremereactors.entity.ItemPortEntity;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.recipe.FluidizerRecipe;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Melts items, or mixes two items or two fluids, into a fluid. */
public class Fluidizer extends Machine {
    private static final int TANK_PER_BLOCK = 4000;

    private final EnergyStore energy = new EnergyStore();
    private final Tank output = new Tank(0, fluid -> false);
    private List<ItemPortEntity> solids = List.of();
    private List<FluidInjectorEntity> fluids = List.of();
    private int progress;
    private int ticks = 1;

    /** A recipe with what it does to the injectors. */
    private record Job(FluidizerRecipe recipe, Runnable consume) {
    }

    @Override
    protected int maxSide() {
        return Config.FLUIDIZER_SIZE.get();
    }

    @Override
    protected int maxHeight() {
        return Config.FLUIDIZER_HEIGHT.get();
    }

    @Override
    protected void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem {
        if (!state.isAir()) {
            throw new Problem(pos, key("invalid_block"), Problem.name(state.getBlock()));
        }
    }

    @Override
    protected void checkWhole() throws Problem {
        if (count(PartType.CONTROLLER) != 1) {
            throw new Problem(null, key("missing_controller"));
        }
        int solid = count(PartType.SOLID_INJECTOR), fluid = count(PartType.FLUID_INJECTOR);
        if (!(fluid == 0 && (solid == 1 || solid == 2) || solid == 0 && fluid == 2)) {
            throw new Problem(null, key("invalid_injectors"));
        }
        if (count(PartType.OUTPUT_PORT) == 0) {
            throw new Problem(null, key("missing_outputport"));
        }
        if (count(PartType.POWER_PORT) == 0) {
            throw new Problem(null, key("missing_powerport"));
        }
        solids = parts(PartType.SOLID_INJECTOR).stream().map(ItemPortEntity.class::cast).toList();
        fluids = parts(PartType.FLUID_INJECTOR).stream().map(FluidInjectorEntity.class::cast).toList();
    }

    @Override
    protected void prepare() {
        energy.setCapacity(50_000);
        output.setCapacity(volume() * TANK_PER_BLOCK);
    }

    private @Nullable Job job() {
        if (solids.size() == 1) {
            ItemPortEntity injector = solids.getFirst();
            ItemStack stack = injector.stack();
            for (var recipe : MachineRecipe.all(level, Content.FLUIDIZER_SOLID_RECIPE.get())) {
                if (!stack.isEmpty() && recipe.ingredient().test(stack)) {
                    return new Job(recipe, () -> injector.shrink(recipe.ingredient().count()));
                }
            }
        } else if (solids.size() == 2) {
            for (int order = 0; order < 2; order++) {
                ItemPortEntity a = solids.get(order), b = solids.get(1 - order);
                for (var recipe : MachineRecipe.all(level, Content.FLUIDIZER_SOLID_MIX_RECIPE.get())) {
                    if (recipe.ingredient1().test(a.stack()) && recipe.ingredient2().test(b.stack())) {
                        return new Job(recipe, () -> {
                            a.shrink(recipe.ingredient1().count());
                            b.shrink(recipe.ingredient2().count());
                        });
                    }
                }
            }
        } else if (fluids.size() == 2) {
            for (int order = 0; order < 2; order++) {
                FluidInjectorEntity a = fluids.get(order), b = fluids.get(1 - order);
                for (var recipe : MachineRecipe.all(level, Content.FLUIDIZER_FLUID_MIX_RECIPE.get())) {
                    if (recipe.ingredient1().test(a.stack()) && recipe.ingredient2().test(b.stack())) {
                        return new Job(recipe, () -> {
                            a.tank().setAmount(a.tank().amount() - recipe.ingredient1().amount());
                            b.tank().setAmount(b.tank().amount() - recipe.ingredient2().amount());
                        });
                    }
                }
            }
        }
        return null;
    }

    @Override
    protected void tick() {
        Job job = active ? job() : null;
        if (job == null) {
            if (active) {
                progress = 0;
            }
        } else {
            FluidStack result = job.recipe.result().create();
            ticks = job.recipe.ticks();
            boolean fits = output.space() >= result.getAmount() && (output.amount() == 0 || output.getResource(0).equals(FluidResource.of(result)));
            if (fits && energy.consume(job.recipe.energyPerTick()) && ++progress >= ticks) {
                progress = 0;
                job.consume.run();
                output.produce(result.getFluid(), result.getAmount());
            }
        }
        if (age % 10 == 0) {
            showFluid();
        }
    }

    /** The controller draws the fluid inside. */
    private void showFluid() {
        CompoundTag tag = new CompoundTag();
        if (hasGlass && output.amount() > 0) {
            tag.putString("fluid", BuiltInRegistries.FLUID.getKey(output.fluid()).toString());
            tag.putInt("level", (int) Math.ceil(output.amount() * 100.0 / output.capacity()));
            tag.putIntArray("box", new int[]{min.getX() + 1, min.getY() + 1, min.getZ() + 1, max.getX(), max.getY(), max.getZ()});
        }
        for (PartEntity controller : parts(PartType.CONTROLLER)) {
            controller.showClients(tag);
        }
    }

    public Tank output() {
        return output;
    }

    @Override
    public EnergyStore energy() {
        return energy;
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putInt("progress", progress);
        tag.putInt("ticks", ticks);
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        output.gui(tag, "tank");
        for (int i = 0; i < solids.size(); i++) {
            Reprocessor.item(tag, "input" + i, solids.get(i).stack());
        }
        for (int i = 0; i < fluids.size(); i++) {
            fluids.get(i).tank().gui(tag, "fluid" + i);
        }
    }

    @Override
    protected void save(ValueOutput out) {
        out.putLong("energy", energy.amount());
        out.putInt("progress", progress);
        output.serialize(out.child("output"));
    }

    @Override
    protected void load(ValueInput input) {
        energy.set(input.getLongOr("energy", 0));
        progress = input.getIntOr("progress", 0);
        loadTank(input, "output", output);
    }
}
