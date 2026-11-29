package sk.uniba.fmph.dcs.power_grid;

import static org.junit.Assert.*;
import org.junit.Test;

public class PlayerMoneyTest {
    @Test public void startsWith50() {
        PlayerMoney m = new PlayerMoney(PlayerColor.RED);
        assertEquals(50, m.currentMoney());
        assertEquals(PlayerColor.RED, m.color());
    }

    @Test public void hasEnoughMoneyBoundary() {
        PlayerMoney m = new PlayerMoney(PlayerColor.RED, 10);
        assertTrue(m.hasEnoughMoney(10));
        assertTrue(m.hasEnoughMoney(0));
        assertFalse(m.hasEnoughMoney(11));
    }

    @Test public void spendMoneyReducesBalance() {
        PlayerMoney m = new PlayerMoney(PlayerColor.BLUE);
        m.spendMoney(20);
        assertEquals(30, m.currentMoney());
        m.spendMoney(30);
        assertEquals(0, m.currentMoney());
    }

    @Test public void spendMoreThanOwnedThrowsAndKeepsBalance() {
        PlayerMoney m = new PlayerMoney(PlayerColor.BLUE, 5);
        assertThrows(IllegalStateException.class, () -> m.spendMoney(6));
        assertEquals(5, m.currentMoney());
    }

    @Test public void spendNegativeThrows() {
        PlayerMoney m = new PlayerMoney(PlayerColor.BLUE);
        assertThrows(IllegalArgumentException.class, () -> m.spendMoney(-1));
    }

    @Test public void negativeStartingMoneyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerMoney(PlayerColor.RED, -1));
    }

    @Test public void receiveMoneyFollowsOfficialTable() {
        int[] expected = {10, 22, 33, 44, 54, 64, 73, 82, 90, 98, 105,
                          112, 118, 124, 129, 134, 138, 142, 145, 148, 150};
        for (int towns = 0; towns <= 20; towns++) {
            PlayerMoney m = new PlayerMoney(PlayerColor.GREEN, 0);
            m.receiveMoney(towns);
            assertEquals("towns=" + towns, expected[towns], m.currentMoney());
        }
    }

    @Test public void receiveMoneyAddsToExistingBalance() {
        PlayerMoney m = new PlayerMoney(PlayerColor.GREEN, 7);
        m.receiveMoney(3);
        assertEquals(51, m.currentMoney()); // 7 + 44 (3 cities)
    }

    @Test public void receiveMoneyAbove20PaysLikeTwenty() {
        PlayerMoney m = new PlayerMoney(PlayerColor.GREEN, 0);
        m.receiveMoney(25);
        assertEquals(150, m.currentMoney());
    }

    @Test public void receiveMoneyNegativeThrows() {
        PlayerMoney m = new PlayerMoney(PlayerColor.GREEN);
        assertThrows(IllegalArgumentException.class, () -> m.receiveMoney(-1));
    }
}
