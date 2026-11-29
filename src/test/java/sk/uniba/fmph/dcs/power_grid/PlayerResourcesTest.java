package sk.uniba.fmph.dcs.power_grid;

import static sk.uniba.fmph.dcs.power_grid.TestSupport.*;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import org.junit.Before;
import org.junit.Test;

public class PlayerResourcesTest {
    private ResourceMarket market;
    private ResourcePool pool;
    private PlayerPowerPlants plants;
    private PlayerResources res;

    @Before
    public void setUp() {
        market = market(24, 24);
        pool = new ResourcePool(Map.of());
        plants = newPlants();
        res = new PlayerResources(plants, market, pool);
    }

    @Test
    public void startsEmpty() {
        assertTrue(res.resources().isEmpty());
    }

    @Test
    public void buySuccessAddsResourcesAndReturnsPrice() {
        plants.receivePowerPlant(coalPlant(3, 2, 1)); // capacity 4 coal
        OptionalInt cost = res.buyResources(coal(2), 100);
        assertEquals(2, cost.getAsInt());
        assertEquals(coal(2), res.resources());
    }

    @Test
    public void buyTakesResourcesFromTheMarket() {
        plants.receivePowerPlant(coalPlant(3, 2, 1));
        assertEquals(2, (int) market.getPrice(coal(2)));
        res.buyResources(coal(2), 100);
        assertEquals(3, (int) market.getPrice(coal(2))); // next two cost 1 + 2
    }

    @Test
    public void buyHigherPricesFollowTheMarket() {
        plants.receivePowerPlant(coalPlant(3, 2, 1));
        assertEquals(5, res.buyResources(coal(4), 100).getAsInt()); // 1 + 1 + 1 + 2
    }

    @Test
    public void buyExactlyAffordableWorksButOneLessFails() {
        plants.receivePowerPlant(coalPlant(3, 2, 1));
        assertTrue(res.buyResources(coal(4), 4).isEmpty());
        assertTrue(res.resources().isEmpty());
        assertEquals(5, res.buyResources(coal(4), 5).getAsInt());
    }

    @Test
    public void buyUnavailableOnMarketFails() {
        res = new PlayerResources(plants, market(0, 0), pool);
        plants.receivePowerPlant(coalPlant(3, 2, 1));
        assertTrue(res.buyResources(coal(1), 100).isEmpty());
        assertTrue(res.resources().isEmpty());
    }

    @Test
    public void buyThatDoesNotFitFailsWithoutChanges() {
        plants.receivePowerPlant(coalPlant(3, 2, 1)); // capacity 4
        assertTrue(res.buyResources(coal(5), 100).isEmpty());
        assertTrue(res.resources().isEmpty());
        assertEquals(5, (int) market.getPrice(coal(4))); // market untouched
    }

    @Test
    public void buyWithoutPlantsFails() {
        assertTrue(res.buyResources(coal(1), 100).isEmpty());
    }

    @Test
    public void buyCountsResourcesAlreadyOwnedForStorage() {
        plants.receivePowerPlant(coalPlant(3, 2, 1)); // capacity 4
        assertTrue(res.buyResources(coal(3), 100).isPresent());
        assertTrue(res.buyResources(coal(2), 100).isEmpty());
        assertTrue(res.buyResources(coal(1), 100).isPresent());
    }

    @Test
    public void buyNothingCostsNothing() {
        assertEquals(0, res.buyResources(List.of(), 0).getAsInt());
    }

    @Test
    public void removePlantReturnsDiscardedResourcesToPool() {
        plants.receivePowerPlant(plant(3, 1));
        plants.receivePowerPlant(plant(4, 1));
        plants.receivePowerPlant(plant(5, 1));
        res.buyResources(coal(3), 100);
        assertFalse(plants.receivePowerPlant(plant(6, 1)));
        assertTrue(res.removePowerPlant(num(3), coal(2)));
        assertEquals(coal(2), res.resources());
        assertEquals(1, pool.getResourceCount(Resource.COAL));
        assertEquals(3, plants.powerPlants().size());
    }

    @Test
    public void removePlantKeepingEverythingPutsNothingInPool() {
        plants.receivePowerPlant(plant(3, 1));
        plants.receivePowerPlant(plant(4, 1));
        plants.receivePowerPlant(plant(5, 1));
        res.buyResources(coal(1), 100);
        plants.receivePowerPlant(plant(6, 1));
        assertTrue(res.removePowerPlant(num(3), coal(1)));
        assertEquals(0, pool.getResourceCount(Resource.COAL));
    }

    @Test
    public void removePlantKeepingResourcesNotOwnedFails() {
        plants.receivePowerPlant(plant(3, 1));
        plants.receivePowerPlant(plant(4, 1));
        plants.receivePowerPlant(plant(5, 1));
        res.buyResources(coal(1), 100);
        plants.receivePowerPlant(plant(6, 1));
        assertFalse(res.removePowerPlant(num(3), coal(2)));
        assertEquals(4, plants.powerPlants().size());
        assertEquals(coal(1), res.resources());
    }

    @Test
    public void removeJustBoughtPlantChangesNothing() {
        plants.receivePowerPlant(plant(3, 1));
        plants.receivePowerPlant(plant(4, 1));
        plants.receivePowerPlant(plant(5, 1));
        res.buyResources(coal(3), 100);
        plants.receivePowerPlant(plant(6, 1));
        assertFalse(res.removePowerPlant(num(6), coal(2)));
        assertEquals(coal(3), res.resources());
        assertEquals(0, pool.getResourceCount(Resource.COAL));
    }

    @Test
    public void useBurnsResourcesAndReturnsThemToPool() {
        plants.receivePowerPlant(coalPlant(5, 2, 3));
        res.buyResources(coal(3), 100);
        Variant<Integer, RequestError> r = res.usePowerPlant(List.of(num(5)), coal(2));
        assertEquals(3, value(r));
        assertEquals(coal(1), res.resources());
        assertEquals(2, pool.getResourceCount(Resource.COAL));
    }

    @Test
    public void useWithResourcesNotOwnedIsErrorAndChangesNothing() {
        plants.receivePowerPlant(coalPlant(5, 2, 3));
        res.buyResources(coal(1), 100);
        assertTrue(isFailure(res.usePowerPlant(List.of(num(5)), coal(2))));
        assertEquals(coal(1), res.resources());
        assertEquals(0, pool.getResourceCount(Resource.COAL));
    }

    @Test
    public void useRejectedByRulesKeepsResources() {
        plants.receivePowerPlant(coalPlant(5, 2, 3)); // needs exactly 2 coal
        res.buyResources(coal(3), 100);
        assertTrue(isFailure(res.usePowerPlant(List.of(num(5)), coal(1))));
        assertEquals(coal(3), res.resources());
        assertEquals(0, pool.getResourceCount(Resource.COAL));
    }

    @Test
    public void useNothingIsAllowed() {
        assertEquals(0, value(res.usePowerPlant(List.of(), List.of())));
    }

    @Test
    public void maxSuppliableTownsUsesHeldResources() {
        plants.receivePowerPlant(coalPlant(5, 2, 3));
        assertEquals(0, res.maxSuppliableTowns());
        res.buyResources(coal(1), 100);
        assertEquals(0, res.maxSuppliableTowns());
        res.buyResources(coal(1), 100);
        assertEquals(3, res.maxSuppliableTowns());
    }
}
