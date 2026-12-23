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

/** Writes the resources of a module for 1.21.1 in the way of 1.20.1. */
public final class Data {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final Map<String, String> FOLDERS = Map.of("recipe", "recipes", "advancement", "advancements", "loot_table", "loot_tables", "structure", "structures", "predicate", "predicates");
    private static final Map<String, String> TAGS = Map.of("item", "items", "block", "blocks", "fluid", "fluids", "entity_type", "entity_types", "game_event", "game_events");
    private static final Set<String> COOKING = Set.of("minecraft:smelting", "minecraft:blasting", "minecraft:smoking", "minecraft:campfire_cooking", "minecraft:stonecutting");
    private static final Set<String> CRAFTING = Set.of("minecraft:crafting_shaped", "minecraft:crafting_shapeless");

    private Data() {}

    /** from, to */
    public static void main(String[] args) throws IOException {
        Path from = Path.of(args[0]), to = Path.of(args[1]);
        List<Path> files;
        try (var all = Files.walk(from)) { files = all.filter(Files::isRegularFile).sorted().toList(); }
        for (Path file : files) {
            String name = from.relativize(file).toString().replace('\\', '/');
            if (name.endsWith(".classtweaker") || name.endsWith(".accesswidener")) continue;
            String target = target(name);
            if (target == null) continue;
            Path out = to.resolve(target);
            Files.createDirectories(out.getParent());
            try {
                if (name.equals("fabric.mod.json")) write(out, mod(read(file)));
                else if (name.endsWith(".mixins.json")) write(out, mixins(read(file)));
                else if (name.startsWith("data/") && name.endsWith(".json")) write(out, data(name.split("/")[2], read(file)));
                else Files.copy(file, out);
            } catch (RuntimeException e) { throw new IllegalStateException("Cannot change " + name, e); }
        }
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
        depends.addProperty("minecraft", "1.20.1");
        depends.addProperty("java", ">=17");
        depends.addProperty("fabric-api", ">=0.92.2");
        depends.addProperty("industrialnexus_back", "*");
        return mod;
    }

    private static JsonObject mixins(JsonObject json) {
        json.addProperty("compatibilityLevel", "JAVA_17");
        if (json.get("package").getAsString().equals("industrialnexus.neo.mixin")) {
            JsonArray mixins = json.getAsJsonArray("mixins");
            mixins.remove(new JsonPrimitive("ext.RecipeOutputExt"));
            mixins.add("EnchantmentMixin");
        }
        return json;
    }

    private static JsonObject data(String folder, JsonObject json) {
        json.remove("neoforge:conditions");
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
        if (json.has("conditions")) {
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
