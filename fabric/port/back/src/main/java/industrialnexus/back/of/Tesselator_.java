package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

public final class Tesselator_ {
    private Tesselator_() {}

    public static BufferBuilder begin(Tesselator tesselator, VertexFormat.Mode mode, VertexFormat format) {
        BufferBuilder builder = tesselator.getBuilder();
        builder.begin(mode, format);
        return builder;
    }
}
