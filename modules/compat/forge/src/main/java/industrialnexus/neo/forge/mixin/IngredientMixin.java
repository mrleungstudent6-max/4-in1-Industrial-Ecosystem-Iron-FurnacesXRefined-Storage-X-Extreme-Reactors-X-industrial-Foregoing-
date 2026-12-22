package industrialnexus.neo.forge.mixin;

import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Forge's codec fails for an empty place, so no shaped recipe with a gap could be sent to clients. */
@Mixin(Ingredient.class)
public abstract class IngredientMixin {
    @Shadow @Final public static StreamCodec<RegistryFriendlyByteBuf, Ingredient> CONTENTS_STREAM_CODEC;
    @Shadow @Final @Mutable public static StreamCodec<RegistryFriendlyByteBuf, Optional<Ingredient>> OPTIONAL_CONTENTS_STREAM_CODEC;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void nexus$gaps(CallbackInfo info) { OPTIONAL_CONTENTS_STREAM_CODEC = ByteBufCodecs.optional(CONTENTS_STREAM_CODEC); }
}
