// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.19.2.
package industrialnexus.port;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** Writes the resources of a module for 1.20.1 in the way of 1.19.2. */
public final class Data192 {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private static final Set<String> OURS = Set.of("bigreactors", "industrialforegoing", "ironfurnaces", "refinedstorage", "titanium");

    private Data192() {}

    /** from, to, "forge" if it is for that loader */
    public static void main(String[] args) throws IOException {
        Path from = Path.of(args[0]), to = Path.of(args[1]);
        boolean forge = args.length > 2 && args[2].equals("forge");
        List<Path> files;
        try (var all = Files.walk(from)) { files = all.filter(Files::isRegularFile).sorted().toList(); }
        for (Path file : files) {
            String name = from.relativize(file).toString().replace('\\', '/');
            // Atlases are made of what models ask for here, and kinds of damage are not data.
            if (name.contains("/atlases/") || name.matches("data/[^/]+/(tags/)?damage_type/.*") || forge && name.equals("META-INF/accesstransformer.cfg")) continue;
            // Things of world generation are registered, see Worldgen.
            Path out = to.resolve(name.replaceFirst("^data/([^/]+)/worldgen/(configured|placed)_feature/", "nexus/$1/worldgen/$2_feature/").replaceFirst("^data/([^/]+)/forge/biome_modifier/", "nexus/$1/biome_modifier/"));
            Files.createDirectories(out.getParent());
            try {
                if (name.equals("fabric.mod.json")) write(out, mod(read(file)));
                else if (name.equals("pack.mcmeta")) write(out, pack(read(file), forge));
                else if (forge && name.equals("META-INF/mods.toml")) Files.writeString(out, Files.readString(file).replace("[47.2.0,)", "[41.1.0,)").replace("[1.20.1]", "[1.19,1.19.2]"));
                else if (name.matches("data/[^/]+/recipes/.*\\.json")) {
                    JsonObject recipe = recipe(conditions(read(file)));
                    if (recipe != null) write(out, recipe);
                } else if (name.matches("data/[^/]+/(advancements|loot_tables)/.*\\.json")) write(out, conditions(read(file)));
                else if (name.matches("data/[^/]+/tags/.*\\.json")) write(out, tag(read(file)));
                else Files.copy(file, out);
            } catch (RuntimeException e) { throw new IllegalStateException("Cannot change " + name, e); }
        }
    }

    private static JsonObject read(Path file) throws IOException { return JsonParser.parseString(Files.readString(file)).getAsJsonObject(); }

    private static void write(Path file, JsonObject json) throws IOException { Files.writeString(file, GSON.toJson(json)); }

    private static JsonObject mod(JsonObject mod) {
        JsonObject depends = mod.getAsJsonObject("depends");
        depends.addProperty("minecraft", ">=1.19 <=1.19.2");
        depends.remove("fabric-api");
        // The name that the Fabric API had at first; the later ones for this version answer to it too.
        depends.addProperty("fabric", ">=0.58.0");
        depends.addProperty("industrialnexus_older", "*");
        return mod;
    }

    private static JsonObject pack(JsonObject json, boolean forge) {
        json.getAsJsonObject("pack").addProperty("pack_format", forge ? 9 : 10);
        return json;
    }

    private static JsonObject recipe(JsonObject json) {
        String type = json.get("type").getAsString();
        if (type.equals("minecraft:smithing_transform")) {
            json.addProperty("type", "minecraft:smithing");
            json.remove("template");
        }
        // Cherry trees came with 1.20.
        if (json.toString().contains("\"minecraft:cherry_log\"")) return null;
        json.remove("category");
        json.remove("show_notification");
        return json;
    }

    private static JsonObject conditions(JsonObject json) {
        // Fabric does not know this question yet, and it is mostly about things of the module itself.
        if (json.has("fabric:load_conditions")) {
            JsonArray left = new JsonArray();
            for (JsonElement one : json.remove("fabric:load_conditions").getAsJsonArray()) {
                if (!one.getAsJsonObject().get("condition").getAsString().equals("fabric:registry_contains")) left.add(one);
                else for (JsonElement id : one.getAsJsonObject().getAsJsonArray("values")) {
                    String mod = id.getAsString().split(":")[0];
                    if (!OURS.contains(mod) && !mod.equals("minecraft")) left.add(JsonParser.parseString("{\"condition\":\"fabric:all_mods_loaded\",\"values\":[\"" + mod + "\"]}"));
                }
            }
            if (!left.isEmpty()) json.add("fabric:load_conditions", left);
        }
        return json;
    }

    /** Newer versions have more things to put into tags. */
    private static JsonObject tag(JsonObject json) {
        JsonArray values = new JsonArray();
        for (JsonElement one : json.getAsJsonArray("values")) {
            JsonObject entry = one.isJsonObject() ? one.getAsJsonObject() : new JsonObject();
            if (!one.isJsonObject()) entry.add("id", one);
            entry.addProperty("required", false);
            values.add(entry);
        }
        json.add("values", values);
        return json;
    }
}
