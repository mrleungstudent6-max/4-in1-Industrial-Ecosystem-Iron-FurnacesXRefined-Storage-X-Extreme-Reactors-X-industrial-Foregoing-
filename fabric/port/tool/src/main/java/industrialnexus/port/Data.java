// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.20.1.
package industrialnexus.port;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Writes the resources of a module for 1.21.1 in the way of 1.20.1. */
public final class Data {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Map<String, String> FOLDERS = Map.of("recipe", "recipes", "advancement", "advancements", "loot_table", "loot_tables", "structure", "structures", "predicate", "predicates");
    private static final Map<String, String> TAGS = Map.of("item", "items", "block", "blocks", "fluid", "fluids", "entity_type", "entity_types", "game_event", "game_events");
    private static final Set<String> COOKING = Set.of("minecraft:smelting", "minecraft:blasting", "minecraft:smoking", "minecraft:campfire_cooking", "minecraft:stonecutting");
    private static final Set<String> CRAFTING = Set.of("minecraft:crafting_shaped", "minecraft:crafting_shapeless");

    private static final Set<String> OURS = Set.of("bigreactors", "industrialforegoing", "ironfurnaces", "refinedstorage", "titanium");
    /** What Forge calls the common tags whose names are not the same there. */
    private static final Map<String, String> FORGE = Map.ofEntries(Map.entry("cobblestones", "cobblestone"), Map.entry("gravels", "gravel"), Map.entry("netherracks", "netherrack"), Map.entry("obsidians", "obsidian"),
            Map.entry("sands", "sand"), Map.entry("stones", "stone"), Map.entry("glass_blocks", "glass"), Map.entry("gunpowders", "gunpowder"), Map.entry("leathers", "leather"), Map.entry("strings", "string"),
            Map.entry("slime_balls", "slimeballs"), Map.entry("skulls", "heads"), Map.entry("tools/bow", "tools/bows"), Map.entry("tools/crossbow", "tools/crossbows"), Map.entry("tools/fishing_rod", "tools/fishing_rods"),
            Map.entry("tools/shield", "tools/shields"), Map.entry("tools/shear", "shears"), Map.entry("bricks/normal", "ingots/brick"), Map.entry("bricks/nether", "ingots/nether_brick"));
    private static boolean forge;

    private Data() {}

    /** from, to, "forge" if it is for that loader */
    public static void main(String[] args) throws IOException {
        Path from = Path.of(args[0]), to = Path.of(args[1]);
        forge = args.length > 2 && args[2].equals("forge");
        TreeMap<String, JsonArray> tags = new TreeMap<>();
        List<Path> files;
        try (var all = Files.walk(from)) { files = all.filter(Files::isRegularFile).sorted().toList(); }
        for (Path file : files) {
            String name = from.relativize(file).toString().replace('\\', '/');
            if (name.endsWith(".classtweaker") || name.endsWith(".accesswidener")) continue;
            String target = target(name);
            if (target == null || forge && target.equals("META-INF/accesstransformer.cfg")) continue;
            Path out = to.resolve(target);
            Files.createDirectories(out.getParent());
            try {
                if (name.equals("fabric.mod.json")) write(out, mod(read(file)));
                else if (name.endsWith(".mixins.json")) write(out, mixins(read(file)));
                else if (forge && name.equals("META-INF/mods.toml")) Files.writeString(out, Files.readString(file).replace("[52.0.40,)", "[46.0.14,47),[47.1.100,)").replace("[1.21.1]", "[1.20,1.20.1]"));
                else if (forge && target.matches("data/c/tags/(items|blocks|fluids)/.*")) write(out, common(target.substring("data/c/tags/".length(), target.length() - ".json".length()), read(file), tags));
                else if (name.startsWith("data/") && name.endsWith(".json")) write(out, data(name.split("/")[2], read(file)));
                else Files.copy(file, out);
            } catch (RuntimeException e) { throw new IllegalStateException("Cannot change " + name, e); }
        }
        for (var e : tags.entrySet()) {
            JsonObject tag = new JsonObject();
            tag.add("values", e.getValue());
            Path out = to.resolve("data/forge/tags/" + e.getKey() + ".json");
            Files.createDirectories(out.getParent());
            write(out, tag);
        }
    }

    /** Mods for Forge 1.20.1 have the common tags in another place. Ours get what is there, and what our mods have goes there. */
    private static JsonObject common(String path, JsonObject json, Map<String, JsonArray> tags) {
        String kind = path.substring(0, path.indexOf('/')), name = path.substring(kind.length() + 1);
        String top = name.contains("/") ? name.substring(0, name.indexOf('/')) : name;
        String there = FORGE.getOrDefault(name, FORGE.containsKey(top) ? FORGE.get(top) + name.substring(top.length()) : name);
        JsonArray values = json.getAsJsonArray("values"), own = new JsonArray();
        for (JsonElement one : values) {
            String id = one.isJsonObject() ? one.getAsJsonObject().get("id").getAsString() : one.getAsString();
            if (OURS.contains(id.replace("#", "").split(":")[0])) own.add(entry(id));
        }
        if (!own.isEmpty()) {
            tags.computeIfAbsent(kind + "/" + there, t -> new JsonArray()).addAll(own);
            if (there.contains("/")) tags.computeIfAbsent(kind + "/" + there.substring(0, there.lastIndexOf('/')), t -> new JsonArray()).add(entry("#forge:" + there));
        }
        values.add(entry("#forge:" + there));
        return json;
    }

    private static JsonObject entry(String id) {
        JsonObject entry = new JsonObject();
        entry.addProperty("id", id);
        entry.addProperty("required", false);
        return entry;
    }

    private static JsonObject read(Path file) throws IOException {
        String text = Files.readString(file);
        return JsonParser.parseString(text.startsWith("\ufeff") ? text.substring(1) : text).getAsJsonObject();
    }

    private static void write(Path file, JsonObject json) throws IOException { Files.writeString(file, GSON.toJson(json)); }

    private static String target(String name) {
        String[] p = name.split("/");
        if (!p[0].equals("data") || p.length < 4) return name;
        // The newer game does not look into these, so nobody noticed what is still there.
        if (FOLDERS.containsValue(p[2])) return null;
        if (p[2].equals("tags")) p[3] = TAGS.getOrDefault(p[3], p[3]);
        else p[2] = FOLDERS.getOrDefault(p[2], p[2]);
        return String.join("/", p);
    }

    private static JsonObject mod(JsonObject mod) {
        mod.remove("accessWidener");
        JsonObject depends = mod.getAsJsonObject("depends");
        depends.addProperty("minecraft", ">=1.20 <=1.20.1");
        depends.addProperty("java", ">=17");
        depends.addProperty("fabric-api", ">=0.92.2");
        depends.addProperty("industrialnexus_back", "*");
        return mod;
    }

    private static JsonObject mixins(JsonObject json) {
        json.addProperty("compatibilityLevel", "JAVA_17");
        if (forge && !json.has("minVersion")) json.addProperty("minVersion", "0.8.5");
        if (json.get("package").getAsString().equals("industrialnexus.neo.mixin")) {
            JsonArray mixins = json.getAsJsonArray("mixins");
            mixins.remove(new JsonPrimitive("ext.RecipeOutputExt"));
            // Forge asks the items itself.
            if (!forge) mixins.add("EnchantmentMixin");
        }
        // This version of the game does not warn about the ores and damage types of mods.
        if (forge && json.has("mixins")) json.getAsJsonArray("mixins").remove(new JsonPrimitive("RegistryDataLoaderMixin"));
        return json;
    }

    private static JsonObject data(String folder, JsonObject json) {
        json.remove("neoforge:conditions");
        if (json.has("forge:condition")) {
            JsonObject condition = json.remove("forge:condition").getAsJsonObject();
            JsonArray all = new JsonArray();
            if (condition.get("type").getAsString().equals("forge:and")) all = condition.getAsJsonArray("values");
            else all.add(condition);
            if (!folder.equals("recipe") && !folder.equals("advancement")) throw new IllegalStateException("Forge has no conditions for " + folder);
            json.add("conditions", all);
        }
        switch (folder) {
            case "recipe" -> recipe(json);
            case "loot_table" -> loot(json);
            case "advancement" -> advancement(json);
            default -> { }
        }
        return json;
    }

    /** Conditions that are still written in the way of NeoForge. */
    private static JsonObject condition(JsonObject was) {
        JsonObject is = new JsonObject();
        switch (was.get("type").getAsString()) {
            case "neoforge:mod_loaded" -> {
                is.addProperty("condition", "fabric:all_mods_loaded");
                JsonArray one = new JsonArray();
                one.add(was.get("modid"));
                is.add("values", one);
            }
            case "neoforge:tag_empty" -> {
                is.addProperty("condition", "industrialnexus:tag_empty");
                is.add("tag", was.get("tag"));
            }
            case "neoforge:not" -> {
                is.addProperty("condition", "fabric:not");
                is.add("value", condition(was.getAsJsonObject("value")));
            }
            default -> throw new IllegalStateException("Unknown condition " + was);
        }
        return is;
    }

    private static void recipe(JsonObject json) {
        if (json.has("conditions") && forge) {
            // Names that are not of Forge are what is still written in the way of NeoForge.
            json.add("conditions", JsonParser.parseString(json.get("conditions").toString().replace("\"neoforge:", "\"forge:")));
        } else if (json.has("conditions")) {
            JsonArray conditions = new JsonArray();
            for (JsonElement one : json.remove("conditions").getAsJsonArray()) conditions.add(condition(one.getAsJsonObject()));
            json.add("fabric:load_conditions", conditions);
        }
        String type = json.get("type").getAsString();
        if (!type.contains(":")) type = "minecraft:" + type;
        if (COOKING.contains(type) && json.get("result").isJsonObject()) {
            JsonObject result = json.getAsJsonObject("result");
            if (result.has("components") || result.has("count") && result.get("count").getAsInt() != 1) throw new IllegalStateException("Only one item can be cooked: " + result);
            json.add("result", result.get("id"));
        }
        if (CRAFTING.contains(type)) item(json.getAsJsonObject("result"));
    }

    private static void item(JsonObject stack) { if (stack.has("id")) stack.add("item", stack.remove("id")); }

    private static void loot(JsonElement json) {
        if (json.isJsonArray()) json.getAsJsonArray().forEach(Data::loot);
        if (!json.isJsonObject()) return;
        JsonObject o = json.getAsJsonObject();
        if (o.has("function") && o.get("function").getAsString().equals("minecraft:copy_components")) {
            if (!o.toString().contains("\"include\":[\"minecraft:custom_name\"]")) throw new IllegalStateException("Unknown components: " + o);
            o.addProperty("function", "industrialnexus:copy_name");
            o.remove("source");
            o.remove("include");
        }
        if (o.has("condition") && o.get("condition").getAsString().equals("minecraft:match_tool")) o.add("predicate", predicate(o.getAsJsonObject("predicate")));
        o.entrySet().forEach(e -> loot(e.getValue()));
    }

    /** What an item has to be like. */
    private static JsonObject predicate(JsonObject json) {
        JsonObject result = new JsonObject();
        for (var e : json.entrySet()) switch (e.getKey()) {
            case "items" -> {
                if (e.getValue().isJsonPrimitive() && e.getValue().getAsString().startsWith("#")) result.addProperty("tag", e.getValue().getAsString().substring(1));
                else if (e.getValue().isJsonPrimitive()) {
                    JsonArray one = new JsonArray();
                    one.add(e.getValue());
                    result.add("items", one);
                } else result.add("items", e.getValue());
            }
            case "count" -> result.add("count", e.getValue());
            case "predicates" -> {
                for (var p : e.getValue().getAsJsonObject().entrySet()) {
                    if (!p.getKey().equals("minecraft:enchantments")) throw new IllegalStateException("Unknown predicate " + p.getKey());
                    JsonArray all = new JsonArray();
                    for (JsonElement one : p.getValue().getAsJsonArray()) {
                        JsonObject enchantment = one.getAsJsonObject();
                        enchantment.add("enchantment", enchantment.remove("enchantments"));
                        all.add(enchantment);
                    }
                    result.add("enchantments", all);
                }
            }
            default -> throw new IllegalStateException("Unknown part of a predicate: " + e.getKey());
        }
        return result;
    }

    private static void advancement(JsonObject json) {
        if (json.has("display") && json.getAsJsonObject("display").has("icon")) item(json.getAsJsonObject("display").getAsJsonObject("icon"));
        for (var e : json.getAsJsonObject("criteria").entrySet()) {
            JsonObject criterion = e.getValue().getAsJsonObject();
            String trigger = criterion.get("trigger").getAsString();
            if (trigger.equals("minecraft:inventory_changed")) {
                JsonArray items = new JsonArray();
                for (JsonElement one : criterion.getAsJsonObject("conditions").getAsJsonArray("items")) items.add(predicate(one.getAsJsonObject()));
                criterion.getAsJsonObject("conditions").add("items", items);
            } else if (!Set.of("minecraft:recipe_unlocked", "minecraft:impossible", "minecraft:tick").contains(trigger)) throw new IllegalStateException("Unknown trigger " + trigger);
        }
    }
}
