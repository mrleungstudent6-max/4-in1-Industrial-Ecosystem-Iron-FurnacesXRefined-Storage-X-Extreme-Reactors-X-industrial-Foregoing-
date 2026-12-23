package nexus;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.fabricmc.tinyremapper.IMappingProvider;
import net.fabricmc.tinyremapper.TinyRemapper;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Opcodes;

/** Gives the fields and methods of the game in a jar the names that they have in a released game with Forge, in mixins too. */
public abstract class ReleaseJar extends DefaultTask {
    @InputFile public abstract RegularFileProperty getFrom();
    @InputFile public abstract RegularFileProperty getMappings();
    @Classpath public abstract ConfigurableFileCollection getLibrary();
    @OutputFile public abstract RegularFileProperty getTo();

    @TaskAction
    public void run() throws IOException {
        SrgNames names = SrgNames.read(getMappings().get().getAsFile().toPath());
        Path from = getFrom().get().getAsFile().toPath(), to = getTo().get().getAsFile().toPath();
        Path[] library = getLibrary().getFiles().stream().filter(java.io.File::exists).map(java.io.File::toPath).toArray(Path[]::new);
        Map<String, Map<String, String>> fields = fields(library, names);
        TinyRemapper remapper = TinyRemapper.newRemapper().withMappings(out -> names.members.forEach((owner, members) -> {
            out.acceptClass(owner, owner);
            members.forEach((member, name) -> {
                int desc = member.indexOf('(');
                if (desc >= 0) { if (!member.startsWith("<")) out.acceptMethod(new IMappingProvider.Member(owner, member.substring(0, desc), member.substring(desc)), name); }
                else if (fields.containsKey(owner) && fields.get(owner).containsKey(member)) out.acceptField(new IMappingProvider.Member(owner, member, fields.get(owner).get(member)), name);
            });
        })).extension(new MixinExtension()).build();
        Map<String, byte[]> result = new TreeMap<>();
        try {
            remapper.readClassPath(library);
            remapper.readInputs(from);
            remapper.apply((name, bytes) -> { synchronized (result) { result.put(name + ".class", bytes); } });
        } finally { remapper.finish(); }
        Files.createDirectories(to.getParent());
        try (ZipFile in = new ZipFile(from.toFile()); ZipOutputStreamOf out = new ZipOutputStreamOf(to)) {
            for (ZipEntry entry : Collections.list(in.entries())) {
                if (entry.isDirectory()) continue;
                byte[] changed = result.remove(entry.getName());
                try (InputStream stream = in.getInputStream(entry)) { out.put(entry.getName(), changed != null ? changed : stream.readAllBytes()); }
            }
        }
        if (!result.isEmpty()) throw new IOException("Unexpected classes: " + result.keySet());
    }

    /** The mappings do not tell the types of fields. */
    private static Map<String, Map<String, String>> fields(Path[] library, SrgNames names) throws IOException {
        Map<String, Map<String, String>> found = new HashMap<>();
        for (Path file : library) if (Files.isRegularFile(file)) try (ZipFile jar = new ZipFile(file.toFile())) {
            List<ZipEntry> entries = new ArrayList<>(Collections.list(jar.entries()));
            for (ZipEntry entry : entries) {
                String type = entry.getName().replace(".class", "");
                if (!entry.getName().endsWith(".class") || !names.members.containsKey(type)) continue;
                Map<String, String> fields = found.computeIfAbsent(type, t -> new HashMap<>());
                try (InputStream in = new BufferedInputStream(jar.getInputStream(entry))) {
                    new ClassReader(in).accept(new ClassVisitor(Opcodes.ASM9) {
                        @Override
                        public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
                            fields.put(name, desc);
                            return null;
                        }
                    }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
                }
            }
        }
        return found;
    }

    /** Writes the same bytes every time. */
    private static final class ZipOutputStreamOf implements AutoCloseable {
        private final JarOutputStream out;

        private ZipOutputStreamOf(Path to) throws IOException { out = new JarOutputStream(Files.newOutputStream(to)); }

        private void put(String name, byte[] bytes) throws IOException {
            ZipEntry entry = new ZipEntry(name);
            entry.setTimeLocal(java.time.LocalDateTime.of(1980, 2, 1, 0, 0));
            out.putNextEntry(entry);
            out.write(bytes);
            out.closeEntry();
        }

        @Override
        public void close() throws IOException { out.close(); }
    }
}
