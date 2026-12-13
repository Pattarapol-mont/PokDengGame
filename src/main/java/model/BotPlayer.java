package model;

import java.util.Random;

public class BotPlayer extends Player {
    private final Random random;
    private int currentBet;

    public BotPlayer(String name, int initialBalance) {

        this(name, initialBalance, new Random());
    }

    public BotPlayer(String name, int initialBalance, Random random) {
        super(name, initialBalance);
        this.random = random;
        this.currentBet = 100;
    }

    public void setCurrentBet(int currentBet) {
        this.currentBet = currentBet;
    }
    @Override
    public void takeTurn(Deck deck) {
        if (turnFinished || getHand().getCardCount() >= 3) {
            return;
        }
        int points = getHand().calculatePoints();
        int roll = random.nextInt(100); // สุ่มเลข 0-99

        if (points <= 2) {
            if (canSurrender(currentBet) && roll < 40) {
                surrender();
            } else {
                hit(deck.draw());
            }
        } else if (points <= 4) {
            if (roll < 80) {
                hit(deck.draw());
            } else {
                stay();
            }
        } else if (points == 5) {
            if (roll < 50) {
                hit(deck.draw());
            } else {
                stay();
            }
        } else {
            if (roll < 10) {
                hit(deck.draw());
            } else {
                stay();
            }
        }
    }
}
