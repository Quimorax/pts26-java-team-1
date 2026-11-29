package sk.uniba.fmph.dcs.power_grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Helpers: tests use the REAL classes of the project, no mocks. */
final class TestSupport {
    private TestSupport() {
    }

    static PowerPlantNumber num(final int n) {
        return new PowerPlantNumber(n);
    }

    /** Coal plant: 1 coal per run, so it stores 2 coal. */
    static PowerPlant plant(final int number, final int cities) {
        return coalPlant(number, 1, cities);
    }

    static PowerPlant coalPlant(final int number, final int amount, final int cities) {
        return new PowerPlant(num(number), List.of(Resource.COAL), amount, cities);
    }

    static PowerPlant oilPlant(final int number, final int amount, final int cities) {
        return new PowerPlant(num(number), List.of(Resource.OIL), amount, cities);
    }

    static List<Resource> coal(final int n) {
        return Collections.nCopies(n, Resource.COAL);
    }

    /** Real market with the given number of coal and oil and no garbage/uranium; no refilling. */
    static ResourceMarket market(final int coal, final int oil) {
        List<Resource> start = new ArrayList<>();
        start.addAll(coal(coal));
        start.addAll(Collections.nCopies(oil, Resource.OIL));
        Map<Integer, Map<Resource, Integer>> pattern = new HashMap<>();
        for (int step = 1; step <= 3; step++) {
            Map<Resource, Integer> m = new EnumMap<>(Resource.class);
            for (Resource r : Resource.values()) {
                m.put(r, 0);
            }
            pattern.put(step, m);
        }
        return new ResourceMarket(new ResourcePool(Map.of()), start, pattern);
    }

    static PlayerPowerPlants newPlants() {
        return new PlayerPowerPlants(new StoreResources(), new UsePowerPlants(),
            new MaximumNumberOfUsablePowerPlants());
    }

    static boolean isFailure(final Variant<Integer, RequestError> v) {
        return v instanceof Variant.Failure<Integer, RequestError>;
    }

    static int value(final Variant<Integer, RequestError> v) {
        if (v instanceof Variant.Success<Integer, RequestError> s) {
            return s.value();
        }
        throw new AssertionError("expected success but got " + v);
    }
}
