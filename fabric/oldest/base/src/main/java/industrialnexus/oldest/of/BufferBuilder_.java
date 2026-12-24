package industrialnexus.oldest.of;

import com.mojang.blaze3d.vertex.BufferBuilder;
import industrialnexus.oldest.BufferBuilder$RenderedBuffer;

public final class BufferBuilder_ {
    private BufferBuilder_() {}

    public static BufferBuilder$RenderedBuffer end(BufferBuilder buffer) {
        buffer.end();
        return new BufferBuilder$RenderedBuffer(buffer);
    }

    public static BufferBuilder$RenderedBuffer endOrDiscardIfEmpty(BufferBuilder buffer) { return end(buffer); }
}
