package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.BufferUploader;
import industrialnexus.back.MeshData;

public final class BufferUploader_ {
    private BufferUploader_() {}

    public static void drawWithShader(MeshData mesh) { BufferUploader.drawWithShader(mesh.buffer()); }
}
