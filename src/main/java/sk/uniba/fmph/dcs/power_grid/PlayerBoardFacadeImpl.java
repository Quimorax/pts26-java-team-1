package sk.uniba.fmph.dcs.power_grid;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Everything one player owns: money, power plants and resources.
 */
public final class PlayerBoardFacadeImpl implements PlayerBoardPort {
    /**
     * Returned by bestPowerPlantNumber for a player without any plant. It is
     * lower than every real plant number (the cheapest real plant is 3).
     */
    public static final PowerPlantNumber NO_POWER_PLANT =
        new PowerPlantNumber(1);

    private final PlayerMoney money;
    private final PlayerPowerPlants powerPlants;
    private final PlayerResources resources;

    /**
     * Creates a board from its parts.
     *
     * @param money money of the player
     * @param powerPlants plants of the player
     * @param resources resources of the player
     */
    public PlayerBoardFacadeImpl(final PlayerMoney money,
                                 final PlayerPowerPlants powerPlants,
                                 final PlayerResources resources) {
        this.money = money;
        this.powerPlants = powerPlants;
        this.resources = resources;
    }

    /**
     * Creates a standard player board.
     *
     * @param color color of the player
     * @param store storage rules service
     * @param use burning validation service
     * @param max best-burning service
     * @param market resource market
     * @param pool resource pool
     */
    public PlayerBoardFacadeImpl(final PlayerColor color,
                                 final StoreResources store,
                                 final UsePowerPlants use,
                                 final MaximumNumberOfUsablePowerPlants max,
                                 final ResourceMarket market,
                                 final ResourcePool pool) {
        this.money = new PlayerMoney(color);
        this.powerPlants = new PlayerPowerPlants(store, use, max);
        this.resources = new PlayerResources(powerPlants, market, pool);
    }

    /**
     * Returns the color of the player.
     *
     * @return player color
     */
    public PlayerColor color() {
        return money.color();
    }

    @Override
    public PowerPlantNumber bestPowerPlantNumber() {
        return powerPlants.bestPowerPlant().orElse(NO_POWER_PLANT);
    }

    @Override
    public int outstandingMoney() {
        return money.currentMoney();
    }

    @Override
    public boolean hasEnoughMoney(final int amount) {
        return money.hasEnoughMoney(amount);
    }

    @Override
    public void spendMoney(final int amount) {
        money.spendMoney(amount);
    }

    @Override
    public int numberOfConnectableCities() {
        return resources.maxSuppliableTowns();
    }

    @Override
    public boolean receivePowerPlant(final PowerPlant plant, final int price) {
        // throws if the caller did not check hasEnoughMoney
        money.spendMoney(price);
        return powerPlants.receivePowerPlant(plant);
    }

    @Override
    public Optional<RequestError> removePowerPlant(
            final PowerPlantNumber number,
            final List<Resource> removedResources) {
        final List<Resource> held = resources.resources();
        if (!ResourceLists.containsAll(held, removedResources)) {
            return Optional.of(new RequestError(
                "You cannot discard resources you do not own."));
        }
        // the player says what he throws away; everything else is kept
        final List<Resource> toKeep =
            ResourceLists.minus(held, removedResources);
        if (resources.removePowerPlant(number, toKeep)) {
            return Optional.empty();
        }
        return Optional.of(new RequestError("Cannot remove power plant "
            + number.number() + ": it must be an old plant of the player "
            + "who has 4 plants, and the resources he keeps must fit on "
            + "the remaining plants."));
    }

    @Override
    public Optional<RequestError> buyResources(final List<Resource> toBuy) {
        final OptionalInt cost =
            resources.buyResources(toBuy, money.currentMoney());
        if (cost.isEmpty()) {
            return Optional.of(new RequestError("Cannot buy these resources: "
                + "they are not available, too expensive or do not fit on "
                + "the power plants."));
        }
        money.spendMoney(cost.getAsInt());
        return Optional.empty();
    }

    @Override
    public Variant<Integer, RequestError> usePowerPlants(
            final List<PowerPlantNumber> numbers,
            final List<Resource> resourcesToBurn) {
        return resources.usePowerPlant(numbers, resourcesToBurn);
    }

    @Override
    public void receiveMoney(final int numberOfTowns) {
        money.receiveMoney(numberOfTowns);
    }

    @Override
    public String state() {
        return "{\"color\":\"" + money.color() + "\",\"money\":"
            + money.currentMoney() + ",\"powerPlants\":" + powerPlants.state()
            + ",\"resources\":" + resources.state() + "}";
    }
}
