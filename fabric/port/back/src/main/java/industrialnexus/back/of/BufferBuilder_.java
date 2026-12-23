package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.BufferBuilder;
import industrialnexus.back.MeshData;
import org.jetbrains.annotations.Nullable;

public final class BufferBuilder_ {
    private BufferBuilder_() {}

    public static @Nullable MeshData build(BufferBuilder builder) {
        BufferBuilder.RenderedBuffer buffer = builder.endOrDiscardIfEmpty();
        return buffer == null ? null : new MeshData(buffer);
    }

    public static MeshData buildOrThrow(BufferBuilder builder) { return new MeshData(builder.end()); }

    // With their own first parameter Java need not look at the class of the client to know that they may be called.
    public static com.mojang.blaze3d.vertex.VertexConsumer addVertex(BufferBuilder c, float x, float y, float z) { return VertexConsumer_.addVertex(c, x, y, z); }

    public static com.mojang.blaze3d.vertex.VertexConsumer addVertex(BufferBuilder c, org.joml.Matrix4f matrix, float x, float y, float z) { return VertexConsumer_.addVertex(c, matrix, x, y, z); }
}
