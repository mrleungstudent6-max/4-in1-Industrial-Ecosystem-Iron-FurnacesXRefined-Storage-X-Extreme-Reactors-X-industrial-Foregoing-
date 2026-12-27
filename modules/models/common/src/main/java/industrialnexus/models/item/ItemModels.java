package industrialnexus.models.item;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import industrialnexus.models.ModelBaker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.io.Reader;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The kinds of item models and what they ask, with those of the game in later versions that the bundled mods use. */
public final class ItemModels {
    public static final Kinds<ItemModel.Unbaked> KINDS = new Kinds<>();
    public static final Kinds<ItemTintSource> TINTS = new Kinds<>();
    public static final Kinds<ConditionalItemModelProperty> CONDITIONS = new Kinds<>();
    public static final Kinds<RangeSelectItemModelProperty> RANGES = new Kinds<>();
    public static final Kinds<SelectItemModelProperty> SELECTIONS = new Kinds<>();
    public static final Codec<ItemModel.Unbaked> CODEC = KINDS.codec(ItemModel.Unbaked::type);
    private static final Codec<ItemTintSource> TINT_CODEC = TINTS.codec(ItemTintSource::type);
    private static final FileToIdConverter FILES = FileToIdConverter.json("items");

    static {
        KINDS.vanilla("model", Plain.CODEC);
        KINDS.vanilla("condition", Condition.CODEC);
        KINDS.vanilla("range_dispatch", Range.CODEC);
        KINDS.vanilla("select", Select.CODEC);
        TINTS.vanilla("constant", Constant.CODEC);
        CONDITIONS.vanilla("using_item", Using.CODEC);
        CONDITIONS.vanilla("has_component", HasComponent.CODEC);
        RANGES.vanilla("cooldown", Cooldown.CODEC);
    }

    private ItemModels() {}

    /** Reads the files of all mods. Those of the game itself, which a resource pack for a later version can hold, are not for this version. */
    public static Map<ResourceLocation, TopItemModel> load(ResourceManager resources) {
        Map<ResourceLocation, TopItemModel> result = new HashMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(resources).entrySet()) {
            ResourceLocation id = FILES.fileToId(file.getKey());
            if (id.getNamespace().equals("minecraft")) continue;
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                result.put(id, new TopItemModel(CODEC.parse(JsonOps.INSTANCE, json.get("model")).getOrThrow()));
            } catch (Exception e) {
                LogUtils.getLogger().error("Could not read the item model {}", file.getKey(), e);
            }
        }
        return result;
    }

    private record Plain(ResourceLocation model, List<ItemTintSource> tints) implements ItemModel.Unbaked {
        static final MapCodec<Plain> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(ResourceLocation.CODEC.fieldOf("model").forGetter(Plain::model),
                Codec.lazyInitialized(() -> TINT_CODEC).listOf().optionalFieldOf("tints", List.of()).forGetter(Plain::tints)).apply(i, Plain::new));

        @Override
        public MapCodec<Plain> type() { return CODEC; }

        @Override
        public ItemModel bake(ModelBaker baker) { return new Baked(baker.bake(model, BlockModelRotation.X0_Y0), tints); }

        @Override
        public void resolveDependencies(UnbakedModel.Resolver resolver) { resolver.resolve(model); }

        private record Baked(BakedModel model, List<ItemTintSource> tints) implements ItemModel {
            @Override
            public void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
                ItemStackRenderState.LayerRenderState layer = output.newLayer();
                layer.setupBlockModel(model, ItemBlockRenderTypes.getRenderType(stack));
                layer.setTints(tints.stream().mapToInt(tint -> tint.calculate(stack, level, owner)).toArray());
            }

            @Override
            public @Nullable BakedModel simple(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) { return tints.isEmpty() ? model : null; }
        }
    }

    /** Shows one of several models. */
    private interface Choice extends ItemModel {
        @Nullable ItemModel choose(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context);

        @Override
        default void update(ItemStackRenderState output, ItemStack stack, ItemModelResolver resolver, ItemDisplayContext context, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
            ItemModel chosen = choose(stack, level, owner, seed, context);
            if (chosen != null) chosen.update(output, stack, resolver, context, level, owner, seed);
        }

        @Override
        default @Nullable BakedModel simple(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
            ItemModel chosen = choose(stack, level, owner, seed, ItemDisplayContext.NONE);
            return chosen == null ? null : chosen.simple(stack, level, owner, seed);
        }
    }

    private static Codec<ItemModel.Unbaked> any() { return Codec.lazyInitialized(() -> CODEC); }

    private static @Nullable ItemModel bake(Optional<ItemModel.Unbaked> model, ModelBaker baker) { return model.map(m -> m.bake(baker)).orElse(null); }

    private record Condition(ConditionalItemModelProperty property, ItemModel.Unbaked yes, ItemModel.Unbaked no) implements ItemModel.Unbaked {
        static final MapCodec<Condition> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(CONDITIONS.property(ConditionalItemModelProperty::type).forGetter(Condition::property),
                any().fieldOf("on_true").forGetter(Condition::yes), any().fieldOf("on_false").forGetter(Condition::no)).apply(i, Condition::new));

        @Override
        public MapCodec<Condition> type() { return CODEC; }

        @Override
        public ItemModel bake(ModelBaker baker) {
            ItemModel one = yes.bake(baker);
            ItemModel other = no.bake(baker);
            return (Choice) (stack, level, owner, seed, context) -> property.get(stack, level, owner, seed, context) ? one : other;
        }

        @Override
        public void resolveDependencies(UnbakedModel.Resolver resolver) {
            yes.resolveDependencies(resolver);
            no.resolveDependencies(resolver);
        }
    }

    private record Range(RangeSelectItemModelProperty property, float scale, List<Limit> entries, Optional<ItemModel.Unbaked> fallback) implements ItemModel.Unbaked {
        static final MapCodec<Range> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(RANGES.property(RangeSelectItemModelProperty::type).forGetter(Range::property),
                Codec.FLOAT.optionalFieldOf("scale", 1F).forGetter(Range::scale), Limit.CODEC.listOf().fieldOf("entries").forGetter(Range::entries),
                any().optionalFieldOf("fallback").forGetter(Range::fallback)).apply(i, Range::new));

        private record Limit(float threshold, ItemModel.Unbaked model) {
            static final Codec<Limit> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.FLOAT.fieldOf("threshold").forGetter(Limit::threshold),
                    any().fieldOf("model").forGetter(Limit::model)).apply(i, Limit::new));
        }

        @Override
        public MapCodec<Range> type() { return CODEC; }

        @Override
        public ItemModel bake(ModelBaker baker) {
            List<Limit> sorted = entries.stream().sorted(Comparator.comparingDouble(Limit::threshold)).toList();
            List<ItemModel> models = sorted.stream().map(limit -> limit.model.bake(baker)).toList();
            ItemModel otherwise = ItemModels.bake(fallback, baker);
            return (Choice) (stack, level, owner, seed, context) -> {
                float value = property.get(stack, level, owner, seed) * scale;
                for (int i = sorted.size() - 1; i >= 0; i--) if (value >= sorted.get(i).threshold) return models.get(i);
                return otherwise;
            };
        }

        @Override
        public void resolveDependencies(UnbakedModel.Resolver resolver) {
            entries.forEach(entry -> entry.model.resolveDependencies(resolver));
            fallback.ifPresent(model -> model.resolveDependencies(resolver));
        }
    }

    private record Select(SelectItemModelProperty property, List<Case> cases, Optional<ItemModel.Unbaked> fallback) implements ItemModel.Unbaked {
        static final MapCodec<Select> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(SELECTIONS.property(SelectItemModelProperty::type).forGetter(Select::property),
                Case.CODEC.listOf().fieldOf("cases").forGetter(Select::cases), any().optionalFieldOf("fallback").forGetter(Select::fallback)).apply(i, Select::new));

        private record Case(List<String> when, ItemModel.Unbaked model) {
            static final Codec<Case> CODEC = RecordCodecBuilder.create(i -> i.group(
                    Codec.withAlternative(Codec.STRING.listOf(), Codec.STRING, List::of).fieldOf("when").forGetter(Case::when),
                    any().fieldOf("model").forGetter(Case::model)).apply(i, Case::new));
        }

        @Override
        public MapCodec<Select> type() { return CODEC; }

        @Override
        public ItemModel bake(ModelBaker baker) {
            Map<String, ItemModel> models = new HashMap<>();
            for (Case one : cases) {
                ItemModel model = one.model.bake(baker);
                one.when.forEach(name -> models.put(name, model));
            }
            ItemModel otherwise = ItemModels.bake(fallback, baker);
            return (Choice) (stack, level, owner, seed, context) -> {
                String name = property.get(stack, level, owner, seed, context);
                return name == null ? otherwise : models.getOrDefault(name, otherwise);
            };
        }

        @Override
        public void resolveDependencies(UnbakedModel.Resolver resolver) {
            cases.forEach(one -> one.model.resolveDependencies(resolver));
            fallback.ifPresent(model -> model.resolveDependencies(resolver));
        }
    }

    private record Constant(int value) implements ItemTintSource {
        static final MapCodec<Constant> CODEC = Codec.INT.fieldOf("value").xmap(Constant::new, Constant::value);

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) { return ARGB.opaque(value); }

        @Override
        public MapCodec<Constant> type() { return CODEC; }
    }

    private record Using() implements ConditionalItemModelProperty {
        static final MapCodec<Using> CODEC = MapCodec.unit(new Using());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) {
            return owner != null && owner.isUsingItem() && owner.getUseItem() == stack;
        }

        @Override
        public MapCodec<Using> type() { return CODEC; }
    }

    private record HasComponent(DataComponentType<?> component) implements ConditionalItemModelProperty {
        static final MapCodec<HasComponent> CODEC = DataComponentType.PERSISTENT_CODEC.fieldOf("component").xmap(HasComponent::new, HasComponent::component);

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed, ItemDisplayContext context) { return stack.has(component); }

        @Override
        public MapCodec<HasComponent> type() { return CODEC; }
    }

    private record Cooldown() implements RangeSelectItemModelProperty {
        static final MapCodec<Cooldown> CODEC = MapCodec.unit(new Cooldown());

        @Override
        public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
            return owner instanceof Player player ? player.getCooldowns().getCooldownPercent(stack, 0) : 0;
        }

        @Override
        public MapCodec<Cooldown> type() { return CODEC; }
    }
}
