package powergrid;

/** Money of one player. Starting capital is 50 Elektro. */
public class PlayerMoney {
    public static final int STARTING_MONEY = 50;

    /** Bureaucracy income for 0..20 powered cities. */
    private static final int[] INCOME = {
        10, 22, 33, 44, 54, 64, 73, 82, 90, 98, 105,
        112, 118, 124, 129, 134, 138, 142, 145, 148, 150
    };

    private final PlayerColor color;
    private int currentMoney;

    public PlayerMoney(PlayerColor color) {
        this(color, STARTING_MONEY);
    }

    /** Constructor for tests (arbitrary starting balance). */
    public PlayerMoney(PlayerColor color, int startingMoney) {
        if (startingMoney < 0) throw new IllegalArgumentException("negative money");
        this.color = color;
        this.currentMoney = startingMoney;
    }

    public PlayerColor color() { return color; }

    public int currentMoney() { return currentMoney; }

    public boolean hasEnoughMoney(int amount) { return amount <= currentMoney; }

    /** @throws IllegalArgumentException for a negative amount, IllegalStateException if the player cannot afford it */
    public void spendMoney(int amount) {
        if (amount < 0) throw new IllegalArgumentException("negative amount");
        if (!hasEnoughMoney(amount)) throw new IllegalStateException("not enough money");
        currentMoney -= amount;
    }

    /** Adds the Bureaucracy income for the given number of powered cities (more than 20 pays like 20). */
    public void receiveMoney(int numberOfTowns) {
        if (numberOfTowns < 0) throw new IllegalArgumentException("negative number of towns");
        currentMoney += INCOME[Math.min(numberOfTowns, INCOME.length - 1)];
    }

    public String state() { return "{\"color\":\"" + color + "\",\"money\":" + currentMoney + "}"; }
}
