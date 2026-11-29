package sk.uniba.fmph.dcs.power_grid;

import static sk.uniba.fmph.dcs.power_grid.TestSupport.*;
import static org.junit.Assert.*;

import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

public class PlayerBoardFacadeImplTest {
    private ResourcePool pool;
    private PlayerBoardFacadeImpl board;

    @Before
    public void setUp() {
        pool = new ResourcePool(Map.of());
        board = new PlayerBoardFacadeImpl(PlayerColor.YELLOW, new StoreResources(), new UsePowerPlants(),
            new MaximumNumberOfUsablePowerPlants(), market(24, 24), pool);
    }

    @Test
    public void initialState() {
        assertEquals(PlayerColor.YELLOW, board.color());
        assertEquals(50, board.outstandingMoney());
        assertEquals(PlayerBoardFacadeImpl.NO_POWER_PLANT, board.bestPowerPlantNumber());
    }

    @Test
    public void moneyDelegation() {
        assertTrue(board.hasEnoughMoney(50));
        assertFalse(board.hasEnoughMoney(51));
        board.spendMoney(15);
        assertEquals(35, board.outstandingMoney());
        board.receiveMoney(2);
        assertEquals(68, board.outstandingMoney()); // 35 + 33
    }

    @Test
    public void receivePowerPlantPaysAndStoresPlant() {
        assertTrue(board.receivePowerPlant(plant(13, 1), 13));
        assertEquals(37, board.outstandingMoney());
        assertEquals(13, board.bestPowerPlantNumber().number());
    }

    @Test
    public void receivePowerPlantWithoutMoneyThrowsAndKeepsState() {
        try {
            board.receivePowerPlant(plant(40, 3), 51);
            fail("expected IllegalStateException");
        } catch (IllegalStateException expected) {
            assertEquals(50, board.outstandingMoney());
            assertEquals(PlayerBoardFacadeImpl.NO_POWER_PLANT, board.bestPowerPlantNumber());
        }
    }

    @Test
    public void fourthPlantReturnsFalseThenRemovalWorks() {
        for (int i = 3; i <= 5; i++) {
            assertTrue(board.receivePowerPlant(plant(i, 1), 1));
        }
        assertFalse(board.receivePowerPlant(plant(6, 1), 1));
        assertTrue(board.removePowerPlant(num(6), List.of()).isPresent());
        assertTrue(board.removePowerPlant(num(3), List.of()).isEmpty());
    }

    @Test
    public void buyResourcesSpendsMoney() {
        board.receivePowerPlant(plant(3, 1), 3);
        assertTrue(board.buyResources(coal(2)).isEmpty());
        assertEquals(50 - 3 - 2, board.outstandingMoney());
    }

    @Test
    public void buyResourcesTooExpensiveDoesNotSpend() {
        board.receivePowerPlant(plant(3, 1), 3);
        board.spendMoney(46);
        assertTrue(board.buyResources(coal(2)).isPresent()); // costs 2, has 1
        assertEquals(1, board.outstandingMoney());
    }

    @Test
    public void buyResourcesThatDoNotFitDoesNotSpend() {
        assertTrue(board.buyResources(coal(1)).isPresent());
        assertEquals(50, board.outstandingMoney());
    }

    @Test
    public void usePowerPlantsBurnsAndPaysNothingByItself() {
        board.receivePowerPlant(coalPlant(5, 2, 2), 5);
        board.buyResources(coal(2));
        int before = board.outstandingMoney();
        Variant<Integer, RequestError> r = board.usePowerPlants(List.of(num(5)), coal(2));
        assertEquals(2, value(r));
        assertEquals(before, board.outstandingMoney());
        assertEquals(2, pool.getResourceCount(Resource.COAL));
        board.receiveMoney(value(r));
        assertEquals(before + 33, board.outstandingMoney());
    }

    @Test
    public void usePowerPlantsErrorIsPropagated() {
        assertTrue(isFailure(board.usePowerPlants(List.of(num(5)), List.of())));
    }

    @Test
    public void numberOfConnectableCitiesUsesHeldResources() {
        board.receivePowerPlant(coalPlant(5, 2, 2), 5);
        assertEquals(0, board.numberOfConnectableCities());
        board.buyResources(coal(2));
        assertEquals(2, board.numberOfConnectableCities());
    }

    @Test
    public void stateMentionsEverything() {
        board.receivePowerPlant(plant(5, 2), 5);
        String s = board.state();
        assertTrue(s.contains("YELLOW"));
        assertTrue(s.contains("45"));
        assertTrue(s.contains("5"));
    }

    @Test
    public void bestPowerPlantIgnoresNoPlantSentinelOnceAPlantIsOwned() {
        board.receivePowerPlant(plant(3, 1), 3);
        assertEquals(3, board.bestPowerPlantNumber().number());
    }

    @Test
    public void implementsThePortUsedByTheTeam() {
        PlayerBoardPort port = board;
        assertEquals(50, port.outstandingMoney());
    }
}
