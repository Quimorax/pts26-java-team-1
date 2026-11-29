package sk.uniba.fmph.dcs.power_grid;

/**
 * Money of one player. The starting capital is 50 Elektro.
 */
public final class PlayerMoney {
    /** Starting capital in Elektro. */
    public static final int STARTING_MONEY = 50;

    /** Bureaucracy income for 0..20 powered cities. */
    private static final int[] INCOME = {
        10, 22, 33, 44, 54, 64, 73, 82, 90, 98, 105,
        112, 118, 124, 129, 134, 138, 142, 145, 148, 150
    };

    private final PlayerColor color;
    private int currentMoney;

    /**
     * Creates a player's purse with the standard starting capital.
     *
     * @param color color of the player
     */
    public PlayerMoney(final PlayerColor color) {
        this(color, STARTING_MONEY);
    }

    /**
     * Creates a player's purse with an arbitrary balance (for tests).
     *
     * @param color color of the player
     * @param startingMoney initial balance, must not be negative
     */
    public PlayerMoney(final PlayerColor color, final int startingMoney) {
        if (startingMoney < 0) {
            throw new IllegalArgumentException("negative money");
        }
        this.color = color;
        this.currentMoney = startingMoney;
    }

    /**
     * Returns the color of the player.
     *
     * @return player color
     */
    public PlayerColor color() {
        return color;
    }

    /**
     * Returns the current balance.
     *
     * @return money in Elektro
     */
    public int currentMoney() {
        return currentMoney;
    }

    /**
     * Checks whether the player can pay the given amount.
     *
     * @param amount amount to pay
     * @return true if the balance is at least the amount
     */
    public boolean hasEnoughMoney(final int amount) {
        return amount <= currentMoney;
    }

    /**
     * Pays the given amount.
     *
     * @param amount amount to pay, must not be negative
     * @throws IllegalArgumentException for a negative amount
     * @throws IllegalStateException if the player cannot afford it
     */
    public void spendMoney(final int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("negative amount");
        }
        if (!hasEnoughMoney(amount)) {
            throw new IllegalStateException("not enough money");
        }
        currentMoney -= amount;
    }

    /**
     * Adds the Bureaucracy income for the powered cities.
     * More than 20 cities pay like 20.
     *
     * @param numberOfTowns number of powered cities, not negative
     * @throws IllegalArgumentException for a negative number
     */
    public void receiveMoney(final int numberOfTowns) {
        if (numberOfTowns < 0) {
            throw new IllegalArgumentException("negative number of towns");
        }
        currentMoney += INCOME[Math.min(numberOfTowns, INCOME.length - 1)];
    }

    /**
     * Describes the purse as a JSON-like string.
     *
     * @return textual state
     */
    public String state() {
        return "{\"color\":\"" + color + "\",\"money\":" + currentMoney + "}";
    }
}
