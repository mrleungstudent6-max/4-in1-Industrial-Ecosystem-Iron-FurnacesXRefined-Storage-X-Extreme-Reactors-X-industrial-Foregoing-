package industrialnexus.back.of;

import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class ResourceLocation_ {
    public static final StreamCodec<Object, ResourceLocation> STREAM_CODEC = ByteBufCodecs.simple(FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::readResourceLocation);

    private ResourceLocation_() {}

    public static ResourceLocation fromNamespaceAndPath(String namespace, String path) { return new ResourceLocation(namespace, path); }

    public static ResourceLocation parse(String id) { return new ResourceLocation(id); }

    public static ResourceLocation withDefaultNamespace(String path) { return new ResourceLocation("minecraft", path); }
}
