package industrialnexus.extremereactors.entity;

import industrialnexus.storage.TagValueOutput;
import industrialnexus.storage.TagValueInput;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.Part;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.machine.Machine;
import industrialnexus.extremereactors.machine.MachineManager;
import industrialnexus.storage.RemovalAware;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import industrialnexus.storage.ValueInput;
import industrialnexus.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jspecify.annotations.Nullable;

/** The block entity of a device in the hull. Subclasses add what the different devices do. */
public class PartEntity extends BlockEntity implements MenuProvider, RemovalAware {
    public final Part part;
    private @Nullable Machine machine;
    /** The contents of a machine that is not complete at the moment; also saved while it is, see {@link #saveAdditional}. */
    public @Nullable CompoundTag contents;
    /** What the client knows for drawing. */
    protected CompoundTag shown = new CompoundTag();

    public PartEntity(BlockPos pos, BlockState state) {
        super(Content.entityType(((PartBlock) state.getBlock()).part), pos, state);
        this.part = ((PartBlock) state.getBlock()).part;
    }

    public PartType type() {
        return part.type();
    }

    public @Nullable Machine machine() {
        return machine;
    }

    public void attach(Machine machine) {
        this.machine = machine;
    }

    public void detach() {
        this.machine = null;
    }

    /** Called when the machine is complete and the blocks look right. */
    public void assembled() {
    }

    /** Called every tick by the machine. */
    public void serverTick() {
    }

    public void neighborChanged() {
    }

    /** The side of the machine this part is on. */
    public Direction facing() {
        return getBlockState().getValue(DeviceBlock.FACING);
    }

    protected ServerLevel server() {
        return (ServerLevel) level;
    }

    protected void save() {
        if (level != null) {
            level.blockEntityChanged(worldPosition);
        }
    }

    /** Changes the look without telling the neighbours. */
    protected void show(BlockState state) {
        if (level != null && state != getBlockState()) {
            level.setBlock(worldPosition, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    // --- ports ---

    public boolean isOutput() {
        BlockState state = getBlockState();
        return state.hasProperty(DeviceBlock.OUTPUT) && state.getValue(DeviceBlock.OUTPUT);
    }

    public void setOutput(boolean output) {
        if (getBlockState().hasProperty(DeviceBlock.OUTPUT) && output != isOutput()) {
            show(getBlockState().setValue(DeviceBlock.OUTPUT, output));
            level.invalidateCapabilities(worldPosition);
        }
    }

    protected void showLinked(boolean linked) {
        BlockState state = getBlockState();
        if (state.hasProperty(DeviceBlock.LINKED)) {
            show(state.setValue(DeviceBlock.LINKED, linked));
        }
    }

    public @Nullable EnergyHandler energyHandler() {
        return null;
    }

    public @Nullable ResourceHandler<FluidResource> fluidHandler() {
        return null;
    }

    public @Nullable ResourceHandler<ItemResource> itemHandler() {
        return null;
    }

    /** The items inside this part, which drop when it is broken and can be shown in its menu. */
    public @Nullable ItemStacksResourceHandler items() {
        return null;
    }

    // --- life ---

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server && type() == PartType.CONTROLLER) {
            MachineManager.get(server).add(worldPosition);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel server) {
            MachineManager.get(server).unloaded(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (machine != null && level instanceof ServerLevel server) {
            MachineManager.get(server).removed(this);
        }
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        RemovalAware.super.preRemoveSideEffects(pos, state);
        if (level instanceof ServerLevel server) {
            MachineManager.get(server).removed(this);
            ItemStacksResourceHandler items = items();
            if (items != null) {
                items.copyToList().forEach(stack -> Containers.dropItemStack(server, pos.getX(), pos.getY(), pos.getZ(), stack));
            }
        }
    }

    // --- saving and drawing ---

    @Override
    protected final void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveAdditional(TagValueOutput.create(registries, tag));
    }

    protected void saveAdditional(ValueOutput output) {
        CompoundTag data = machine != null && machine.master() == this ? machine.contents() : contents;
        if (data != null) {
            output.store("machine", CompoundTag.CODEC, data);
        }
    }

    @Override
    protected final void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadAdditional(TagValueInput.create(registries, tag));
    }

    protected void loadAdditional(ValueInput input) {
        input.read("shown", CompoundTag.CODEC).ifPresent(tag -> {
            shown = tag;
            shownChanged();
        });
        contents = input.read("machine", CompoundTag.CODEC).orElse(null);
    }

    /** Sends what the client needs for drawing, if it changed. */
    public void showClients(CompoundTag tag) {
        if (!tag.equals(shown)) {
            shown = tag;
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public CompoundTag shown() {
        return shown;
    }

    protected void shownChanged() {
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("shown", shown.copy());
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // --- menu ---

    public boolean hasMenu() {
        return false;
    }

    /** Slots of {@link #items()} in the menu, as x and y pairs. */
    public int[] slotPositions() {
        return new int[0];
    }

    /** What the menu shows; read by the screen. */
    public void gui(CompoundTag tag) {
        if (getBlockState().hasProperty(DeviceBlock.OUTPUT)) {
            tag.putBoolean("output", isOutput());
        }
    }

    /** Something the player did in the menu. */
    public void action(ServerPlayer player, String action, int value, String text) {
        if (action.equals("output")) {
            setOutput(value != 0);
        }
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new industrialnexus.extremereactors.net.PartMenu(id, inventory, this);
    }
}
