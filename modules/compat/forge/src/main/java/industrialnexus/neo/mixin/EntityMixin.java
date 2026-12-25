package industrialnexus.neo.mixin;

import net.minecraftforge.common.extensions.IForgeEntity;
import net.minecraft.world.entity.item.ItemEntity;
import java.util.Collection;
import industrialnexus.neo.ext.DropCapture;
import industrialnexus.neo.ext.EntityData;
import industrialnexus.neo.ext.IEntityExt;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.EntityMountEvent;
import net.minecraft.world.entity.Entity;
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

    @Override
    public EntityData nexus$data() {
        if (nexus$data == null) nexus$data = new EntityData();
        return nexus$data;
    }

    /** Forge has this itself. */
    @Override
    public @Nullable Collection<ItemEntity> nexus$capture(@Nullable Collection<ItemEntity> into) { return ((IForgeEntity) this).captureDrops(into); }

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
