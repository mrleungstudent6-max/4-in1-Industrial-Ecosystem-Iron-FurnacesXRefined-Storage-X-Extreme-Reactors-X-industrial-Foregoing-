package industrialnexus.back;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.jetbrains.annotations.Nullable;

public record PotionContents(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
    public static final PotionContents EMPTY = new PotionContents(Optional.empty(), Optional.empty(), List.of());

    static @Nullable PotionContents read(CompoundTag root) {
        if (!root.contains("Potion") && !root.contains("CustomPotionEffects") && !root.contains("CustomPotionColor")) return null;
        return new PotionContents(root.contains("Potion") ? Optional.of(BuiltInRegistries.POTION.wrapAsHolder(PotionUtils.getPotion(root))) : Optional.empty(),
                root.contains("CustomPotionColor") ? Optional.of(root.getInt("CustomPotionColor")) : Optional.empty(), PotionUtils.getCustomEffects(root));
    }

    static void write(CompoundTag root, @Nullable PotionContents value) {
        root.remove("Potion");
        root.remove("CustomPotionColor");
        root.remove("CustomPotionEffects");
        if (value == null) return;
        value.potion.ifPresent(p -> root.putString("Potion", String.valueOf(BuiltInRegistries.POTION.getKey(p.value()))));
        value.customColor.ifPresent(c -> root.putInt("CustomPotionColor", c));
        if (!value.customEffects.isEmpty()) {
            net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
            value.customEffects.forEach(e -> list.add(e.save(new CompoundTag())));
            root.put("CustomPotionEffects", list);
        }
    }

    public static ItemStack createItemStack(Item item, Holder<Potion> potion) { return PotionUtils.setPotion(new ItemStack(item), potion.value()); }

    public boolean is(Holder<Potion> other) { return potion.isPresent() && potion.get().value() == other.value(); }

    public PotionContents withPotion(Holder<Potion> potion) { return new PotionContents(Optional.of(potion), customColor, customEffects); }

    public Iterable<MobEffectInstance> getAllEffects() { return PotionUtils.getAllEffects(potion.map(Holder::value).orElse(net.minecraft.world.item.alchemy.Potions.EMPTY), customEffects); }
}
