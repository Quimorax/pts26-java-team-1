package sk.uniba.fmph.dcs.power_grid;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Multiset helpers for lists of resources.
 */
final class ResourceLists {
    private ResourceLists() {
        // utility class
    }

    private static Map<Resource, Integer> count(final List<Resource> list) {
        final Map<Resource, Integer> m = new EnumMap<>(Resource.class);
        for (final Resource r : list) {
            m.merge(r, 1, Integer::sum);
        }
        return m;
    }

    /**
     * Checks that a list is a sub-multiset of another one.
     *
     * @param held the bigger list
     * @param sub the list that should be contained
     * @return true iff every resource of sub is present in held often enough
     */
    static boolean containsAll(final List<Resource> held,
                               final List<Resource> sub) {
        final Map<Resource, Integer> h = count(held);
        for (final Map.Entry<Resource, Integer> e : count(sub).entrySet()) {
            if (h.getOrDefault(e.getKey(), 0) < e.getValue()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Subtracts a sub-multiset (caller must check containsAll first).
     *
     * @param held the bigger list
     * @param sub the list to remove
     * @return held without sub
     */
    static List<Resource> minus(final List<Resource> held,
                                final List<Resource> sub) {
        final List<Resource> result = new ArrayList<>(held);
        for (final Resource r : sub) {
            result.remove(r);
        }
        return result;
    }
}
