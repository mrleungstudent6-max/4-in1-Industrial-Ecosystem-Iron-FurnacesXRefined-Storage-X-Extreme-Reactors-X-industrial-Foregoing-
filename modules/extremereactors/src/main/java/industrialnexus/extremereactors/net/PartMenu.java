package industrialnexus.extremereactors.net;

import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.items.SlotItemHandler;
import industrialnexus.extremereactors.machine.Items;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** The menu of every part. The part tells which slots it has; everything else is sent as {@link Payloads.State}. */
public class PartMenu extends AbstractContainerMenu {
    /** Where the slots of the player start. */
    public static final int INVENTORY_X = 31;
    public static final int INVENTORY_Y = 81;

    /** Null on a client that does not have the block (yet, or any more); the screen then closes itself. */
    public final @Nullable PartEntity entity;
    private final Player player;
    private final int slotCount;
    /** The last state sent, or received on the client. */
    public CompoundTag state = new CompoundTag();
    private int age;

    public PartMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(id, inventory, (PartEntity) inventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    public PartMenu(int id, Inventory inventory, PartEntity entity) {
        super(Content.MENU.get(), id);
        this.entity = entity;
        this.player = inventory.player;
        Items items = entity == null ? null : entity.items();
        int[] positions = entity == null ? new int[0] : entity.slotPositions();
        slotCount = items == null ? 0 : positions.length / 2;
        for (int i = 0; i < slotCount; i++) {
            addSlot(new SlotItemHandler(items, i, positions[2 * i], positions[2 * i + 1]));
        }
        if (slotCount > 0) {
            for (int i = 0; i < 36; i++) {
                int row = i / 9;
                addSlot(new Slot(inventory, i, INVENTORY_X + i % 9 * 18, INVENTORY_Y + (row == 0 ? 58 : (row - 1) * 18)));
            }
        }
    }

    /** The server sends the contents of a menu this client could not build; there is no slot to put them in. */
    @Override
    public void setItem(int slot, int stateId, ItemStack stack) {
        if (!missing()) {
            super.setItem(slot, stateId, stack);
        }
    }

    @Override
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        if (!missing()) {
            super.initializeContents(stateId, items, carried);
        }
    }

    public boolean missing() {
        return entity == null;
    }

    public boolean hasSlots() {
        return slotCount > 0;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (player instanceof ServerPlayer server && age++ % 4 == 0) {
            CompoundTag now = new CompoundTag();
            entity.gui(now);
            if (!now.equals(state) || age == 1) {
                state = now;
                PacketDistributor.sendToPlayer(server, new Payloads.State(containerId, now));
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        boolean moved = index < slotCount ? moveItemStackTo(stack, slotCount, slots.size(), true) : moveItemStackTo(stack, 0, slotCount, false);
        if (!moved) {
            return ItemStack.EMPTY;
        }
        slot.setByPlayer(stack.isEmpty() ? ItemStack.EMPTY : stack);
        slot.setChanged();
        return stack.getCount() == before.getCount() ? ItemStack.EMPTY : before;
    }

    @Override
    public boolean stillValid(Player player) {
        return entity != null && !entity.isRemoved() && player.canInteractWithBlock(entity.getBlockPos(), 4)
                && (player.level().isClientSide() || entity.machine() != null);
    }
}
