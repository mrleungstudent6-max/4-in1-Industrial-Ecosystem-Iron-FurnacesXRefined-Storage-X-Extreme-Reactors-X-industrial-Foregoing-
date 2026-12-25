package industrialnexus.neo.neoforge.client.event;

import com.mojang.serialization.MapCodec;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import industrialnexus.neo.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;

/** Asks for the kinds of models that a block state file may name with "type". */
public class RegisterBlockStateModels extends Event implements IModBusEvent {
    public static final Map<ResourceLocation, MapCodec<? extends CustomUnbakedBlockStateModel>> MODELS = new ConcurrentHashMap<>();

    public void registerModel(ResourceLocation id, MapCodec<? extends CustomUnbakedBlockStateModel> codec) { MODELS.put(id, codec); }
}
