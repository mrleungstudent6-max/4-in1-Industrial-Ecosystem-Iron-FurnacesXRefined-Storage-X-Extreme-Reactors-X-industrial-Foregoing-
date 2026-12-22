package industrialnexus.extremereactors.net;

import industrialnexus.extremereactors.ExtremeReactors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the open menu of a part sends in either direction. */
public final class Payloads {
    public record State(int containerId, CompoundTag state) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(ExtremeReactors.id("state"));
        static final StreamCodec<FriendlyByteBuf, State> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, State::containerId, ByteBufCodecs.COMPOUND_TAG, State::state, State::new);

        @Override
        public Type<State> type() {
            return TYPE;
        }
    }

    public record Action(int containerId, String action, int value, String text) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(ExtremeReactors.id("action"));
        static final StreamCodec<FriendlyByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Action::containerId, ByteBufCodecs.stringUtf8(32), Action::action,
                ByteBufCodecs.VAR_INT, Action::value, ByteBufCodecs.stringUtf8(64), Action::text, Action::new);

        @Override
        public Type<Action> type() {
            return TYPE;
        }
    }

    private Payloads() {
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(State.TYPE, State.CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof PartMenu menu && menu.containerId == payload.containerId) {
                menu.state = payload.state;
            }
        });
        registrar.playToServer(Action.TYPE, Action.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player && !player.isSpectator()
                    && player.containerMenu instanceof PartMenu menu && menu.containerId == payload.containerId && menu.stillValid(player)) {
                menu.entity.action(player, payload.action, payload.value, payload.text);
            }
        });
    }
}
