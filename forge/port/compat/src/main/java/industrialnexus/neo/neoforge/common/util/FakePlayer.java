package industrialnexus.neo.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import java.util.OptionalInt;
import java.util.function.Consumer;
import industrialnexus.back.RegistryFriendlyByteBuf;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.stats.Stat;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** The player that machines act as. Written for this version of the game; nobody listens to what it is sent. */
public class FakePlayer extends ServerPlayer {
    public FakePlayer(ServerLevel level, GameProfile name) {
        super(level.getServer(), level, name);
        this.connection = new Silent(level.getServer(), this);
        // The game would tell this one what the real player with this name achieves.
        ServerPlayer real = level.getServer().getPlayerList().getPlayer(getUUID());
        if (real != null) getAdvancements().setPlayer(real);
    }

    public boolean isFakePlayer() { return true; }

    /** The extension method that menus are opened with. */
    public OptionalInt nexusOpenMenu(@Nullable MenuProvider provider, @Nullable Consumer<RegistryFriendlyByteBuf> data) { return OptionalInt.empty(); }

    @Override
    public OptionalInt openMenu(@Nullable MenuProvider provider) { return OptionalInt.empty(); }

    @Override
    public void openHorseInventory(AbstractHorse horse, Container container) {}

    @Override
    public void displayClientMessage(Component message, boolean actionBar) {}

    @Override
    public void awardStat(Stat<?> stat, int amount) {}

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return true; }

    @Override
    public boolean canHarmPlayer(Player player) { return false; }

    @Override
    public void die(DamageSource source) {}

    @Override
    public void tick() {}

    @Override
    public boolean startRiding(Entity entity, boolean force) { return false; }

    @Override
    public @Nullable MinecraftServer getServer() { return ServerLifecycleHooks.getCurrentServer(); }

    private static final class Silent extends ServerGamePacketListenerImpl {
        private Silent(MinecraftServer server, ServerPlayer player) { super(server, new Connection(PacketFlow.SERVERBOUND), player); }

        @Override
        public void tick() {}

        @Override
        public void resetPosition() {}

        @Override
        public void disconnect(Component message) {}

        @Override
        public void onDisconnect(Component message) {}

        @Override
        public void teleport(double x, double y, double z, float yaw, float pitch) {}

        @Override
        public void send(Packet<?> packet) {}

        @Override
        public void send(Packet<?> packet, @Nullable PacketSendListener listener) {}
    }
}
