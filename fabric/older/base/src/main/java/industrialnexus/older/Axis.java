package industrialnexus.older;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;

/** Directions to turn around. */
public interface Axis {
    Axis XN = turn(Vector3f.XN), XP = turn(Vector3f.XP), YN = turn(Vector3f.YN), YP = turn(Vector3f.YP), ZN = turn(Vector3f.ZN), ZP = turn(Vector3f.ZP);

    private static Axis turn(Vector3f around) { return around::rotation; }

    Quaternion rotation(float angle);

    default Quaternion rotationDegrees(float angle) { return rotation(angle * (float) (Math.PI / 180)); }
}
