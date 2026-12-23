package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.machine.Items;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.items.IItemHandler;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.machine.PortAccess;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/** The item injectors of the reprocessor and fluidizer, and the output of the reprocessor. */
public class ItemPortEntity extends PartEntity {
    private final Items items = new Items(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return type() != PartType.OUTPUT_PORT && accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            save();
        }
    };
    private @Nullable BlockCapabilityCache<IItemHandler, Direction> outside;

    public ItemPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    private boolean accepts(ItemStack stack) {
        if (!(level instanceof ServerLevel server)) {
            return true; // the server decides
        }
        if (part.kind() == Kind.REPROCESSOR) {
            return MachineRecipe.all(server, Content.REPROCESSOR_RECIPE.get()).stream().anyMatch(r -> r.waste().ingredient().test(stack));
        }
        return MachineRecipe.all(server, Content.FLUIDIZER_SOLID_RECIPE.get()).stream().anyMatch(r -> r.ingredient().ingredient().test(stack))
                || MachineRecipe.all(server, Content.FLUIDIZER_SOLID_MIX_RECIPE.get()).stream()
                .anyMatch(r -> r.ingredient1().ingredient().test(stack) || r.ingredient2().ingredient().test(stack));
    }

    public ItemStack stack() {
        return items.getStackInSlot(0);
    }

    public void shrink(int count) {
        items.setCount(0, items.count(0) - count);
    }

    public boolean fits(ItemStack stack) {
        ItemStack now = stack();
        return now.isEmpty() || ItemStack.isSameItemSameComponents(now, stack) && now.getCount() + stack.getCount() <= now.getMaxStackSize();
    }

    public void add(ItemStack stack) {
        items.setStackInSlot(0, stack.copyWithCount(items.count(0) + stack.getCount()));
    }

    @Override
    public Items items() {
        return items;
    }

    @Override
    public PortAccess.Slots itemHandler() {
        return new PortAccess.Slots(items, 0, 1, type() == PartType.OUTPUT_PORT ? 0 : 1);
    }

    @Override
    public void assembled() {
        outside = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
        showLinked(outside.getCapability() != null);
    }

    @Override
    public void detach() {
        super.detach();
        outside = null;
    }

    @Override
    public void serverTick() {
        if (outside != null && machine().age() % 10 == 0) {
            IItemHandler other = outside.getCapability();
            showLinked(other != null);
            if (other != null && type() == PartType.OUTPUT_PORT && items.count(0) > 0) {
                itemHandler().push(0, other);
            }
        }
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public int[] slotPositions() {
        return new int[]{104, 42};
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.put("items", items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        items.deserializeNBT(registries, input.getCompound("items"));
    }
}
