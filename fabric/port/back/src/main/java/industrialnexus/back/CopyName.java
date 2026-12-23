package industrialnexus.back;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import industrialnexus.back.of.BlockEntity_;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Nameable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** A broken block keeps the name that its block entity knows. */
public final class CopyName extends LootItemConditionalFunction {
    private static final LootItemFunctionType TYPE = Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, new ResourceLocation("industrialnexus", "copy_name"), new LootItemFunctionType(new Serializer()));

    private CopyName(LootItemCondition[] conditions) { super(conditions); }

    static void init() {}

    @Override
    public LootItemFunctionType getType() { return TYPE; }

    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        BlockEntity entity = context.getParamOrNull(LootContextParams.BLOCK_ENTITY);
        if (entity == null) return stack;
        Object name = BlockEntity_.collected(entity).get(DataComponents.CUSTOM_NAME);
        if (name == null && entity instanceof Nameable n) name = n.getCustomName();
        if (name instanceof Component c) stack.setHoverName(c);
        return stack;
    }

    private static final class Serializer extends LootItemConditionalFunction.Serializer<CopyName> {
        @Override
        public CopyName deserialize(JsonObject json, JsonDeserializationContext context, LootItemCondition[] conditions) { return new CopyName(conditions); }

        @Override
        public void serialize(JsonObject json, CopyName value, JsonSerializationContext context) { super.serialize(json, value, context); }
    }
}
