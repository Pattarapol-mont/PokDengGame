package logic;

import model.Card;
import model.Hand;
import model.Rank;
import model.Suit;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HandEvaluatorTest {
    private Hand createHand(Card... cards) {
        Hand hand = new Hand();
        for (Card c : cards) {
            hand.addCard(c);
        }
        return hand;
    }

    @Test
    void testEvaluatePokHands() {
        Hand pok9 = createHand(new Card(Suit.SPADE, Rank.FIVE), new Card(Suit.HEART, Rank.FOUR));
        Hand pok8 = createHand(new Card(Suit.CLUB, Rank.KING), new Card(Suit.DIAMOND, Rank.EIGHT));

        HandResult res9 = HandEvaluator.evaluate(pok9);
        HandResult res8 = HandEvaluator.evaluate(pok8);

        assertEquals(HandRank.POK_NINE, res9.getRank());
        assertEquals(9, res9.getPoints());
        assertEquals(HandRank.POK_EIGHT, res8.getRank());
        assertEquals(8, res8.getPoints());
    }

    @Test
    void testThreeCardsWithNinePointsIsNotPok() {
        Hand normal9 = createHand(
                new Card(Suit.SPADE, Rank.THREE),
                new Card(Suit.HEART, Rank.THREE),
                new Card(Suit.CLUB, Rank.THREE)
        );
        Hand threeCardsNinePoints = createHand(
                new Card(Suit.SPADE, Rank.FOUR),
                new Card(Suit.HEART, Rank.THREE),
                new Card(Suit.CLUB, Rank.TWO)
        );
        Hand plainNine = createHand(
                new Card(Suit.SPADE, Rank.FIVE),
                new Card(Suit.HEART, Rank.TWO),
                new Card(Suit.CLUB, Rank.TWO)
        );

        assertEquals(HandRank.THREE_OF_A_KIND, HandEvaluator.evaluate(normal9).getRank());
        assertEquals(HandRank.STRAIGHT, HandEvaluator.evaluate(threeCardsNinePoints).getRank());
        assertEquals(HandRank.NORMAL, HandEvaluator.evaluate(plainNine).getRank());
        assertEquals(9, HandEvaluator.evaluate(plainNine).getPoints());
    }

    @Test
    void testSpecialThreeCardHands() {
        Hand threeOfAKind = createHand(
                new Card(Suit.SPADE, Rank.KING),
                new Card(Suit.HEART, Rank.KING),
                new Card(Suit.CLUB, Rank.KING)
        );
        Hand straightFlush = createHand(
                new Card(Suit.HEART, Rank.FOUR),
                new Card(Suit.HEART, Rank.SIX),
                new Card(Suit.HEART, Rank.FIVE)
        );
        Hand straightQKA = createHand(
                new Card(Suit.SPADE, Rank.QUEEN),
                new Card(Suit.DIAMOND, Rank.ACE),
                new Card(Suit.CLUB, Rank.KING)
        );
        Hand threeYellow = createHand(
                new Card(Suit.SPADE, Rank.JACK),
                new Card(Suit.HEART, Rank.JACK),
                new Card(Suit.CLUB, Rank.KING)
        );

        assertEquals(HandRank.THREE_OF_A_KIND, HandEvaluator.evaluate(threeOfAKind).getRank());
        assertEquals(HandRank.STRAIGHT_FLUSH, HandEvaluator.evaluate(straightFlush).getRank());
        assertEquals(HandRank.STRAIGHT, HandEvaluator.evaluate(straightQKA).getRank());
        assertEquals(HandRank.THREE_YELLOW, HandEvaluator.evaluate(threeYellow).getRank());
    }

    @Test
    void testInvalidCardCountThrowsException() {
        Hand oneCard = createHand(new Card(Suit.SPADE, Rank.ACE));
        assertThrows(IllegalArgumentException.class, () -> HandEvaluator.evaluate(oneCard));
    }
}
