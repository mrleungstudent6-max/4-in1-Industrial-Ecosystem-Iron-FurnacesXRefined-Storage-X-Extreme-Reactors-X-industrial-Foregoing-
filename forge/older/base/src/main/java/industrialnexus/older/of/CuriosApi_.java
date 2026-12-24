package industrialnexus.older.of;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.util.LazyOptional;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

public final class CuriosApi_ {
    private CuriosApi_() {}

    public static LazyOptional<ICuriosItemHandler> getCuriosInventory(LivingEntity entity) { return CuriosApi.getCuriosHelper().getCuriosHandler(entity); }
}
