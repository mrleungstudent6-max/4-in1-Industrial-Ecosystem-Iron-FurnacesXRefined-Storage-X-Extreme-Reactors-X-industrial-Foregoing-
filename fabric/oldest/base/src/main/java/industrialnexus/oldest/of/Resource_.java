package industrialnexus.oldest.of;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.minecraft.server.packs.resources.Resource;

public final class Resource_ {
    private Resource_() {}

    public static InputStream open(Resource resource) { return resource.getInputStream(); }

    public static BufferedReader openAsReader(Resource resource) { return new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)); }
}
