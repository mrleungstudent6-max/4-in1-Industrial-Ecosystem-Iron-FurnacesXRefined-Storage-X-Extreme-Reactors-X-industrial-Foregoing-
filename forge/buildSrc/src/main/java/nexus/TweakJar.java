package nexus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.gradle.api.DefaultTask;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputFile;
import org.gradle.api.tasks.TaskAction;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Makes the jar that the modules are compiled against: the game as it is after the access transformers and mixins of the
 * compatibility layer. The access transformer that the game reads at runtime is written from the same list.
 */
public abstract class TweakJar extends DefaultTask {
    @InputFile public abstract RegularFileProperty getGame();
    @InputFiles public abstract ConfigurableFileCollection getTweaks();
    @InputFiles public abstract ConfigurableFileCollection getTransformers();
    /** The names that the members have in a released game, if those are not their own. */
    @InputFile @Optional public abstract RegularFileProperty getMappings();
    @OutputFile public abstract RegularFileProperty getJar();
    @OutputFile public abstract RegularFileProperty getTransformer();

    /** Access by member ("name" for fields, "name(desc)" for methods, "" for the class): the letter f removes final. */
    private final Map<String, Map<String, String>> access = new HashMap<>();
    private final Map<String, List<String>> interfaces = new HashMap<>();

    @TaskAction
    public void run() throws IOException {
        access.clear();
        interfaces.clear();
        List<String> lines = new ArrayList<>();
        for (var file : getTweaks()) for (String line : Files.readAllLines(file.toPath())) {
            // Forge makes this field a method, for which it must stay as it is.
            if (line.contains("BucketItem content")) continue;
            if (line.startsWith("#")) continue;
            String[] p = line.trim().split("\\s+");
            if (p[0].equals("inject-interface")) interfaces.computeIfAbsent(p[1], k -> new ArrayList<>()).add(p[2]);
            else if (p.length > 2 && !p[0].equals("classTweaker") && !p[0].equals("accessWidener")) lines.add(transformer(p));
        }
        SrgNames names = getMappings().isPresent() ? SrgNames.read(getMappings().get().getAsFile().toPath()) : null;
        Files.write(getTransformer().get().getAsFile().toPath(), names == null ? lines : lines.stream().map(names::transformer).toList());
        lines.forEach(this::read);
        for (var file : getTransformers()) Files.readAllLines(file.toPath()).forEach(this::read);
        write(getGame().get().getAsFile().toPath(), getJar().get().getAsFile().toPath());
        if (!interfaces.isEmpty()) throw new IOException("Not in the game: " + interfaces.keySet());
        if (!access.isEmpty()) throw new IOException("Not in the game: " + access.keySet());
    }

    private static String transformer(String[] p) {
        String type = p[2].replace('/', '.');
        String level = p[0].equals("accessible") ? "public" : p[1].equals("class") ? "public-f" : "protected-f";
        return switch (p[1]) {
            case "class" -> level + " " + type;
            case "field" -> level + " " + type + " " + p[3];
            case "method" -> level + " " + type + " " + p[3] + p[4];
            default -> throw new IllegalArgumentException(String.join(" ", p));
        };
    }

    private void read(String line) {
        String[] p = line.replaceAll("#.*", "").trim().split("\\s+");
        if (p.length < 2) return;
        access.computeIfAbsent(p[1].replace('.', '/'), k -> new HashMap<>()).merge(p.length > 2 ? p[2] : "", p[0], TweakJar::merge);
    }

    /** Two lists may ask for the same member: it gets the wider access, and is not final if one of them wants that. */
    private static String merge(String a, String b) {
        String level = a.startsWith("public") || b.startsWith("public") ? "public" : "protected";
        return a.endsWith("-f") || b.endsWith("-f") ? level + "-f" : level;
    }

    private static int apply(int flags, String level) {
        if (level == null) return flags;
        int to = level.startsWith("public") ? Opcodes.ACC_PUBLIC : Opcodes.ACC_PROTECTED;
        if (to == Opcodes.ACC_PUBLIC || (flags & Opcodes.ACC_PUBLIC) == 0) flags = flags & ~(Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED | Opcodes.ACC_PRIVATE) | to;
        return level.endsWith("-f") ? flags & ~Opcodes.ACC_FINAL : flags;
    }

    private void write(Path from, Path to) throws IOException {
        Files.createDirectories(to.getParent());
        Map<String, String> classes = new HashMap<>();
        access.forEach((type, members) -> { if (members.containsKey("")) classes.put(type, members.get("")); });
        try (ZipFile in = new ZipFile(from.toFile()); ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(to))) {
            out.setLevel(1);
            for (ZipEntry entry : Collections.list(in.entries())) {
                if (entry.isDirectory()) continue;
                byte[] bytes = in.getInputStream(entry).readAllBytes();
                if (entry.getName().endsWith(".class")) bytes = change(bytes, classes);
                out.putNextEntry(new ZipEntry(entry.getName()));
                out.write(bytes);
            }
        }
    }

    private byte[] change(byte[] bytes, Map<String, String> classes) {
        ClassReader reader = new ClassReader(bytes);
        String name = reader.getClassName();
        Map<String, String> members = access.remove(name);
        List<String> added = interfaces.remove(name);
        // Forge makes every holder a Supplier of its value. Those of NeoForge are suppliers of a narrower type, which a compiler refuses and the game does not mind.
        boolean holder = name.equals("net/minecraft/core/Holder");
        ClassWriter writer = new ClassWriter(0);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public void visit(int version, int flags, String type, String signature, String parent, String[] implemented) {
                if (added != null) {
                    List<String> all = new ArrayList<>(List.of(implemented));
                    StringBuilder generic = new StringBuilder();
                    if (signature != null) generic.append(signature);
                    else {
                        generic.append('L').append(parent).append(';');
                        for (String i : implemented) generic.append('L').append(i).append(';');
                    }
                    for (String i : added) {
                        all.add(i.replaceAll("<.*", ""));
                        generic.append('L').append(i).append(';');
                    }
                    implemented = all.toArray(String[]::new);
                    signature = generic.toString();
                }
                if (holder) {
                    implemented = java.util.Arrays.stream(implemented).filter(i -> !i.equals("java/util/function/Supplier")).toArray(String[]::new);
                    signature = signature.replace("Ljava/util/function/Supplier<TT;>;", "");
                }
                super.visit(version, apply(flags, classes.get(type)), type, signature, parent, implemented);
            }

            @Override
            public void visitInnerClass(String type, String outer, String inner, int flags) { super.visitInnerClass(type, outer, inner, apply(flags, classes.get(type))); }

            @Override
            public FieldVisitor visitField(int flags, String field, String desc, String signature, Object value) {
                return super.visitField(apply(flags, members == null ? null : members.get(field)), field, desc, signature, value);
            }

            @Override
            public MethodVisitor visitMethod(int flags, String method, String desc, String signature, String[] thrown) {
                if (holder && method.equals("get") && desc.startsWith("()")) return null;
                return super.visitMethod(apply(flags, members == null ? null : members.get(method + desc)), method, desc, signature, thrown);
            }
        }, 0);
        return writer.toByteArray();
    }
}
