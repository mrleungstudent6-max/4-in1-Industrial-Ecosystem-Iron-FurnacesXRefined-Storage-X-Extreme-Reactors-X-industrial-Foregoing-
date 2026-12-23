package industrialnexus.back.of;

import industrialnexus.back.ExtendedScreenHandlerType$ExtendedFactory;
import industrialnexus.back.RegistryFriendlyByteBuf;
import industrialnexus.back.StreamCodec;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class ExtendedScreenHandlerType_ {
    private ExtendedScreenHandlerType_() {}

    public static ExtendedScreenHandlerType make(ExtendedScreenHandlerType$ExtendedFactory factory, StreamCodec codec) { return new ExtendedScreenHandlerType((id, inventory, buf) -> factory.create(id, inventory, codec.decode(RegistryFriendlyByteBuf.of(buf)))); }
}
