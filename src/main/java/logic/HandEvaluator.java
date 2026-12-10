package logic;

import model.Card;
import model.Hand;
import model.Rank;
import model.Suit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HandEvaluator {
    private HandEvaluator() {
    }

    public static HandResult evaluate(Hand hand) {
        List<Card> cards = hand.getCards();
        int points = hand.calculatePoints();
        int cardCount = cards.size();

        if (cardCount < 2 || cardCount > 3) {
            throw new IllegalArgumentException("จำนวนไพ่ในมือต้องมี 2 หรือ 3 ใบเท่านั้น");
        }

        if (cardCount == 2) {
            if (points == 9) {
                return new HandResult(HandRank.POK_NINE, points);
            }
            if (points == 8) {
                return new HandResult(HandRank.POK_EIGHT, points);
            }
            return new HandResult(HandRank.NORMAL, points);
        }

        if (isThreeOfAKind(cards)) {
            return new HandResult(HandRank.THREE_OF_A_KIND, points);
        }

        boolean straight = isStraight(cards);
        boolean flush = isFlush(cards);

        if (straight && flush) {
            return new HandResult(HandRank.STRAIGHT_FLUSH, points);
        }
        if (straight) {
            return new HandResult(HandRank.STRAIGHT, points);
        }
        if (isThreeYellow(cards)) {
            return new HandResult(HandRank.THREE_YELLOW, points);
        }

        return new HandResult(HandRank.NORMAL, points);
    }

    private static boolean isThreeOfAKind(List<Card> cards) {
        Rank first = cards.get(0).getRank();
        return cards.get(1).getRank() == first && cards.get(2).getRank() == first;
    }

    private static boolean isFlush(List<Card> cards) {
        Suit first = cards.get(0).getSuit();
        return cards.get(1).getSuit() == first && cards.get(2).getSuit() == first;
    }

    private static boolean isStraight(List<Card> cards) {
        List<Integer> values = new ArrayList<>();
        for (Card c : cards) {
            values.add(c.getSequenceValue());
        }
        Collections.sort(values);

        boolean normalStraight = (values.get(1) == values.get(0) + 1)
                && (values.get(2) == values.get(1) + 1);

        boolean qkaStraight = (values.get(0) == 1 && values.get(1) == 12 && values.get(2) == 13);

        return normalStraight || qkaStraight;
    }

    private static boolean isThreeYellow(List<Card> cards) {
        for (Card c : cards) {
            Rank r = c.getRank();
            if (r != Rank.JACK && r != Rank.QUEEN && r != Rank.KING) {
                return false;
            }
        }
        return true;
    }
}
