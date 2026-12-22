package industrialnexus.neo.fml;

import industrialnexus.neo.neoforgespi.language.ModFileScanData;
import industrialnexus.neo.neoforgespi.language.ModFileScanData.AnnotationData;
import org.objectweb.asm.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.lang.annotation.ElementType;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

final class ModScanner {
    private ModScanner() {}

    static ModFileScanData scan(List<Path> roots) {
        Set<AnnotationData> found = new LinkedHashSet<>();
        for (Path root : roots) {
            try (var files = Files.walk(root)) {
                for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".class")).sorted()::iterator) {
                    try (InputStream in = Files.newInputStream(file)) {
                        new ClassReader(in).accept(new Visitor(found), ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return new ModFileScanData(found);
    }

    private static final class Visitor extends ClassVisitor {
        private final Set<AnnotationData> found;
        private Type type;

        private Visitor(Set<AnnotationData> found) {
            super(Opcodes.ASM9);
            this.found = found;
        }

        @Override
        public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) { type = Type.getObjectType(name); }

        @Override
        public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) { return read(descriptor, ElementType.TYPE, type.getClassName()); }

        @Override
        public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
            return new FieldVisitor(Opcodes.ASM9) {
                @Override
                public AnnotationVisitor visitAnnotation(String descriptor, boolean visible) { return read(descriptor, ElementType.FIELD, name); }
            };
        }

        private AnnotationVisitor read(String descriptor, ElementType target, String member) {
            Map<String, Object> values = new HashMap<>();
            return new AnnotationVisitor(Opcodes.ASM9) {
                @Override
                public void visit(String name, Object value) { values.put(name, value); }

                @Override
                public void visitEnum(String name, String descriptor, String value) { values.put(name, List.of(value)); }

                @Override
                public AnnotationVisitor visitArray(String name) {
                    List<Object> list = new ArrayList<>();
                    values.put(name, list);
                    return new AnnotationVisitor(Opcodes.ASM9) {
                        @Override
                        public void visit(String n, Object value) { list.add(value); }

                        @Override
                        public void visitEnum(String n, String descriptor, String value) { list.add(value); }
                    };
                }

                @Override
                public void visitEnd() { found.add(new AnnotationData(Type.getType(descriptor), target, type, member, values)); }
            };
        }
    }
}
