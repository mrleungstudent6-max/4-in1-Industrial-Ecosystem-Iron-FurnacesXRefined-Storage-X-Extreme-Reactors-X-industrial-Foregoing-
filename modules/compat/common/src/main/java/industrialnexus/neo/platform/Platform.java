package industrialnexus.neo.platform;

import industrialnexus.neo.neoforge.client.model.data.ModelData;
import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Path;
import java.util.List;

/** What the compatibility layer needs from a mod loader. */
public interface Platform {
    /** A mod: {@code nexus} is true for those that were written against the NeoForge interfaces and are loaded by this layer. */
    record ModInfo(String id, String name, String version, List<Path> roots, String authors, boolean nexus) {}

    boolean isClient();

    boolean isDevelopment();

    Path configDir();

    Path gameDir();

    List<ModInfo> mods();

    boolean isModLoaded(String id);

    <T extends CustomPacketPayload> void registerPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                         @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient);

    <T> void registerRegistry(Registry<T> registry, boolean synced);

    /** Looks for the ability of a block that does not belong to this layer. */
    <T, C> @Nullable T findBlock(BlockCapability<T, C> capability, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity entity, C context);

    <T, C> @Nullable T findItem(ItemCapability<T, C> capability, ItemStack stack, C context);

    /** Called when the abilities of the bundled mods are known, to show them to other mods. */
    void exposeCapabilities();

    /** What is left of an item that was used to craft or burn. */
    ItemStack remainder(ItemStack stack);
    /** How long an item burns, in ticks. */
    int burnTime(ItemStack stack);

    /** What a block entity gives to the model of its block, taken when its chunk section is drawn. */
    ModelData modelData(BlockGetter level, BlockPos pos);
}
