package industrialnexus.back.of;

import java.util.List;
import java.util.NoSuchElementException;

public final class List_ {
    private List_() {}

    private static List some(List list) {
        if (list.isEmpty()) throw new NoSuchElementException();
        return list;
    }

    public static Object getFirst(List list) { return some(list).get(0); }

    public static Object getLast(List list) { return some(list).get(list.size() - 1); }

    public static Object removeLast(List list) { return some(list).remove(list.size() - 1); }

    public static Object removeFirst(List list) { return some(list).remove(0); }

    public static void addFirst(List list, Object value) { list.add(0, value); }

    public static void addLast(List list, Object value) { list.add(value); }
}
