package industrialnexus.back;

import com.mojang.blaze3d.vertex.BufferBuilder;

public record MeshData(BufferBuilder.RenderedBuffer buffer) implements AutoCloseable {
    @Override
    public void close() { buffer.release(); }
}
