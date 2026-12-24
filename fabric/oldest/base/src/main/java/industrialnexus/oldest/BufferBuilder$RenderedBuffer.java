package industrialnexus.oldest;

import com.mojang.blaze3d.vertex.BufferBuilder;

/** What was put into a buffer. It is still in there. */
public record BufferBuilder$RenderedBuffer(BufferBuilder buffer) {
    public void release() {}
}
