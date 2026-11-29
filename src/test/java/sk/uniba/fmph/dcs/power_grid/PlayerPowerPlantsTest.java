package sk.uniba.fmph.dcs.power_grid;

import static sk.uniba.fmph.dcs.power_grid.TestSupport.*;
import static org.junit.Assert.*;

import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class PlayerPowerPlantsTest {
    private PlayerPowerPlants plants;

    @Before
    public void setUp() {
        plants = newPlants();
    }

    private void receive(final PowerPlant... ps) {
        for (PowerPlant p : ps) {
            plants.receivePowerPlant(p);
        }
    }

    @Test
    public void bestPowerPlantOfNoPlantsIsEmpty() {
        assertTrue(plants.bestPowerPlant().isEmpty());
    }

    @Test
    public void bestPowerPlantIsHighestNumber() {
        receive(plant(13, 1), plant(42, 3), plant(7, 1));
        assertEquals(42, plants.bestPowerPlant().get().number());
    }

    @Test
    public void firstThreePlantsAreAccepted() {
        assertTrue(plants.receivePowerPlant(plant(3, 1)));
        assertTrue(plants.receivePowerPlant(plant(4, 1)));
        assertTrue(plants.receivePowerPlant(plant(5, 1)));
        assertEquals(3, plants.powerPlants().size());
    }

    @Test
    public void fourthPlantReturnsFalse() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1));
        assertFalse(plants.receivePowerPlant(plant(6, 1)));
        assertEquals(4, plants.powerPlants().size());
    }

    @Test(expected = IllegalStateException.class)
    public void fifthPlantWithoutRemovalThrows() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), plant(6, 1));
        plants.receivePowerPlant(plant(7, 1));
    }

    @Test
    public void cannotRemoveWhenOnlyThreePlants() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1));
        assertFalse(plants.removePowerPlant(num(3), List.of()));
        assertEquals(3, plants.powerPlants().size());
    }

    @Test
    public void cannotRemoveJustBoughtPlant() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), plant(6, 1));
        assertFalse(plants.removePowerPlant(num(6), List.of()));
        assertEquals(4, plants.powerPlants().size());
    }

    @Test
    public void cannotRemoveUnknownPlant() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), plant(6, 1));
        assertFalse(plants.removePowerPlant(num(99), List.of()));
        assertEquals(4, plants.powerPlants().size());
    }

    @Test
    public void removesOldPlant() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), plant(6, 1));
        assertTrue(plants.removePowerPlant(num(4), coal(2)));
        assertEquals(List.of(3, 5, 6), plants.powerPlants().stream().map(p -> p.number().number()).toList());
    }

    @Test
    public void removalRejectedWhenKeptResourcesDoNotFitOnRemainingPlants() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), oilPlant(6, 1, 1)); // coal capacity 6, minus the removed one = 4
        assertFalse(plants.removePowerPlant(num(3), coal(6)));
        assertEquals(4, plants.powerPlants().size());
        assertTrue(plants.removePowerPlant(num(3), coal(4)));
        assertEquals(3, plants.powerPlants().size());
    }

    @Test
    public void afterRemovalAnotherPlantCanBeBoughtAndRemoved() {
        receive(plant(3, 1), plant(4, 1), plant(5, 1), plant(6, 1));
        assertTrue(plants.removePowerPlant(num(3), List.of()));
        assertFalse(plants.receivePowerPlant(plant(8, 1)));
        assertTrue(plants.removePowerPlant(num(4), List.of()));
    }

    @Test
    public void canStoreResourcesRespectsCapacity() {
        receive(plant(3, 1)); // capacity 2 coal
        assertTrue(plants.canStoreResources(coal(2)));
        assertFalse(plants.canStoreResources(coal(3)));
        assertFalse(plants.canStoreResources(List.of(Resource.OIL)));
    }

    @Test
    public void usePlantsReturnsPoweredCities() {
        receive(plant(3, 1), coalPlant(10, 2, 3));
        assertEquals(3, value(plants.usePowerPlants(List.of(num(10)), coal(2))));
    }

    @Test
    public void usePlantsSumsCitiesOfAllChosenPlants() {
        receive(plant(3, 1), coalPlant(10, 2, 3));
        assertEquals(4, value(plants.usePowerPlants(List.of(num(3), num(10)), coal(3))));
    }

    @Test
    public void usePlantsWithWrongNumberOfResourcesIsError() {
        receive(coalPlant(10, 2, 3));
        assertTrue(isFailure(plants.usePowerPlants(List.of(num(10)), coal(1))));
    }

    @Test
    public void usePlantsUnknownPlantIsError() {
        receive(plant(3, 1));
        assertTrue(isFailure(plants.usePowerPlants(List.of(num(5)), coal(1))));
    }

    @Test
    public void usePlantsDuplicatePlantIsError() {
        receive(plant(3, 1));
        assertTrue(isFailure(plants.usePowerPlants(List.of(num(3), num(3)), coal(2))));
    }

    @Test
    public void maxSuppliableTownsUsesBestPlants() {
        receive(plant(3, 1), coalPlant(10, 2, 3));
        assertEquals(0, plants.maxSuppliableTowns(List.of()));
        assertEquals(1, plants.maxSuppliableTowns(coal(1)));
        assertEquals(3, plants.maxSuppliableTowns(coal(2)));
        assertEquals(4, plants.maxSuppliableTowns(coal(3)));
    }
}
