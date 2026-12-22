package industrialnexus.extremereactors.entity;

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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

/** The item injectors of the reprocessor and fluidizer, and the output of the reprocessor. */
public class ItemPortEntity extends PartEntity {
    private final ItemStacksResourceHandler items = new ItemStacksResourceHandler(1) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return type() != PartType.OUTPUT_PORT && accepts(resource.toStack());
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previous) {
            save();
        }
    };
    private @Nullable BlockCapabilityCache<ResourceHandler<ItemResource>, Direction> outside;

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
        return items.getResource(0).toStack(items.getAmountAsInt(0));
    }

    public void shrink(int count) {
        int left = items.getAmountAsInt(0) - count;
        items.set(0, left <= 0 ? ItemResource.EMPTY : items.getResource(0), Math.max(0, left));
    }

    public boolean fits(ItemStack stack) {
        ItemStack now = stack();
        return now.isEmpty() || ItemStack.isSameItemSameComponents(now, stack) && now.getCount() + stack.getCount() <= now.getMaxStackSize();
    }

    public void add(ItemStack stack) {
        items.set(0, ItemResource.of(stack), items.getAmountAsInt(0) + stack.getCount());
    }

    @Override
    public ItemStacksResourceHandler items() {
        return items;
    }

    @Override
    public ResourceHandler<ItemResource> itemHandler() {
        boolean output = type() == PartType.OUTPUT_PORT;
        return new PortAccess<>(items, !output, output);
    }

    @Override
    public void assembled() {
        outside = BlockCapabilityCache.create(Capabilities.Item.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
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
            ResourceHandler<ItemResource> other = outside.getCapability();
            showLinked(other != null);
            if (other != null && type() == PartType.OUTPUT_PORT && items.getAmountAsInt(0) > 0) {
                ResourceHandlerUtil.moveStacking(itemHandler(), other, r -> true, 64, null);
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        items.serialize(output.child("items"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("items").ifPresent(items::deserialize);
    }
}
