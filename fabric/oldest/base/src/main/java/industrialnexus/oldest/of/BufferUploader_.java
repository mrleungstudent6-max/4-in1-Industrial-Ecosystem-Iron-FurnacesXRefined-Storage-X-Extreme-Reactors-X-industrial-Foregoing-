package industrialnexus.oldest.of;

import com.mojang.blaze3d.vertex.BufferUploader;
import industrialnexus.oldest.BufferBuilder$RenderedBuffer;

public final class BufferUploader_ {
    private BufferUploader_() {}

    public static void drawWithShader(BufferBuilder$RenderedBuffer mesh) { BufferUploader.end(mesh.buffer()); }
}
