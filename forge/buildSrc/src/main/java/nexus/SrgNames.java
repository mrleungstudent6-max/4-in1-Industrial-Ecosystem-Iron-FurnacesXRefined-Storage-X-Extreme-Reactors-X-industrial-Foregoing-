package nexus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/** The names of fields and methods in the released game with Forge, by class and by "name" or "name(desc)". Classes keep their own. */
final class SrgNames {
    final Map<String, Map<String, String>> members = new HashMap<>();

    static SrgNames read(Path file) throws IOException {
        SrgNames names = new SrgNames();
        Map<String, String> current = null;
        for (String line : Files.readAllLines(file)) {
            String[] p = line.strip().split(" ");
            if (line.startsWith("tsrg2") || line.startsWith("\t\t")) continue;
            if (!line.startsWith("\t")) names.members.put(p[0], current = new HashMap<>());
            else if (p.length == 2) current.put(p[0], p[1]);
            else current.put(p[0] + p[1], p[2]);
        }
        return names;
    }

    /** A line of an access transformer with the names of the released game. */
    String transformer(String line) {
        String[] p = line.split(" ");
        if (p.length < 3) return line;
        var known = members.get(p[1].replace('.', '/'));
        String name = known == null ? null : known.get(p[2]);
        if (name == null) throw new IllegalStateException("No such member: " + line);
        int desc = p[2].indexOf('(');
        return p[0] + " " + p[1] + " " + name + (desc < 0 ? "" : p[2].substring(desc)) + " # " + (desc < 0 ? p[2] : p[2].substring(0, desc));
    }
}
