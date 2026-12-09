package model;

public enum Rank {
    ACE(1, 1),
    TWO(2, 2),
    THREE(3, 3),
    FOUR(4, 4),
    FIVE(5, 5),
    SIX(6, 6),
    SEVEN(7, 7),
    EIGHT(8, 8),
    NINE(9, 9),
    TEN(0, 10),
    JACK(0, 11),
    QUEEN(0, 12),
    KING(0, 13);

    private final int point;
    private final int sequenceValue;


    Rank(int point, int sequenceValue) {
        this.point = point;
        this.sequenceValue = sequenceValue;
    }

    public int getPoint() {
        return point;
    }

    public int getSequenceValue() {
        return sequenceValue;
    }

    public boolean isFaceCard() {
        return this == JACK || this == QUEEN || this == KING;
    }
}
