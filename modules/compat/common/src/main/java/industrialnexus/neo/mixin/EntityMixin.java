package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import industrialnexus.neo.ext.DropCapture;
import industrialnexus.neo.ext.EntityData;
import industrialnexus.neo.ext.IEntityExt;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.EntityMountEvent;
import java.util.Collection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import industrialnexus.storage.TagValueInput;
import industrialnexus.storage.TagValueOutput;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements IEntityExt, DropCapture {
    @Unique
    private @Nullable EntityData nexus$data;
    @Unique
    private @Nullable Collection<ItemEntity> nexus$captured;

    @Override
    public EntityData nexus$data() {
        if (nexus$data == null) nexus$data = new EntityData();
        return nexus$data;
    }

    @Override
    public @Nullable Collection<ItemEntity> nexus$capture(@Nullable Collection<ItemEntity> into) {
        Collection<ItemEntity> before = nexus$captured;
        nexus$captured = into;
        return before;
    }

    @Override
    public @Nullable Collection<ItemEntity> captureDrops() { return nexus$captured; }

    @WrapOperation(method = "spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean nexus$drop(ServerLevel level, Entity drop, Operation<Boolean> original) {
        return nexus$captured != null && drop instanceof ItemEntity item ? nexus$captured.add(item) : original.call(level, drop);
    }

    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    private void nexus$save(CompoundTag tag, CallbackInfoReturnable<CompoundTag> info) { if (nexus$data != null) nexus$data.save(TagValueOutput.create(((Entity) (Object) this).registryAccess(), tag)); }

    @Inject(method = "load", at = @At("TAIL"))
    private void nexus$load(CompoundTag tag, CallbackInfo info) { nexus$data().load(TagValueInput.create(((Entity) (Object) this).registryAccess(), tag)); }

    @Inject(method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z", at = @At("HEAD"), cancellable = true)
    private void nexus$mount(Entity vehicle, boolean force, CallbackInfoReturnable<Boolean> info) {
        Entity self = (Entity) (Object) this;
        if (NeoForge.EVENT_BUS.post(new EntityMountEvent(self, vehicle, self.level(), true)).isCanceled()) info.setReturnValue(false);
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"), cancellable = true)
    private void nexus$dismount(CallbackInfo info) {
        Entity self = (Entity) (Object) this;
        if (self.getVehicle() != null && NeoForge.EVENT_BUS.post(new EntityMountEvent(self, self.getVehicle(), self.level(), false)).isCanceled()) info.cancel();
    }
}
