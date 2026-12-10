package model;

public abstract class Player implements Actionable{
    private final String name;
    private int balance;
    private final Hand hand;
    protected boolean surrendered;
    protected boolean turnFinished;

    public Player(String name, int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.name = name;
        this.balance = initialBalance;
        this.hand = new Hand();
        this.surrendered = false;
        this.turnFinished = false;
    }

    public void prepareForNewRound() {
        hand.clear();
        surrendered = false;
        turnFinished = false;
    }

    public boolean canSurrender(int currentBet) {
        return hand.getCardCount() == 2 && currentBet >= 100 && !turnFinished;
    }

    public void hit(Card card) {
        hand.addCard(card);
        turnFinished = true;
    }

    public void stay() {
        turnFinished = true;
    }

    public void surrender() {
        surrendered = true;
        turnFinished = true;
    }

    public abstract void takeTurn(Deck deck);

    public String getName() {
        return name;
    }

    public int getBalance() {
        return balance;
    }

    public Hand getHand() {
        return hand;
    }

    public boolean isSurrendered() {
        return surrendered;
    }

    public boolean isTurnFinished() {
        return turnFinished;
    }

    public boolean isOutOfMoney() {
        return balance <= 0;
    }

    public void adjustBalance(int amount) {
        this.balance = Math.max(0, this.balance + amount);
    }
}
