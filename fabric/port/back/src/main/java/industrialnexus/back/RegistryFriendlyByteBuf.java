package industrialnexus.back;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;

/** A buffer that knows the registries. Its methods return what the modules expect. */
public class RegistryFriendlyByteBuf extends FriendlyByteBuf {
    private final RegistryAccess registries;

    public RegistryFriendlyByteBuf(ByteBuf buf, RegistryAccess registries) {
        super(buf);
        this.registries = registries;
    }

    public RegistryAccess registryAccess() { return registries; }

    public static RegistryFriendlyByteBuf of(FriendlyByteBuf buf) { return buf instanceof RegistryFriendlyByteBuf r ? r : new RegistryFriendlyByteBuf(buf, Back.registries()); }

    @Override
    public FriendlyByteBuf readBytes(byte[] into) { super.readBytes(into); return this; }

    @Override
    public FriendlyByteBuf writeBoolean(boolean value) { super.writeBoolean(value); return this; }

    @Override
    public FriendlyByteBuf writeInt(int value) { super.writeInt(value); return this; }

    @Override
    public FriendlyByteBuf writeLong(long value) { super.writeLong(value); return this; }
}
