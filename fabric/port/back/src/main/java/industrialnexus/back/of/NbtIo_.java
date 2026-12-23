package industrialnexus.back.of;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;

public final class NbtIo_ {
    private NbtIo_() {}

    public static void writeCompressed(CompoundTag tag, Path to) throws IOException { try (var out = Files.newOutputStream(to)) { NbtIo.writeCompressed(tag, out); } }
}
