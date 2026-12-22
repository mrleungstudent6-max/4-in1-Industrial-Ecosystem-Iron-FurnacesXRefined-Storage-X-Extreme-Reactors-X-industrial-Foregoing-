package industrialnexus.neo.neoforge.client.registries;

import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import industrialnexus.neo.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class NeoForgeClientRegistries {
    private NeoForgeClientRegistries() {}

    public static final class Keys {
        /** The kinds of models that a block state file may name with "type". */
        public static final ResourceKey<Registry<MapCodec<? extends CustomUnbakedBlockStateModel>>> BLOCK_STATE_MODEL_TYPE = ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("industrialnexus", "block_state_model_type"));

        private Keys() {}
    }

    public static final Registry<MapCodec<? extends CustomUnbakedBlockStateModel>> BLOCK_STATE_MODEL_TYPE = new MappedRegistry<>(Keys.BLOCK_STATE_MODEL_TYPE, Lifecycle.stable());
}
