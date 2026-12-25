// Written for Industrial Nexus (2026-12).
package industrialnexus.extremereactors.client.past;

import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/** What a renderer has to know of the camera. */
public final class CameraRenderState {
    public final Vec3 pos;
    public final Quaternionf orientation;

    public CameraRenderState(Camera camera) {
        pos = camera.getPosition();
        orientation = new Quaternionf(camera.rotation());
    }
}
