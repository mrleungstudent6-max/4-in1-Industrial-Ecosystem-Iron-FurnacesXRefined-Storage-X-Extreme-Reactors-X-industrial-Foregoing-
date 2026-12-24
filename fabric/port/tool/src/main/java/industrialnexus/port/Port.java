package industrialnexus.port;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.jar.JarFile;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.InvokeDynamicInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Turns classes that were compiled for one version of the game and Java into classes for an older one.
 * What the older version lacks is taken from the package {@code industrialnexus.back}:
 * <ul>
 * <li>a class that is missing is replaced by the one with the same simple name there;</li>
 * <li>a method, constructor or field of class X is replaced by a static member of {@code of.X_} if there is one.
 * Methods get the object as their first parameter, constructors are called {@code make};</li>
 * <li>an abstract method that a class does not have yet calls the static method {@code impl_name} of {@code of.X_};</li>
 * <li>{@code rules.txt} names the interfaces that classes of the game (by a mixin) or of the mods get in addition,
 * and methods that got other parameters: they are translated wherever they are overridden or called.
 * A file of the same name next to the folder of the module adds those of one loader.</li>
 * </ul>
 * In the end every reference to the game, its libraries and Java is looked up; anything that is not there stops the build.
 */
public final class Port {
    /** Where the classes are that stand for missing ones; each older version has a package of its own. */
    private static final String BACK = System.getProperty("port.package", "industrialnexus/back/");
    private static final String OF = BACK + "of/";

    private final Map<String, ClassNode> old;
    private final Map<String, ClassNode> now;
    private final Map<String, ClassNode> mine = new HashMap<>();
    private final Map<String, ClassNode> all;
    private final Map<String, Optional<ClassNode>> jdk = new HashMap<>();
    /** Interfaces that classes of the game get by a mixin, and those that the transformed classes get when they have the first one. */
    private final Map<String, List<String>> injected = new HashMap<>();
    private final Map<String, List<String>> added = new HashMap<>();
    private final Map<String, List<Adapted>> adapted = new HashMap<>();
    /** The methods that the current class gets in addition. */
    private Map<String, MethodNode> extra = new java.util.LinkedHashMap<>();
    private final TreeMap<String, TreeSet<String>> problems = new TreeMap<>();
    private final TreeMap<String, TreeSet<String>> notes = new TreeMap<>();
    private final Set<String> replaced = new HashSet<>();
    private final Set<String> forced = new HashSet<>();
    private final Set<String> unused = new HashSet<>(), never = new HashSet<>();
    private final Map<String, String> same = new java.util.HashMap<>();
    private final Set<String> left = new HashSet<>();
    private String current = "";

    private final Remapper names = new Remapper(Opcodes.ASM9) {
        @Override
        public String map(String name) { return rename(name); }
    };

    /** Arguments: classes of the old game, classes of the new one with the package back, own classes, folder of the result, folders with the classes to change,
     * folders of a module: a class with a source file in src/main/java replaces the changed one, and those in left-out.txt are not needed. */
    public static void main(String[] args) throws Exception {
        String[] folders = args[5].split(File.pathSeparator);
        Path more = Path.of(folders[0]).resolve("../rules.txt");
        Port port = new Port(load(args[0], false), load(args[1], false), load(args[2], true), Files.exists(more) ? Files.readString(more) : "");
        Path out = Path.of(args[3]);
        String[] sources = args[4].split(File.pathSeparator);
        boolean strict = args.length <= 6 || !args[6].equals("report");
        for (String folder : folders) {
            Path own = Path.of(folder), java = own.resolve("src/main/java");
            if (Files.isDirectory(java)) try (var files = Files.walk(java)) {
                files.filter(f -> f.toString().endsWith(".java")).forEach(f -> port.left.add(java.relativize(f).toString().replace(File.separatorChar, '/').replace(".java", "")));
            }
            if (Files.exists(own.resolve("left-out.txt"))) port.left.addAll(Files.readAllLines(own.resolve("left-out.txt")));
        }
        port.run(sources, out);
        port.problems.forEach((what, where) -> System.out.println("MISSING " + what + "  " + shorten(where)));
        port.notes.forEach((what, where) -> System.out.println("NOTE " + what + "  " + shorten(where)));
        System.out.println(port.problems.size() + " missing references");
        if (strict && !port.problems.isEmpty()) System.exit(1);
    }

    private static String shorten(Set<String> where) {
        List<String> list = where.stream().limit(4).map(w -> w.substring(w.lastIndexOf('/') + 1)).toList();
        return where.size() + " " + list;
    }

    private static Map<String, ClassNode> load(String path, boolean code) throws IOException {
        Map<String, ClassNode> found = new HashMap<>();
        String list = path.startsWith("@") ? Files.readString(Path.of(path.substring(1))).strip().replace('\n', File.pathSeparatorChar) : path;
        for (String entry : list.split(File.pathSeparator)) {
            if (entry.isBlank()) continue;
            Path file = Path.of(entry);
            if (Files.isDirectory(file)) {
                try (var files = Files.walk(file)) {
                    for (Path p : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".class"))::iterator) add(found, Files.readAllBytes(p), code);
                }
            } else if (Files.exists(file)) try (JarFile jar = new JarFile(file.toFile())) {
                for (var e : Collections.list(jar.entries())) if (e.getName().endsWith(".class") && !e.getName().startsWith("META-INF") && !e.getName().equals("module-info.class"))
                    try (InputStream in = jar.getInputStream(e)) { add(found, in.readAllBytes(), code); }
            }
        }
        return found;
    }

    private static void add(Map<String, ClassNode> found, byte[] bytes, boolean code) {
        ClassNode node = new ClassNode();
        new ClassReader(bytes).accept(node, code ? 0 : ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
        found.putIfAbsent(node.name, node);
    }

    private Port(Map<String, ClassNode> old, Map<String, ClassNode> now, Map<String, ClassNode> mine, String ownRules) throws IOException {
        this.old = old;
        this.now = now;
        this.mine.putAll(mine);
        for (String name : mine.keySet()) old.remove(name);
        all = new HashMap<>(old);
        all.putAll(mine);
        try (InputStream in = Port.class.getResourceAsStream(System.getProperty("port.rules", "/rules.txt"))) {
            for (String line : (new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8) + "\n" + ownRules).split("\n")) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] p = line.strip().split(" +");
                if (p[0].equals("unused")) unused.add(p[1] + "." + p[2]);
                else if (p[0].equals("never")) never.add(p[1]);
                else if (p[0].equals("as")) same.put(p[1], p[2]);
                else if (p[0].equals("class")) forced.add(p[1]);
                else if (p[0].equals("drop")) adapted.get(p[1]).removeIf(a -> a.name.equals(p[2]));
                else if (p[0].equals("without")) { if (this.mine.containsKey(p[1])) this.mine.get(p[1]).methods.removeIf(m -> m.name.equals(p[2])); }
                else if (p[0].equals("adapt")) adapted.computeIfAbsent(p[1], x -> new ArrayList<>()).add(Adapted.read(line.strip()));
                else (p[0].equals("game") ? injected : added).computeIfAbsent(p[1], x -> new ArrayList<>()).add(p[2]);
            }
        }
        // Classes that were ported before have nothing put into the game yet, so the mixins are asked.
        if (!BACK.equals("industrialnexus/back/")) for (ClassNode c : mine.values()) for (String target : targets(c)) if (all.containsKey(target)) {
            ClassNode before = all.get(target), after = now.get(gone(target) ? same.getOrDefault(target, target) : target);
            for (String i : c.interfaces) {
                if (!before.interfaces.contains(i)) before.interfaces.add(i);
                String to = gone(i) ? same.getOrDefault(i, BACK + simple(i)) : i;
                if (after != null && !after.interfaces.contains(to)) after.interfaces.add(to);
            }
            for (MethodNode m : c.methods) if (m.name.contains("$") && (m.access & Opcodes.ACC_PUBLIC) != 0 && (m.access & Opcodes.ACC_ABSTRACT) == 0) for (ClassNode n : after == null ? List.of(before) : List.of(before, after))
                if (method(n, m.name, m.desc) == null) n.methods.add(new MethodNode(m.access, m.name, m.desc, m.signature, null));
        }
        // The interfaces of the compatibility layer that its mixins add to the game are there in the old version already.
        for (ClassNode c : old.values()) if (now.containsKey(c.name)) for (String i : c.interfaces)
            if (mine.containsKey(i) && !now.get(c.name).interfaces.contains(i)) injected.computeIfAbsent(c.name, x -> new ArrayList<>()).add(i);
        injected.forEach((name, more) -> { ClassNode c = now.get(name); if (c != null) for (String i : more) if (!c.interfaces.contains(i)) c.interfaces.add(i); });
    }

    /** The classes that a mixin changes. */
    private static List<String> targets(ClassNode c) {
        List<String> found = new ArrayList<>();
        if (c.invisibleAnnotations != null) for (var a : c.invisibleAnnotations) if (a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;"))
            for (int i = 0; a.values != null && i < a.values.size(); i += 2) if (List.of("value", "targets").contains(a.values.get(i)))
                for (Object o : (List<?>) a.values.get(i + 1)) found.add(o instanceof Type type ? type.getInternalName() : o.toString().replace('.', '/'));
        return found;
    }

    // ------------------------------------------------------------------ looking things up

    private ClassNode get(Map<String, ClassNode> world, String name) {
        ClassNode c = world.get(name);
        if (c != null || !name.startsWith("java")) return c;
        return jdk.computeIfAbsent(name, n -> {
            try (InputStream in = ClassLoader.getSystemResourceAsStream(n + ".class")) {
                if (in == null) return Optional.empty();
                ClassNode node = new ClassNode();
                new ClassReader(in.readAllBytes()).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG);
                return Optional.of(node);
            } catch (IOException e) { return Optional.empty(); }
        }).orElse(null);
    }

    /** All that a class is, nearest first. */
    private void supers(Map<String, ClassNode> world, String name, LinkedHashSet<String> into) {
        if (name == null || !into.add(name)) return;
        ClassNode c = get(world, name);
        if (c == null) return;
        supers(world, c.superName, into);
        for (String i : c.interfaces) supers(world, i, into);
    }

    private List<String> supers(Map<String, ClassNode> world, String name) {
        LinkedHashSet<String> into = new LinkedHashSet<>();
        supers(world, name, into);
        into.add("java/lang/Object");
        return List.copyOf(into);
    }

    private static MethodNode method(ClassNode c, String name, String desc) {
        if (c != null) for (MethodNode m : c.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
        return null;
    }

    private static FieldNode field(ClassNode c, String name, String desc) {
        if (c != null) for (FieldNode f : c.fields) if (f.name.equals(name) && f.desc.equals(desc)) return f;
        return null;
    }

    private String home(Map<String, ClassNode> world, String owner, String name, String desc) {
        if (owner.startsWith("[")) return "java/lang/Object";
        for (String s : name.equals("<init>") ? List.of(owner) : supers(world, owner)) if (method(get(world, s), name, desc) != null) return s;
        return null;
    }

    private String fieldHome(Map<String, ClassNode> world, String owner, String name, String desc) {
        for (String s : supers(world, owner)) if (field(get(world, s), name, desc) != null) return s;
        return null;
    }

    private static String simple(String name) { return name.substring(name.lastIndexOf('/') + 1); }

    private boolean gone(String name) { return old.containsKey(name) && !now.containsKey(name) || BACK.equals("industrialnexus/back/") && name.equals("java/lang/MatchException") || forced.contains(name); }

    private String rename(String name) {
        if (!gone(name)) return name;
        String to = same.getOrDefault(name, BACK + simple(name));
        if (get(now, to) == null) problem("class " + name);
        return to;
    }

    private void problem(String what) { if (current != null) problems.computeIfAbsent(what, x -> new TreeSet<>()).add(current); }

    private void note(String what) { if (current != null) notes.computeIfAbsent(what, x -> new TreeSet<>()).add(current); }

    /**
     * A method of the old game (as the modules know it) and what it is in the new one. Then how to get the parameters of the new one, and the way back.
     * A parameter is the number of one that is there, or the name of a method of {@code Adapt} with the numbers that it gets; {@code self} is the object.
     */
    private record Adapted(String name, String desc, String toName, String toDesc, List<String> to, List<String> from, String result, String back) {
        static Adapted read(String line) {
            String[] parts = line.split("[|]", -1);
            String[] p = parts[0].strip().split(" +");
            return new Adapted(p[2], p[3], p[4], p[5], list(parts, 1), list(parts, 2), text(parts, 3), text(parts, 4));
        }

        private static String text(String[] parts, int i) { return parts.length > i ? parts[i].strip() : ""; }

        private static List<String> list(String[] parts, int i) { return text(parts, i).isEmpty() ? List.of() : List.of(text(parts, i).split(" +")); }
    }

    private Adapted adapted(String owner, String name, String desc) {
        for (String s : supers(all, owner)) {
            if (mine.containsKey(s) && method(mine.get(s), name, desc) != null) return null;
            for (Adapted a : adapted.getOrDefault(s, List.of())) if (a.name.equals(name) && a.desc.equals(desc)) return a;
        }
        return null;
    }

    /** Puts the parameters on the stack. Everything is in the names of the new game here. */
    private void arguments(MethodNode m, String self, String has, int first, List<String> plan, String wanted) {
        Type[] types = Type.getArgumentTypes(has), wants = Type.getArgumentTypes(wanted);
        if (plan.size() != wants.length) throw new IllegalStateException(m.name + ": " + plan + " for " + wanted);
        int[] at = new int[types.length];
        for (int i = 0, n = first; i < types.length; n += types[i++].getSize()) at[i] = n;
        for (int i = 0; i < wants.length; i++) {
            String p = plan.get(i);
            if (Character.isDigit(p.charAt(0))) { int n = Integer.parseInt(p); m.visitVarInsn(types[n].getOpcode(Opcodes.ILOAD), at[n]); continue; }
            String call = p.contains("(") ? p.substring(0, p.indexOf('(')) : p;
            StringBuilder desc = new StringBuilder("(");
            if (p.contains("(") && !p.endsWith("()")) for (String n : p.substring(p.indexOf('(') + 1, p.length() - 1).split(",")) {
                if (n.equals("self")) { m.visitVarInsn(Opcodes.ALOAD, 0); desc.append('L').append(self).append(';'); }
                else { int k = Integer.parseInt(n); m.visitVarInsn(types[k].getOpcode(Opcodes.ILOAD), at[k]); desc.append(types[k].getDescriptor()); }
            }
            adapt(m, call, desc + ")" + wants[i].getDescriptor());
        }
    }

    private void adapt(MethodNode m, String name, String desc) {
        String home = BACK + "Adapt";
        for (String more : List.of("AdaptClient", "AdaptLoader")) if (method(now.get(BACK + more), name, desc) != null) home = BACK + more;
        if (method(now.get(home), name, desc) == null) problem("back Adapt." + name + desc);
        m.visitMethodInsn(Opcodes.INVOKESTATIC, home, name, desc, false);
    }

    private void finish(MethodNode m, String conversion, String has, String wants) {
        Type from = Type.getReturnType(has), to = Type.getReturnType(wants);
        if (!conversion.isEmpty()) adapt(m, conversion, "(" + (from == Type.VOID_TYPE ? "" : from.getDescriptor()) + ")" + to.getDescriptor());
        m.visitInsn(to.getOpcode(Opcodes.IRETURN));
        extra.put(m.name + m.desc, m);
    }

    /** Calls a method that has other parameters now. The names of this class are still those of the old game. */
    private String[] translated(ClassNode c, String owner, Adapted a, boolean isSuper) {
        String target = rename(owner), desc = names.mapMethodDesc(a.desc);
        // What an earlier step made has other names.
        String name = (isSuper ? "super$" : "call$" + simple(owner) + "$") + (BACK.equals("industrialnexus/back/") ? "" : simple(BACK.substring(0, BACK.length() - 1)) + "$") + a.name;
        String full = isSuper ? desc : "(L" + target + ";" + desc.substring(1);
        if (!extra.containsKey(name + full)) {
            MethodNode m = new MethodNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC | (isSuper ? 0 : Opcodes.ACC_STATIC), name, full, null, null);
            m.visitVarInsn(Opcodes.ALOAD, 0);
            arguments(m, target, desc, 1, a.to, a.toDesc);
            ClassNode n = get(now, target);
            boolean itf = n != null && (n.access & Opcodes.ACC_INTERFACE) != 0;
            m.visitMethodInsn(isSuper ? Opcodes.INVOKESPECIAL : itf ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL, target, a.toName, a.toDesc, itf);
            finish(m, a.back, a.toDesc, desc);
        }
        return new String[] {rename(c.name), name, full};
    }

    /** What the game calls now goes to the method that the class overrides. */
    private void overridden(ClassNode source) {
        for (MethodNode m : source.methods) {
            if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || m.name.startsWith("<")) continue;
            for (String s : supers(all, source.name)) if (!mine.containsKey(s)) {
                for (Adapted a : adapted.getOrDefault(s, List.of())) if (a.name.equals(m.name) && a.desc.equals(m.desc) && !a.from.equals(List.of("-")) && !extra.containsKey(a.toName + a.toDesc)) {
                    MethodNode n = new MethodNode(Opcodes.ACC_PUBLIC, a.toName, a.toDesc, null, null);
                    String desc = names.mapMethodDesc(a.desc);
                    n.visitVarInsn(Opcodes.ALOAD, 0);
                    arguments(n, rename(s), a.toDesc, 1, a.from, desc);
                    boolean itf = (source.access & Opcodes.ACC_INTERFACE) != 0;
                    n.visitMethodInsn(itf ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL, source.name, a.name, desc, itf);
                    finish(n, a.result, desc, a.toDesc);
                }
                ClassNode helper = now.get(OF + simple(s) + "_");
                if (helper != null) for (MethodNode h : helper.methods) if (h.name.equals("over_" + m.name) || h.name.startsWith("over_") && h.name.endsWith("__" + m.name)) {
                    String name = h.name.substring(5).replace("__" + m.name, "");
                    toStatic(source.name, helper.name, h, name);
                }
            }
        }
    }

    /** A method that only calls a static one. */
    private void toStatic(String owner, String helper, MethodNode h, String name) {
        Type[] types = Type.getArgumentTypes(h.desc);
        String desc = Type.getMethodDescriptor(Type.getReturnType(h.desc), java.util.Arrays.copyOfRange(types, 1, types.length));
        if (extra.containsKey(name + desc)) return;
        MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC, name, desc, null, null);
        int at = 0;
        for (Type type : types) { m.visitVarInsn(type.getOpcode(Opcodes.ILOAD), at); at += type.getSize(); }
        m.visitMethodInsn(Opcodes.INVOKESTATIC, helper, h.name, h.desc, false);
        finish(m, "", desc, desc);
    }

    /** Abstract methods that the old game did not have. */
    private void implement(ClassNode c) {
        if ((c.access & (Opcodes.ACC_INTERFACE | Opcodes.ACC_ABSTRACT)) != 0) return;
        extra = new java.util.LinkedHashMap<>();
        abstracts(c.name, m -> {
            for (String s : supers(now, c.name)) {
                ClassNode helper = now.get(OF + simple(s) + "_");
                if (helper != null) for (MethodNode h : helper.methods) if (h.name.equals("impl_" + m.name) && h.desc.equals("(L" + s + ";" + m.desc.substring(1))) { toStatic(c.name, helper.name, h, m.name); return; }
            }
        });
        extra.forEach((key, m) -> { if (method(c, m.name, m.desc) == null) c.methods.add(sized(m)); });
    }

    private MethodNode sized(MethodNode m) {
        m.maxLocals = 24;
        m.maxStack = 24;
        return m;
    }

    // ------------------------------------------------------------------ changing the classes

    private void run(String[] sources, Path out) throws IOException {
        Map<String, Path> files = new TreeMap<>();
        for (String source : sources) try (var walk = Files.walk(Path.of(source))) {
            walk.filter(f -> f.toString().endsWith(".class")).forEach(f -> files.put(Path.of(source).relativize(f).toString().replace(File.separatorChar, '/').replace(".class", ""), f));
        }
        files.keySet().removeIf(f -> left.contains(nest(f)) || left.contains(f));
        Map<String, ClassNode> done = new TreeMap<>();
        for (String name : files.keySet()) {
            current = name;
            done.put(name, change(mine.get(name)));
        }
        for (ClassNode c : done.values()) now.put(c.name, c);
        for (ClassNode c : mine.values()) if (!now.containsKey(c.name)) { current = null; now.put(c.name, change(c)); }
        for (ClassNode c : done.values()) {
            current = c.name;
            implement(c);
            open(c);
            check(c);
            Path to = out.resolve(c.name + ".class");
            Files.createDirectories(to.getParent());
            Files.write(to, write(c));
        }
    }

    private byte[] write(ClassNode c) {
        ClassWriter writer = new ClassWriter(replaced.contains(c.name) ? ClassWriter.COMPUTE_FRAMES : 0) {
            @Override
            protected String getCommonSuperClass(String a, String b) {
                List<String> first = supers(now, a), second = supers(now, b);
                if (second.contains(a)) return a;
                if (first.contains(b)) return b;
                for (String s : first) { ClassNode n = get(now, s); if (second.contains(s) && n != null && (n.access & Opcodes.ACC_INTERFACE) == 0) return s; }
                return "java/lang/Object";
            }
        };
        c.accept(writer);
        return writer.toByteArray();
    }

    private ClassNode change(ClassNode from) {
        ClassNode source = new ClassNode();
        from.accept(source);
        extra = new java.util.LinkedHashMap<>();
        for (MethodNode m : source.methods) {
            constructors(source, m);
            for (AbstractInsnNode insn : m.instructions.toArray()) {
                if (insn instanceof MethodInsnNode call) call(source, m, call);
                else if (insn instanceof FieldInsnNode access) access(m, access);
                else if (insn instanceof InvokeDynamicInsnNode dynamic) {
                    dynamic.bsm = handle(source, dynamic.bsm);
                    for (int i = 0; i < dynamic.bsmArgs.length; i++) if (dynamic.bsmArgs[i] instanceof Handle h) dynamic.bsmArgs[i] = handle(source, h);
                }
            }
        }
        Set<String> more = new LinkedHashSet<>();
        if ((source.access & Opcodes.ACC_INTERFACE) == 0) {
            for (String s : supers(all, source.name)) for (String i : added.getOrDefault(s, List.of())) if (!isMineWith(source.superName, s)) more.add(i);
            if (old.containsKey(source.superName)) more.add(BACK + "Ported");
        }
        if (!targets(source).isEmpty()) for (MethodNode m : source.methods) renamed(m.visibleAnnotations);
        overridden(source);
        Map<String, MethodNode> made = extra;
        ClassNode result = new ClassNode();
        source.accept(new ClassRemapper(result, names));
        // Two types may have become one; then what the step before added for one of them has the same name as what it is for, which stands first.
        Set<String> signatures = new HashSet<>();
        result.methods.removeIf(m -> !signatures.add(m.name + m.desc));
        Set<String> inner = new HashSet<>();
        result.innerClasses.removeIf(i -> i.name.equals(i.outerName) || !inner.add(i.name));
        // An interface can be a class in the other version.
        for (MethodNode m : result.methods) for (var insn : m.instructions) if (insn instanceof MethodInsnNode n) {
            ClassNode target = n.owner.startsWith("[") ? null : get(now, n.owner);
            if (target == null || n.itf == ((target.access & Opcodes.ACC_INTERFACE) != 0)) continue;
            n.itf = !n.itf;
            if (n.getOpcode() == Opcodes.INVOKEINTERFACE) n.setOpcode(Opcodes.INVOKEVIRTUAL);
            else if (n.getOpcode() == Opcodes.INVOKEVIRTUAL) n.setOpcode(Opcodes.INVOKEINTERFACE);
        } else if (insn instanceof InvokeDynamicInsnNode n) for (int i = 0; i < n.bsmArgs.length; i++) if (n.bsmArgs[i] instanceof Handle h && h.getTag() >= Opcodes.H_INVOKEVIRTUAL) {
            ClassNode target = get(now, h.getOwner());
            if (target == null || h.isInterface() == ((target.access & Opcodes.ACC_INTERFACE) != 0)) continue;
            int tag = h.getTag() == Opcodes.H_INVOKEINTERFACE ? Opcodes.H_INVOKEVIRTUAL : h.getTag() == Opcodes.H_INVOKEVIRTUAL ? Opcodes.H_INVOKEINTERFACE : h.getTag();
            n.bsmArgs[i] = new Handle(tag, h.getOwner(), h.getName(), h.getDesc(), !h.isInterface());
        }
        // What a method reference keeps must have exactly the type that a static method takes.
        for (MethodNode m : result.methods) for (var insn : m.instructions)
            if (insn instanceof InvokeDynamicInsnNode n && n.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory") && n.bsmArgs[1] instanceof Handle h && h.getTag() == Opcodes.H_INVOKESTATIC) {
                Type[] kept = Type.getArgumentTypes(n.desc), taken = Type.getArgumentTypes(h.getDesc());
                for (int i = 0; i < kept.length; i++) if (kept[i].getSort() >= Type.ARRAY && taken[i].getSort() >= Type.ARRAY) kept[i] = taken[i];
                n.desc = Type.getMethodDescriptor(Type.getReturnType(n.desc), kept);
            }
        for (String i : more) if (!result.interfaces.contains(i)) result.interfaces.add(i);
        made.forEach((key, m) -> { if (method(result, m.name, m.desc) == null) result.methods.add(sized(m)); });
        result.version = Math.min(result.version, Opcodes.V17);
        return result;
    }

    private boolean isMineWith(String name, String what) { return mine.containsKey(name) && supers(all, name).contains(what); }

    /** The static member that stands for one of the game. */
    private String[] replacement(String owner, String name, String desc, boolean isStatic) { return replacement(owner, name, desc, isStatic, ""); }

    private String[] replacement(String owner, String name, String desc, boolean isStatic, String prefix) {
        for (String s : name.equals("<init>") ? List.of(owner) : supers(all, owner)) {
            if (mine.containsKey(s) && method(mine.get(s), name, desc) != null) return null;
            ClassNode helper = now.get(OF + simple(s) + "_");
            if (helper == null || mine.containsKey(s)) continue;
            String wanted = names.mapMethodDesc(desc);
            if (!isStatic) wanted = "(L" + rename(s) + ";" + wanted.substring(1);
            if (name.equals("<init>")) {
                String parameters = names.mapMethodDesc(desc).replaceAll("\\)V$", ")");
                for (MethodNode m : helper.methods) if (m.name.equals("make") && m.desc.startsWith(parameters)) return new String[] {helper.name, m.name, m.desc};
                continue;
            }
            MethodNode m = method(helper, prefix + name, wanted);
            if (m != null && (m.access & Opcodes.ACC_STATIC) != 0) return new String[] {helper.name, m.name, wanted};
        }
        return null;
    }

    private void constructors(ClassNode c, MethodNode m) {
        List<AbstractInsnNode> open = new ArrayList<>();
        for (AbstractInsnNode insn : m.instructions.toArray()) {
            if (insn.getOpcode() == Opcodes.NEW) open.add(insn);
            if (!(insn instanceof MethodInsnNode call) || !call.name.equals("<init>")) continue;
            int i = open.size() - 1;
            if (i < 0 || !((TypeInsnNode) open.get(i)).desc.equals(call.owner)) continue; // this(...) or super(...)
            AbstractInsnNode start = open.remove(i);
            String[] to = replacement(call.owner, "<init>", call.desc, false);
            if (to == null) continue;
            AbstractInsnNode dup = start.getNext();
            while (dup.getOpcode() < 0) dup = dup.getNext();
            if (dup.getOpcode() != Opcodes.DUP) {
                m.instructions.insert(call, new InsnNode(Opcodes.POP));
            } else m.instructions.remove(dup);
            m.instructions.remove(start);
            m.instructions.set(call, new MethodInsnNode(Opcodes.INVOKESTATIC, to[0], to[1], to[2], false));
            replaced.add(c.name);
        }
    }

    /** A constructor with other parameters. They are put away and come back in the new order. */
    private void constructor(ClassNode c, MethodNode m, MethodInsnNode call) {
        if (mine.containsKey(call.owner)) return;
        for (Adapted a : adapted.getOrDefault(call.owner, List.of())) if (a.name.equals("<init>") && a.desc.equals(call.desc)) {
            String desc = names.mapMethodDesc(call.desc);
            Type[] types = Type.getArgumentTypes(desc);
            int first = m.maxLocals, end = first;
            for (Type type : types) end += type.getSize();
            m.maxLocals = end;
            MethodNode code = new MethodNode(Opcodes.ASM9);
            code.name = "<init>";
            for (int i = types.length - 1, at = end; i >= 0; i--) { at -= types[i].getSize(); code.visitVarInsn(types[i].getOpcode(Opcodes.ISTORE), at); }
            arguments(code, "", desc, first, a.to, a.toDesc);
            m.instructions.insertBefore(call, code.instructions);
            call.desc = a.toDesc;
            replaced.add(c.name);
            return;
        }
    }

    private void call(ClassNode c, MethodNode m, MethodInsnNode call) {
        if (call.owner.startsWith("[") || call.owner.startsWith(BACK)) return;
        if (call.name.equals("<init>")) constructor(c, m, call);
        boolean isSuper = call.getOpcode() == Opcodes.INVOKESPECIAL && !call.name.equals("<init>") && !call.owner.equals(c.name);
        String[] to = call.name.equals("<init>") ? null : replacement(call.owner, call.name, call.desc, call.getOpcode() == Opcodes.INVOKESTATIC, isSuper ? "super_" : "");
        Adapted a = to != null || call.name.equals("<init>") || call.getOpcode() == Opcodes.INVOKESTATIC ? null : adapted(call.owner, call.name, call.desc);
        if (a != null) {
            to = translated(c, call.owner, a, isSuper);
            if (isSuper) {
                call.owner = c.name;
                call.name = to[1];
                call.itf = false;
                return;
            }
        }
        if (to != null) {
            call.setOpcode(Opcodes.INVOKESTATIC);
            call.owner = to[0];
            call.name = to[1];
            call.desc = to[2];
            call.itf = to[0].equals(rename(c.name)) && (c.access & Opcodes.ACC_INTERFACE) != 0;
            if (to[0].equals(OF + "VertexConsumer_")) endVertex(c, m, call);
        } else {
            ClassNode target = get(now, gone(call.owner) ? BACK + simple(call.owner) : call.owner);
            if (target != null && !mine.containsKey(call.owner)) itf(call, (target.access & Opcodes.ACC_INTERFACE) != 0);
        }
    }

    private static void itf(MethodInsnNode call, boolean itf) {
        call.itf = itf;
        if (itf && call.getOpcode() == Opcodes.INVOKEVIRTUAL) call.setOpcode(Opcodes.INVOKEINTERFACE);
        if (!itf && call.getOpcode() == Opcodes.INVOKEINTERFACE) call.setOpcode(Opcodes.INVOKEVIRTUAL);
    }

    /** Vertices had to be ended by a call, which goes to where the result of the last call of the chain is dropped. */
    private void endVertex(ClassNode c, MethodNode m, MethodInsnNode call) {
        AbstractInsnNode next = call.getNext();
        while (next != null && next.getOpcode() < 0) next = next.getNext();
        if (next != null && next.getOpcode() == Opcodes.POP) {
            m.instructions.set(next, new MethodInsnNode(Opcodes.INVOKESTATIC, OF + "VertexConsumer_", "end", "(Lcom/mojang/blaze3d/vertex/VertexConsumer;)V", false));
        } else if (next != null && (next.getOpcode() == Opcodes.ARETURN || next.getOpcode() == Opcodes.ASTORE)) problem("end of the vertex in " + m.name);
    }

    private void access(MethodNode m, FieldInsnNode access) {
        for (String s : supers(all, access.owner)) {
            if (mine.containsKey(s)) { if (field(mine.get(s), access.name, access.desc) != null) return; continue; }
            ClassNode helper = now.get(OF + simple(s) + "_");
            if (helper == null) continue;
            String type = names.mapDesc(access.desc);
            boolean isStatic = access.getOpcode() == Opcodes.GETSTATIC;
            if (isStatic && field(helper, access.name, type) != null) { access.owner = helper.name; return; }
            String desc = (isStatic ? "()" : "(L" + rename(s) + ";)") + type;
            if (access.getOpcode() != Opcodes.PUTFIELD && access.getOpcode() != Opcodes.PUTSTATIC && method(helper, access.name, desc) != null) {
                m.instructions.set(access, new MethodInsnNode(Opcodes.INVOKESTATIC, helper.name, access.name, desc, false));
                return;
            }
        }
    }

    private Handle handle(ClassNode c, Handle h) {
        if (h.getTag() < Opcodes.H_INVOKEVIRTUAL) return h;
        if (h.getOwner().equals("java/lang/runtime/SwitchBootstraps")) return new Handle(h.getTag(), BACK + "SwitchBootstraps", h.getName(), h.getDesc(), false);
        String[] to = replacement(h.getOwner(), h.getName(), h.getDesc(), h.getTag() == Opcodes.H_INVOKESTATIC);
        Adapted a = to != null || h.getTag() == Opcodes.H_INVOKESTATIC || h.getTag() == Opcodes.H_NEWINVOKESPECIAL ? null : adapted(h.getOwner(), h.getName(), h.getDesc());
        if (a != null) to = translated(c, h.getOwner(), a, false);
        if (to != null) return new Handle(Opcodes.H_INVOKESTATIC, to[0], to[1], to[2], to[0].equals(rename(c.name)) && (c.access & Opcodes.ACC_INTERFACE) != 0);
        ClassNode target = mine.containsKey(h.getOwner()) ? null : get(now, gone(h.getOwner()) ? BACK + simple(h.getOwner()) : h.getOwner());
        if (target == null) return h;
        boolean itf = (target.access & Opcodes.ACC_INTERFACE) != 0;
        int tag = itf && h.getTag() == Opcodes.H_INVOKEVIRTUAL ? Opcodes.H_INVOKEINTERFACE : !itf && h.getTag() == Opcodes.H_INVOKEINTERFACE ? Opcodes.H_INVOKEVIRTUAL : h.getTag();
        return new Handle(tag, h.getOwner(), h.getName(), h.getDesc(), itf);
    }

    /** A method may not be less open than the one that it overrides. */
    private void open(ClassNode c) {
        for (MethodNode m : c.methods) {
            if (m.name.startsWith("<") || (m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_PUBLIC)) != 0) continue;
            for (String s : supers(now, c.name)) {
                MethodNode over = s.equals(c.name) ? null : method(get(now, s), m.name, m.desc);
                if (over != null && (over.access & Opcodes.ACC_PUBLIC) != 0) { m.access = m.access & ~Opcodes.ACC_PROTECTED | Opcodes.ACC_PUBLIC; break; }
                if (over != null && (over.access & Opcodes.ACC_PROTECTED) != 0) m.access |= Opcodes.ACC_PROTECTED;
            }
        }
    }

    // ------------------------------------------------------------------ checking the result

    private void check(ClassNode c) {
        mixin(c);
        ClassNode parent = get(now, c.superName);
        if (parent != null && (parent.access & Opcodes.ACC_INTERFACE) != 0) problem("a class to extend: " + c.superName);
        for (String i : c.interfaces) if (i.startsWith(BACK) && get(now, i) == null) problem("class " + i); else if (get(now, i) != null && (get(now, i).access & Opcodes.ACC_INTERFACE) == 0) problem("an interface to implement: " + i);
        overrides(c);
        for (MethodNode m : c.methods) for (AbstractInsnNode insn : m.instructions) {
            if (insn instanceof MethodInsnNode n) called(c, n.owner, n.name, n.desc, n.itf, n.getOpcode() == Opcodes.INVOKESTATIC);
            else if (insn instanceof FieldInsnNode n) {
                if (now.containsKey(n.owner)) {
                    String home = fieldHome(now, n.owner, n.name, n.desc);
                    if (home == null) problem("field " + n.owner + "." + n.name + " " + n.desc);
                    else { FieldNode f = field(get(now, home), n.name, n.desc); access(c, home, f.access, "field " + n.owner + "." + n.name + " " + n.desc); generic(home, n.name, n.desc, f.signature, true); }
                }
            } else if (insn instanceof InvokeDynamicInsnNode n) {
                called(c, n.bsm.getOwner(), n.bsm.getName(), n.bsm.getDesc(), n.bsm.isInterface(), true);
                for (Object arg : n.bsmArgs) if (arg instanceof Handle h && h.getTag() >= Opcodes.H_INVOKEVIRTUAL) called(c, h.getOwner(), h.getName(), h.getDesc(), h.isInterface(), h.getTag() == Opcodes.H_INVOKESTATIC);
                if (n.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory")) lambda(Type.getReturnType(n.desc).getInternalName(), n.name, ((Type) n.bsmArgs[0]).getDescriptor());
            } else if (insn instanceof TypeInsnNode n && n.getOpcode() == Opcodes.NEW && now.containsKey(n.desc)) { ClassNode t = now.get(n.desc); access(c, t.name, t.access, "class " + t.name); }
        }
    }

    /** What a mixin names must be in the class that it changes. */
    private void mixin(ClassNode c) {
        List<String> targets = targets(c);
        if (targets.isEmpty()) return;
        String of = String.join(",", targets);
        for (FieldNode f : c.fields) if (has(f.visibleAnnotations, "Shadow") && targets.stream().noneMatch(t -> fieldHome(now, t, f.name, f.desc) != null)) problem("shadow field " + of + "." + f.name + " " + f.desc);
        for (MethodNode m : c.methods) {
            if ((has(m.visibleAnnotations, "Shadow") || has(m.visibleAnnotations, "Overwrite")) && targets.stream().noneMatch(t -> home(now, t, m.name, m.desc) != null)) problem("shadow method " + of + "." + m.name + m.desc);
            if (m.visibleAnnotations != null) for (var a : m.visibleAnnotations) if (a.values != null) for (int i = 0; i < a.values.size(); i += 2) {
                if (a.values.get(i).equals("method")) for (Object o : (List<?>) a.values.get(i + 1)) {
                    String wanted = ((String) o).replaceFirst("^L[^;(]+;", "");
                    int open = wanted.indexOf('(');
                    for (String t : targets) {
                        ClassNode target = get(now, t);
                        if (target != null && target.methods.stream().noneMatch(n -> wanted.endsWith("*") ? n.name.startsWith(wanted.substring(0, wanted.length() - 1)) : open < 0 ? n.name.equals(wanted) : (n.name + n.desc).equals(wanted))) problem("mixin method " + t + "." + wanted);
                    }
                }
                List<Object> points = new ArrayList<>();
                points(a, points);
                for (Object o : points) if (o instanceof String point && point.matches("L[^;]+;[^;(]+\\(.*")) {
                    String owner = point.substring(1, point.indexOf(';')), rest = point.substring(point.indexOf(';') + 1);
                    int open = rest.indexOf('(');
                    if (home(now, owner, rest.substring(0, open), rest.substring(open)) == null) problem("mixin target " + point);
                }
            }
        }
    }

    private static boolean has(List<org.objectweb.asm.tree.AnnotationNode> annotations, String name) { return annotations != null && annotations.stream().anyMatch(a -> a.desc.endsWith("/" + name + ";")); }

    private static void points(Object from, List<Object> into) {
        if (from instanceof org.objectweb.asm.tree.AnnotationNode a) { if (a.values != null) for (int i = 0; i < a.values.size(); i += 2) if (a.values.get(i).equals("target")) into.add(a.values.get(i + 1)); else points(a.values.get(i + 1), into); }
        else if (from instanceof List<?> list) for (Object o : list) points(o, into);
    }

    /** The types within the strings of a mixin. */
    private void renamed(Object from) {
        if (!(from instanceof org.objectweb.asm.tree.AnnotationNode a) || a.values == null) { if (from instanceof List<?> list) for (Object o : list) renamed(o); return; }
        for (int i = 0; i < a.values.size(); i += 2) {
            Object value = a.values.get(i + 1);
            if (a.values.get(i).equals("target") && value instanceof String s) a.values.set(i + 1, types(s));
            else if (a.values.get(i).equals("method") && value instanceof List<?> list) a.values.set(i + 1, new ArrayList<>(list.stream().map(s -> types((String) s)).toList()));
            else renamed(value);
        }
    }

    private String types(String text) {
        var m = java.util.regex.Pattern.compile("L([^;(]+);").matcher(text);
        return m.replaceAll(r -> java.util.regex.Matcher.quoteReplacement("L" + rename(r.group(1)) + ";"));
    }

    private void called(ClassNode c, String owner, String name, String desc, boolean itf, boolean isStatic) {
        if (owner.startsWith("[") || name.equals("invokeExact") || name.equals("invoke") && owner.startsWith("java/lang/invoke")) return;
        ClassNode target = get(now, owner);
        String what = "method " + owner + "." + name + desc;
        if (target == null) { if (owner.startsWith("java") || old.containsKey(owner)) problem(what); return; }
        if (((target.access & Opcodes.ACC_INTERFACE) != 0) != itf) problem("interface or class " + owner);
        String home = home(now, owner, name, desc);
        if (home == null) { if (!never.contains(owner)) problem(what); return; }
        MethodNode m = method(get(now, home), name, desc);
        if (((m.access & Opcodes.ACC_STATIC) != 0) != isStatic) problem("static " + what);
        access(c, home, m.access, what);
        generic(home, name, desc, m.signature, false);
    }

    private void access(ClassNode c, String home, int access, String what) {
        if (home.startsWith("java")) return;
        String a = home.substring(0, home.lastIndexOf('/') + 1), b = c.name.substring(0, c.name.lastIndexOf('/') + 1);
        if ((access & Opcodes.ACC_PUBLIC) != 0 || home.equals(c.name) || nest(home).equals(nest(c.name))) return;
        if ((access & Opcodes.ACC_PRIVATE) == 0 && a.equals(b)) return;
        if ((access & Opcodes.ACC_PROTECTED) != 0) {
            if (supers(now, c.name).contains(home)) return;
            for (ClassNode o = c; o != null && o.name.contains("$"); ) { o = get(now, o.name.substring(0, o.name.lastIndexOf('$'))); if (o != null && supers(now, o.name).contains(home)) return; }
        }
        problem("access to " + what);
    }

    private static String nest(String name) { return name.contains("$") ? name.substring(0, name.indexOf('$')) : name; }

    /** The same types without their type arguments may mean something else. */
    private void generic(String home, String name, String desc, String signature, boolean isField) {
        ClassNode before = old.get(home);
        if (before == null || now.get(home) == before) return;
        String was = null;
        for (String s : supers(old, home)) {
            if (isField) { FieldNode f = field(get(old, s), name, desc); if (f != null) { was = f.signature; break; } }
            else { MethodNode m = method(get(old, s), name, desc); if (m != null) { was = m.signature; break; } }
        }
        if (was != null && signature != null && !names.mapSignature(was, isField).equals(signature)) note("types " + home + "." + name + " " + was + " => " + signature);
    }

    private void lambda(String type, String name, String desc) {
        if (!now.containsKey(type)) return;
        List<String> open = new ArrayList<>();
        abstracts(type, m -> open.add(m.name + m.desc));
        if (!open.equals(List.of(name + desc)) && !(open.size() == 1 && open.get(0).equals(name + desc))) problem("lambda " + type + "." + name + desc + " but " + open);
    }

    private void abstracts(String type, Consumer<MethodNode> to) {
        List<String> line = supers(now, type);
        Set<String> seen = new HashSet<>();
        for (String s : line) { ClassNode c = get(now, s); if (c == null || s.equals("java/lang/Object")) continue;
            for (MethodNode m : c.methods) {
                if ((m.access & Opcodes.ACC_ABSTRACT) == 0 || (m.access & Opcodes.ACC_STATIC) != 0 || !seen.add(m.name + m.desc)) continue;
                boolean done = method(get(now, "java/lang/Object"), m.name, m.desc) != null;
                for (String t : line) {
                    MethodNode o = method(get(now, t), m.name, m.desc);
                    if (o != null && (o.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0
                            && ((get(now, t).access & Opcodes.ACC_INTERFACE) == 0 || supers(now, t).contains(s))) { done = true; break; }
                }
                if (!done) to.accept(m);
            }
        }
    }

    private boolean translated(String name, String was, String method) {
        for (Adapted a : adapted.getOrDefault(was, List.of())) if (a.name.equals(method)) return true;
        for (String s : supers(all, name)) for (Adapted a : adapted.getOrDefault(s, List.of())) if (a.name.equals(method)) return true;
        return false;
    }

    private void overrides(ClassNode c) {
        if (gone(c.superName)) problem("superclass " + c.superName);
        ClassNode before = mine.get(c.name);
        if ((c.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_INTERFACE)) == 0) abstracts(c.name, m -> problem("implementation of " + m.name + m.desc + " for " + String.join(",", c.interfaces.isEmpty() ? List.of(c.superName) : c.interfaces)));
        for (MethodNode m : c.methods) {
            if (m.name.startsWith("<") || (m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0) continue;
            String is = null, was = null;
            for (String s : supers(now, c.name)) if (!s.equals(c.name) && old.containsKey(s) | s.startsWith(BACK)) {
                MethodNode over = method(get(now, s), m.name, m.desc);
                if (over == null || (over.access & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) continue;
                if (is == null) is = s;
                if ((over.access & Opcodes.ACC_FINAL) != 0) problem("override of final " + s + "." + m.name + m.desc);
            }
            if (before != null) for (String s : supers(all, c.name)) if (!s.equals(c.name) && old.containsKey(s) && was == null)
                for (MethodNode over : get(old, s).methods) if (over.name.equals(m.name) && names.mapMethodDesc(over.desc).equals(m.desc)) was = s;
            if (was != null && is == null && !unused.contains(was + "." + m.name) && !translated(c.name, was, m.name)) problem("override of " + was + "." + m.name + m.desc);
            if (was == null && is != null && !is.startsWith(BACK) && (m.access & Opcodes.ACC_SYNTHETIC) == 0) note("new override of " + is + "." + m.name + m.desc);
        }
    }
}
