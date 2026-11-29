package sk.uniba.fmph.dcs.power_grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

/**
 * Resource tokens held by one player.
 */
public final class PlayerResources {
    private final PlayerPowerPlants powerPlants;
    private final ResourceMarket resourceMarket;
    private final ResourcePool resourcePool;
    private List<Resource> resources = new ArrayList<>();

    /**
     * Creates an empty storage.
     *
     * @param powerPlants plants of the player (storage capacity)
     * @param resourceMarket market to buy from
     * @param resourcePool pool receiving discarded or burned resources
     */
    public PlayerResources(final PlayerPowerPlants powerPlants,
                           final ResourceMarket resourceMarket,
                           final ResourcePool resourcePool) {
        this.powerPlants = powerPlants;
        this.resourceMarket = resourceMarket;
        this.resourcePool = resourcePool;
    }

    /**
     * Returns the held resources.
     *
     * @return read-only list of resources
     */
    public List<Resource> resources() {
        return Collections.unmodifiableList(resources);
    }

    /**
     * Buys resources if they are on the market, cost at most maxMoney and
     * fit on the player's plants.
     *
     * @param toBuy resources to buy
     * @param maxMoney money the player can spend
     * @return the price (the caller must pay it) or empty if impossible;
     *         nothing changes in that case
     */
    public OptionalInt buyResources(final List<Resource> toBuy,
                                    final int maxMoney) {
        if (toBuy.isEmpty()) {
            return OptionalInt.of(0);
        }
        final Integer price = resourceMarket.getPrice(toBuy);
        if (price == null || price > maxMoney) {
            return OptionalInt.empty();
        }
        final List<Resource> after = new ArrayList<>(resources);
        after.addAll(toBuy);
        if (!powerPlants.canStoreResources(after)) {
            return OptionalInt.empty();
        }
        resourceMarket.takeResources(toBuy);
        resources = after;
        return OptionalInt.of(price);
    }

    /**
     * Removes a plant (the 4th plant case) and keeps only the given
     * resources; the rest goes back to the pool.
     *
     * @param number plant to remove
     * @param resourcesToKeep resources the player keeps
     * @return false (and nothing changes) if the request is invalid
     */
    public boolean removePowerPlant(final PowerPlantNumber number,
                                    final List<Resource> resourcesToKeep) {
        if (!ResourceLists.containsAll(resources, resourcesToKeep)) {
            return false;
        }
        if (!powerPlants.removePowerPlant(number, resourcesToKeep)) {
            return false;
        }
        final List<Resource> discarded =
            ResourceLists.minus(resources, resourcesToKeep);
        resources = new ArrayList<>(resourcesToKeep);
        if (!discarded.isEmpty()) {
            resourcePool.putResources(discarded);
        }
        return true;
    }

    /**
     * Burns resources on the given plants.
     *
     * @param plantNumbers plants to run
     * @param toBurn resources to burn
     * @return powered cities or an error (nothing changes on error)
     */
    public Variant<Integer, RequestError> usePowerPlant(
            final List<PowerPlantNumber> plantNumbers,
            final List<Resource> toBurn) {
        if (!ResourceLists.containsAll(resources, toBurn)) {
            return Variant.failure(new RequestError(
                "player does not own the resources to burn"));
        }
        final Variant<Integer, RequestError> result =
            powerPlants.usePowerPlants(plantNumbers, toBurn);
        if (result instanceof Variant.Failure<Integer, RequestError>) {
            return result;
        }
        resources = ResourceLists.minus(resources, toBurn);
        if (!toBurn.isEmpty()) {
            resourcePool.putResources(new ArrayList<>(toBurn));
        }
        return result;
    }

    /**
     * Computes how many cities the held resources could power at most.
     *
     * @return maximum number of powered cities
     */
    public int maxSuppliableTowns() {
        return powerPlants.maxSuppliableTowns(resources);
    }

    /**
     * Describes the resources as text.
     *
     * @return textual state
     */
    public String state() {
        return resources.toString();
    }
}
