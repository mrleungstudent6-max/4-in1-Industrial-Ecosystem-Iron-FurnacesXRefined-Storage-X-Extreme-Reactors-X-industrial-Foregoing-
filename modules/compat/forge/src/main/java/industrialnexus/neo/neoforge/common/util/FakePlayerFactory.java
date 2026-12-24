package industrialnexus.neo.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;

/** Players that nobody plays, one for each level and name. */
public final class FakePlayerFactory {
    private static final GameProfile MINECRAFT = new GameProfile(UUID.nameUUIDFromBytes("industrialnexus:minecraft".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "[Minecraft]");
    private static final Map<ServerLevel, Map<GameProfile, java.lang.ref.WeakReference<FakePlayer>>> PLAYERS = new WeakHashMap<>();

    private FakePlayerFactory() {}

    public static FakePlayer getMinecraft(ServerLevel level) { return get(level, MINECRAFT); }

    public static FakePlayer get(ServerLevel level, GameProfile profile) {
        var players = PLAYERS.computeIfAbsent(level, l -> new HashMap<>());
        var known = players.get(profile);
        FakePlayer player = known == null ? null : known.get();
        if (player == null) players.put(profile, new java.lang.ref.WeakReference<>(player = new FakePlayer(level, profile)));
        return player;
    }
}
