package industrialnexus.neo.neoforgespi.language;

import org.objectweb.asm.Type;

import java.lang.annotation.ElementType;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The annotations found in the classes of a mod, without loading them. */
public record ModFileScanData(Set<AnnotationData> annotations) {
    public Set<AnnotationData> getAnnotations() { return annotations; }

    public record AnnotationData(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {
        /** The names of enum constants, for a value that holds one or more of them; {@code null} without the value. */
        @SuppressWarnings("unchecked")
        public List<String> enums(String key) {
            Object value = annotationData.get(key);
            return value == null ? null : (List<String>) value;
        }
    }
}
