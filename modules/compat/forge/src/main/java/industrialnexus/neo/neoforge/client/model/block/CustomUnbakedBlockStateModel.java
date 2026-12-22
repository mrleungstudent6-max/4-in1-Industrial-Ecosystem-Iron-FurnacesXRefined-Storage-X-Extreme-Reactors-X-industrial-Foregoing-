package industrialnexus.neo.neoforge.client.model.block;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import industrialnexus.neo.neoforge.client.registries.NeoForgeClientRegistries;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.resources.Identifier;

/** A model for a block state that the code of a mod makes. */
public interface CustomUnbakedBlockStateModel extends BlockStateModel.Unbaked {
    MapCodec<? extends CustomUnbakedBlockStateModel> codec();

    /** Reads such a model where the file names a kind that a bundled mod registered, and what vanilla reads everywhere else. */
    static Codec<BlockStateModel.Unbaked> orVanilla(Codec<BlockStateModel.Unbaked> vanilla) {
        return Codec.of(vanilla, new Decoder<>() {
            @Override
            public <T> DataResult<Pair<BlockStateModel.Unbaked, T>> decode(DynamicOps<T> ops, T input) {
                Identifier type = ops.get(input, "type").flatMap(ops::getStringValue).result().map(Identifier::tryParse).orElse(null);
                MapCodec<? extends CustomUnbakedBlockStateModel> codec = type == null ? null : NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE.getValue(type);
                return codec == null ? vanilla.decode(ops, input) : codec.codec().decode(ops, input).map(pair -> pair.mapFirst(model -> model));
            }
        });
    }
}
