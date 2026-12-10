package model;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Hand {
    private static final int MAX_CARDS = 3;
    private final List<Card> cards;

    public Hand() {
        this.cards = new ArrayList<>();
    }

    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Card cannot be null.");
        }
        if (cards.size() >= MAX_CARDS) {
            throw new IllegalStateException("A hand cannot hold more than " + MAX_CARDS + " cards.");
        }
        cards.add(card);
    }

    public void clear() {
        cards.clear();
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public int getCardCount() {
        return cards.size();
    }

    public int calculatePoints() {
        int sum = 0;
        for (Card card : cards) {
            sum += card.getPoint();
        }
        return sum % 10;
    }

    @Override
    public String toString() {
        return cards.toString();
    }

}

