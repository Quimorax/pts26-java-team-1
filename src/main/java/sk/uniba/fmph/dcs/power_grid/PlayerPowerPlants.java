package sk.uniba.fmph.dcs.power_grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Power plants of one player. At most 3; a 4th one is held only until one
 * old plant is removed.
 */
public final class PlayerPowerPlants {
    /** Maximum number of plants a player may keep. */
    public static final int MAX_POWER_PLANTS = 3;

    private final StoreResources storeResources;
    private final UsePowerPlants usePowerPlants;
    private final MaximumNumberOfUsablePowerPlants maximumUsable;

    private final List<PowerPlant> powerPlants = new ArrayList<>();
    /** Plant bought most recently; it cannot be the one discarded. */
    private PowerPlantNumber justReceived;

    /**
     * Creates an empty set of plants.
     *
     * @param storeResources storage rules service
     * @param usePowerPlants burning validation service
     * @param maximumUsable service computing the best possible burning
     */
    public PlayerPowerPlants(final StoreResources storeResources,
                             final UsePowerPlants usePowerPlants,
                             final MaximumNumberOfUsablePowerPlants
                                 maximumUsable) {
        this.storeResources = storeResources;
        this.usePowerPlants = usePowerPlants;
        this.maximumUsable = maximumUsable;
    }

    /**
     * Returns the plants of the player.
     *
     * @return read-only list of plants
     */
    public List<PowerPlant> powerPlants() {
        return Collections.unmodifiableList(powerPlants);
    }

    /**
     * Returns the highest plant number of the player.
     *
     * @return highest number, or empty if the player has no plant
     */
    public Optional<PowerPlantNumber> bestPowerPlant() {
        PowerPlantNumber best = null;
        for (final PowerPlant p : powerPlants) {
            if (best == null || p.number().number() > best.number()) {
                best = p.number();
            }
        }
        return Optional.ofNullable(best);
    }

    /**
     * Adds a bought plant.
     *
     * @param powerPlant the plant
     * @return false if the player has more than 3 plants now and must
     *         remove one with removePowerPlant
     */
    public boolean receivePowerPlant(final PowerPlant powerPlant) {
        if (powerPlants.size() > MAX_POWER_PLANTS) {
            throw new IllegalStateException("a power plant must be removed");
        }
        powerPlants.add(powerPlant);
        justReceived = powerPlant.number();
        return powerPlants.size() <= MAX_POWER_PLANTS;
    }

    /**
     * Checks whether the resources fit on the current plants.
     *
     * @param resources resources to store
     * @return true if they can be stored
     */
    public boolean canStoreResources(final List<Resource> resources) {
        return storeResources.canStoreResources(resources, powerPlants);
    }

    /**
     * Removes one of the old plants when the player has 4. It must be owned,
     * must not be the one just bought and the resources to keep must fit on
     * the remaining 3 plants. On failure nothing changes.
     *
     * @param number number of the plant to remove
     * @param resourcesToKeep resources the player keeps
     * @return true if the plant was removed
     */
    public boolean removePowerPlant(final PowerPlantNumber number,
                                    final List<Resource> resourcesToKeep) {
        if (powerPlants.size() <= MAX_POWER_PLANTS) {
            return false;
        }
        if (number.equals(justReceived)) {
            return false;
        }
        final PowerPlant toRemove = find(number);
        if (toRemove == null) {
            return false;
        }
        final List<PowerPlant> remaining = new ArrayList<>(powerPlants);
        remaining.remove(toRemove);
        if (!storeResources.canStoreResources(resourcesToKeep, remaining)) {
            return false;
        }
        powerPlants.remove(toRemove);
        justReceived = null;
        return true;
    }

    /**
     * Validates burning resources on the chosen plants (Bureaucracy).
     *
     * @param numbers numbers of the plants to run
     * @param resources resources to burn
     * @return number of powered cities or an error
     */
    public Variant<Integer, RequestError> usePowerPlants(
            final List<PowerPlantNumber> numbers,
            final List<Resource> resources) {
        final Set<PowerPlantNumber> seen = new HashSet<>();
        final List<PowerPlant> chosen = new ArrayList<>();
        for (final PowerPlantNumber n : numbers) {
            if (!seen.add(n)) {
                return Variant.failure(new RequestError(
                    "power plant listed twice: " + n.number()));
            }
            final PowerPlant p = find(n);
            if (p == null) {
                return Variant.failure(new RequestError(
                    "player does not own power plant " + n.number()));
            }
            chosen.add(p);
        }
        return usePowerPlants.numberOfSuppliableTowns(resources, chosen);
    }

    /**
     * Computes how many cities could be powered at most.
     *
     * @param resources resources the player has
     * @return maximum number of powered cities
     */
    public int maxSuppliableTowns(final List<Resource> resources) {
        return maximumUsable.numberOfSuppliableTowns(resources, powerPlants);
    }

    private PowerPlant find(final PowerPlantNumber n) {
        for (final PowerPlant p : powerPlants) {
            if (p.number().equals(n)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Describes the plants as a JSON-like string.
     *
     * @return textual state
     */
    public String state() {
        final StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < powerPlants.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(powerPlants.get(i).number().number());
        }
        return sb.append(']').toString();
    }
}
