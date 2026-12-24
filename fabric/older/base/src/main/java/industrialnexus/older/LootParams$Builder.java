package industrialnexus.older;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import org.jetbrains.annotations.Nullable;

public final class LootParams$Builder {
    final LootContext.Builder context;

    LootParams$Builder(LootContext.Builder context) { this.context = context; }

    public LootParams$Builder(ServerLevel level) { this(new LootContext.Builder(level).withRandom(level.random)); }

    public <T> LootParams$Builder withParameter(LootContextParam<T> what, T value) {
        context.withParameter(what, value);
        return this;
    }

    public <T> LootParams$Builder withOptionalParameter(LootContextParam<T> what, @Nullable T value) {
        context.withOptionalParameter(what, value);
        return this;
    }

    public <T> @Nullable T getOptionalParameter(LootContextParam<T> what) { return context.getOptionalParameter(what); }

    public LootParams create(LootContextParamSet kind) { return new LootParams(context.create(kind)); }
}
