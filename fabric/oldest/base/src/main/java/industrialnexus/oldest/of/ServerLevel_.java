package industrialnexus.oldest.of;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.StructureFeatureManager;

public final class ServerLevel_ {
    private ServerLevel_() {}

    public static StructureFeatureManager structureManager(ServerLevel level) { return level.structureFeatureManager(); }
}
