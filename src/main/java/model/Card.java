package model;

public class Card {
    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public int getPoint() {
        return rank.getPoint();
    }

    public int getSequenceValue() {
        return rank.getSequenceValue();
    }

    public String getImageFileName() {
        return suit.name() + "_" + rank.name() + ".png";
    }

    @Override
    public String toString() {
        return rank.name() + " of " + suit.name();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Card card = (Card) o;
        return suit == card.suit && rank == card.rank;
    }
}
