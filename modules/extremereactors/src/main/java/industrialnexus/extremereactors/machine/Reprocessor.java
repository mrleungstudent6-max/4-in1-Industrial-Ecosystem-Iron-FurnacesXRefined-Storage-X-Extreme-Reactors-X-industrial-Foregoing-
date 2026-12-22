package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.FluidInjectorEntity;
import industrialnexus.extremereactors.entity.ItemPortEntity;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import industrialnexus.extremereactors.recipe.ReprocessorRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Turns waste and a fluid into something useful. Always 3 by 7 by 3 blocks. */
public class Reprocessor extends Machine {
    private static final PartType[] NEEDED = {PartType.CONTROLLER, PartType.SOLID_INJECTOR, PartType.FLUID_INJECTOR,
            PartType.OUTPUT_PORT, PartType.POWER_PORT, PartType.COLLECTOR};
    private static final String[] MISSING = {"missing_controller", "missing_wasteinjector", "missing_fluidinjector",
            "missing_outputport", "missing_powerport", "missing_collector"};

    private final EnergyStore energy = new EnergyStore();
    private ItemPortEntity input;
    private ItemPortEntity output;
    private FluidInjectorEntity fluid;
    private int progress;
    private @Nullable ItemStack making;

    @Override
    protected int maxSide() {
        return 3;
    }

    @Override
    protected int maxHeight() {
        return 7;
    }

    @Override
    protected void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem {
        if (!state.isAir()) {
            throw new Problem(pos, key("invalid_block"), Problem.name(state.getBlock()));
        }
    }

    @Override
    protected void checkWhole() throws Problem {
        if (width(Direction.Axis.Y) != 7) {
            throw new Problem(null, "gui.bigreactors.rewrite.too_small", 3, 7, 3);
        }
        for (int i = 0; i < NEEDED.length; i++) {
            if (count(NEEDED[i]) != 1) {
                throw new Problem(null, key(MISSING[i]));
            }
        }
        BlockPos collector = parts(PartType.COLLECTOR).getFirst().getBlockPos();
        if (collector.getY() != min.getY()) {
            throw new Problem(collector, key("invalid_collector_position"));
        }
        input = (ItemPortEntity) parts(PartType.SOLID_INJECTOR).getFirst();
        output = (ItemPortEntity) parts(PartType.OUTPUT_PORT).getFirst();
        fluid = (FluidInjectorEntity) parts(PartType.FLUID_INJECTOR).getFirst();
    }

    @Override
    protected void prepare() {
        energy.setCapacity(5000);
    }

    private @Nullable ReprocessorRecipe recipe() {
        ItemStack stack = input.stack();
        if (stack.isEmpty() || fluid.tank().amount() == 0) {
            return null;
        }
        for (ReprocessorRecipe recipe : MachineRecipe.all(level, Content.REPROCESSOR_RECIPE.get())) {
            if (recipe.waste().test(stack) && recipe.fluid().test(fluid.stack())) {
                return recipe;
            }
        }
        return null;
    }

    @Override
    protected void tick() {
        ReprocessorRecipe recipe = active ? recipe() : null;
        if (recipe == null) {
            if (active) {
                progress = 0;
            }
            making = null;
        } else {
            ItemStack result = recipe.result().create();
            making = result;
            if (output.fits(result) && energy.consume(ReprocessorRecipe.ENERGY) && ++progress >= ReprocessorRecipe.TICKS) {
                progress = 0;
                input.shrink(recipe.waste().count());
                fluid.tank().setAmount(fluid.tank().amount() - recipe.fluid().amount());
                output.add(result);
            }
        }
        if (age % 5 == 0) {
            showCollector();
        }
    }

    /** The collector draws the item that is being made. */
    private void showCollector() {
        CompoundTag tag = new CompoundTag();
        if (making != null) {
            tag.putString("item", BuiltInRegistries.ITEM.getKey(making.getItem()).toString());
            tag.putInt("progress", progress * 10 / ReprocessorRecipe.TICKS);
        }
        parts(PartType.COLLECTOR).getFirst().showClients(tag);
    }

    @Override
    public EnergyStore energy() {
        return energy;
    }

    @Override
    public void action(ServerPlayer player, String action, int value) {
        if (action.equals("void")) {
            fluid.tank().clear();
        } else {
            super.action(player, action, value);
        }
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putInt("progress", progress);
        tag.putInt("ticks", ReprocessorRecipe.TICKS);
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        fluid.tank().gui(tag, "tank");
        item(tag, "input", input.stack());
        item(tag, "output", output.stack());
    }

    static void item(CompoundTag tag, String key, ItemStack stack) {
        if (!stack.isEmpty()) {
            tag.putString(key, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            tag.putInt(key + "_count", stack.getCount());
        }
    }

    @Override
    protected void save(ValueOutput output) {
        output.putLong("energy", energy.amount());
        output.putInt("progress", progress);
    }

    @Override
    protected void load(ValueInput input) {
        energy.set(input.getLongOr("energy", 0));
        progress = input.getIntOr("progress", 0);
    }
}
