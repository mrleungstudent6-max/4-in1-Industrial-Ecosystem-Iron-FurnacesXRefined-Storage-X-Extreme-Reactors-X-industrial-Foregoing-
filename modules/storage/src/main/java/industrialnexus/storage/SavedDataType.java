package industrialnexus.storage;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import org.jspecify.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

/** Data that a level saves, described by a codec as Minecraft has it from 1.21.5 on. The files look the same. */
public record SavedDataType<T extends SavedData>(String id, Function<ServerLevel, T> factory, Function<ServerLevel, Codec<T>> codec) {
    public SavedDataType(String id, Supplier<T> factory, Codec<T> codec) {
        this(id, level -> factory.get(), level -> codec);
    }

    // The game asks for a data fixer type; this one has no fixes for unknown data.
    private SavedData.Factory<T> game(ServerLevel level) {
        return new SavedData.Factory<>(() -> factory.apply(level), (tag, registries) -> codec.apply(level).parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow(), DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    }

    public @Nullable T get(ServerLevel level) {
        return level.getDataStorage().get(game(level), id);
    }

    public T computeIfAbsent(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(game(level), id);
    }

    /** What the data itself writes when its type is made from a codec only. */
    public static <T> CompoundTag save(Codec<T> codec, T data, CompoundTag tag, HolderLookup.Provider registries) {
        return (CompoundTag) codec.encode(data, registries.createSerializationContext(NbtOps.INSTANCE), tag).getOrThrow();
    }
}
