package logic;

public class HandResult implements Comparable<HandResult>{
    private final HandRank rank;
    private final int points;

    public HandResult(HandRank rank, int points) {
        this.rank = rank;
        this.points = points;
    }

    public HandRank getRank() {
        return rank;
    }

    public int getPoints() {
        return points;
    }

    public boolean isPok() {
        return rank == HandRank.POK_NINE || rank == HandRank.POK_EIGHT;
    }

    @Override
    public int compareTo(HandResult other) {
        if (this.rank.getPriority() != other.rank.getPriority()) {
            return Integer.compare(this.rank.getPriority(), other.rank.getPriority());
        }
        return Integer.compare(this.points, other.points);
    }

    @Override
    public String toString() {
        if (rank == HandRank.NORMAL) {
            return points + " แต้ม";
        }
        return rank.getDisplayName() + " (" + points + " แต้ม)";
    }
}
