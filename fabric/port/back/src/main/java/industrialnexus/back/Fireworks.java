package industrialnexus.back;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public record Fireworks(int flightDuration, List<FireworkExplosion> explosions) {
    static Fireworks read(CompoundTag tag) {
        List<FireworkExplosion> explosions = new ArrayList<>();
        for (Tag t : tag.getList("Explosions", Tag.TAG_COMPOUND)) explosions.add(FireworkExplosion.read((CompoundTag) t));
        return new Fireworks(tag.getByte("Flight"), explosions);
    }

    CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("Flight", (byte) flightDuration);
        ListTag list = new ListTag();
        explosions.forEach(e -> list.add(e.write()));
        if (!list.isEmpty()) tag.put("Explosions", list);
        return tag;
    }
}
