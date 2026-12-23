package industrialnexus.extremereactors.jei;




import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.Reactant;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lets JEI show what is inside a reactor like an item. */
final class ReactantType implements IIngredientType<Reactant>, IIngredientHelper<Reactant>, IIngredientRenderer<Reactant> {
    static final ReactantType INSTANCE = new ReactantType();
    static final Codec<Reactant> CODEC = Codec.STRING.comapFlatMap(id -> {
        Reactant reactant = Reactant.byId(id);
        return reactant == null ? DataResult.error(() -> "No reactant " + id) : DataResult.success(reactant);
    }, reactant -> reactant.id);

    static Component name(Reactant reactant) {
        return Component.translatable("reactant.bigreactors." + reactant.id);
    }

    @Override
    public String getUid() {
        return "bigreactors:reactant";
    }

    @Override
    public Class<? extends Reactant> getIngredientClass() {
        return Reactant.class;
    }

    @Override
    public IIngredientType<Reactant> getIngredientType() {
        return this;
    }

    @Override
    public String getDisplayName(Reactant reactant) {
        return name(reactant).getString();
    }

    @Override
    public String getUniqueId(Reactant reactant, UidContext context) {
        return reactant.id;
    }

    @Override
    public Iterable<Integer> getColors(Reactant reactant) {
        return List.of(0xff000000 | reactant.color);
    }

    @Override
    public ResourceLocation getResourceLocation(Reactant reactant) {
        return ExtremeReactors.id("reactant_" + reactant.id);
    }

    @Override
    public Reactant copyIngredient(Reactant reactant) {
        return reactant;
    }

    @Override
    public String getErrorInfo(@Nullable Reactant reactant) {
        return String.valueOf(reactant);
    }

    @Override
    public void render(GuiGraphics graphics, Reactant reactant) {
        var sprite = net.minecraft.client.Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(ExtremeReactors.id("fluid/fluid.fuelcolumn.still"));
        graphics.blit(0, 0, 0, 16, 16, sprite, (reactant.color >> 16 & 255) / 255f, (reactant.color >> 8 & 255) / 255f, (reactant.color & 255) / 255f, 1);
    }

    @Override
    public List<Component> getTooltip(Reactant reactant, TooltipFlag flag) {
        return List.of(name(reactant));
    }
}
