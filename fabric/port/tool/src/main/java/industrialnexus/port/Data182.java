package industrialnexus.port;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

/** Writes the resources of a module for 1.19.2 in the way of 1.18.2. */
public final class Data182 {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    /** What came with 1.19 in recipes. */
    private static final Pattern NEW = Pattern.compile("\"minecraft:[a-z_]*(mangrove|sculk|froglight|echo_shard|recovery_compass|goat_horn|disc_fragment|packed_mud|mud_brick|reinforced_deepslate|chest_boat|muddy|frogspawn|allay_spawn|frog_spawn|warden_spawn|tadpole)[a-z_]*\"|\"minecraft:mud\"");

    private Data182() {}

    /** from, to, "forge" if it is for that loader */
    public static void main(String[] args) throws IOException {
        Path from = Path.of(args[0]), to = Path.of(args[1]);
        boolean forge = args.length > 2 && args[2].equals("forge");
        List<Path> files;
        try (var all = Files.walk(from)) { files = all.filter(Files::isRegularFile).sorted().toList(); }
        for (Path file : files) {
            String name = from.relativize(file).toString().replace('\\', '/');
            if (forge && name.equals("META-INF/accesstransformer.cfg")) continue;
            if (name.matches("data/[^/]+/(recipes|advancements)/.*\\.json") && NEW.matcher(Files.readString(file)).find()) {
                System.out.println("NOTE left out " + name);
                continue;
            }
            Path out = to.resolve(name);
            Files.createDirectories(out.getParent());
            try {
                if (name.equals("fabric.mod.json")) write(out, mod(read(file)));
                else if (name.equals("pack.mcmeta")) write(out, pack(read(file), forge));
                else if (forge && name.equals("META-INF/mods.toml")) Files.writeString(out, Files.readString(file).replace("[43.4.0,)", "[40.2.0,)").replace("[1.19.2]", "[1.18.2]"));
                else if (forge && name.endsWith(".mixins.json")) Files.writeString(out, Files.readString(file).replaceAll("\\s*\"GeometryLoadersAccessor\",?", "")
                        .replace("\"FluidMixin\",", "\"FluidMixin\",\"GameDataMixin\",")
                        // Newer versions of Forge do this one by themselves.
                        .replace("\"ServerPlayerMixin\",", "\"ServerPlayerMixin\",\"TrunkPlacerMixin\","));
                else if (forge && name.startsWith("assets/") && name.endsWith(".json") && Files.readString(file).contains("\"forge:")) write(out, model(read(file)));
                else Files.copy(file, out);
            } catch (RuntimeException e) { throw new IllegalStateException("Cannot change " + name, e); }
        }
    }

    private static JsonObject read(Path file) throws IOException { return JsonParser.parseString(Files.readString(file)).getAsJsonObject(); }

    private static void write(Path file, JsonObject json) throws IOException { Files.writeString(file, GSON.toJson(json)); }

    private static JsonObject mod(JsonObject mod) {
        JsonObject depends = mod.getAsJsonObject("depends");
        depends.addProperty("minecraft", "1.18.2");
        depends.addProperty("fabric-api", ">=0.77.0");
        depends.addProperty("industrialnexus_oldest", "*");
        return mod;
    }

    /** The loaders of Forge had other names and options. */
    private static JsonObject model(JsonObject model) {
        if (!model.has("loader")) return model;
        String loader = model.get("loader").getAsString();
        if (loader.equals("forge:fluid_container")) {
            model.addProperty("loader", "forge:bucket");
            rename(model, "flip_gas", "flipGas");
            rename(model, "cover_is_mask", "coverIsMask");
            rename(model, "apply_fluid_luminosity", "applyFluidLuminosity");
        } else if (loader.equals("forge:obj")) {
            rename(model, "flip_v", "flip-v");
            rename(model, "emissive_ambient", "ambientToFullbright");
            rename(model, "automatic_culling", "detectCullableFaces");
            rename(model, "shade_quads", "diffuseLighting");
            rename(model, "mtl_override", "materialLibraryOverride");
        }
        return model;
    }

    private static void rename(JsonObject json, String from, String to) { if (json.has(from)) json.add(to, json.remove(from)); }

    private static JsonObject pack(JsonObject json, boolean forge) {
        json.getAsJsonObject("pack").addProperty("pack_format", forge ? 9 : 8);
        return json;
    }
}
