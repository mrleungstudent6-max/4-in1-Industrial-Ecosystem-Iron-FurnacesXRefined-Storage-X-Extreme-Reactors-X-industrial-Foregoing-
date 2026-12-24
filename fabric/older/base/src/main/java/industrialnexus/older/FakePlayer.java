package industrialnexus.older;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

/** A player that nobody plays. */
public class FakePlayer extends ServerPlayer {
    private static final GameProfile NOBODY = new GameProfile(UUID.fromString("41c82c87-7afb-4024-ba57-13d2c99cae77"), "[Minecraft]");
    private static final Map<ServerLevel, Map<GameProfile, FakePlayer>> ALL = new WeakHashMap<>();

    protected FakePlayer(ServerLevel level, GameProfile profile) {
        super(level.getServer(), level, profile, null);
        connection = new Nobody(this);
        // The game would tell this one what the real player with this name achieves.
        ServerPlayer real = level.getServer().getPlayerList().getPlayer(getUUID());
        if (real != null) getAdvancements().setPlayer(real);
    }

    public static FakePlayer get(ServerLevel level) { return get(level, NOBODY); }

    public static FakePlayer get(ServerLevel level, GameProfile profile) {
        Map<GameProfile, FakePlayer> here = ALL.computeIfAbsent(level, x -> new HashMap<>());
        FakePlayer player = here.get(profile);
        if (player == null) here.put(profile, player = new FakePlayer(level, profile));
        return player;
    }

    @Override
    public void tick() {}

    @Override
    public boolean isInvulnerableTo(DamageSource source) { return true; }

    @Override
    public boolean startRiding(Entity what, boolean force) { return false; }

    /** Nobody is told anything. */
    private static final class Nobody extends ServerGamePacketListenerImpl {
        private Nobody(FakePlayer player) { super(player.getServer(), new Connection(PacketFlow.CLIENTBOUND), player); }

        @Override
        public void tick() {}

        @Override
        public void send(Packet<?> packet) {}

        @Override
        public void send(Packet<?> packet, @Nullable PacketSendListener listener) {}

        @Override
        public void disconnect(Component why) {}
    }
}
