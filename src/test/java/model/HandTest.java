package model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
public class HandTest {
    private Hand hand;

    @BeforeEach
    void setUp() {
        hand = new Hand();
    }

    @Test
    void testCalculatePointsModuloTen() {
        hand.addCard(new Card(Suit.SPADE, Rank.KING));
        hand.addCard(new Card(Suit.HEART, Rank.TEN));
        assertEquals(0, hand.calculatePoints());

        hand.clear();
        hand.addCard(new Card(Suit.SPADE, Rank.SEVEN));
        hand.addCard(new Card(Suit.HEART, Rank.EIGHT));
        assertEquals(5, hand.calculatePoints());
    }

    @Test
    void testMaxThreeCardsLimitAndNullValidation() {
        hand.addCard(new Card(Suit.SPADE, Rank.ACE));
        hand.addCard(new Card(Suit.HEART, Rank.TWO));
        hand.addCard(new Card(Suit.CLUB, Rank.THREE));
        assertEquals(3, hand.getCardCount());

        assertThrows(IllegalStateException.class,
                () -> hand.addCard(new Card(Suit.DIAMOND, Rank.FOUR)));

        hand.clear();
        assertThrows(IllegalArgumentException.class, () -> hand.addCard(null));
    }

    @Test
    void testClearAndUnmodifiableCardsList() {
        Card card = new Card(Suit.SPADE, Rank.NINE);
        hand.addCard(card);
        assertEquals(1, hand.getCardCount());

        List<Card> cards = hand.getCards();
        assertEquals(1, cards.size());
        assertThrows(UnsupportedOperationException.class,
                () -> cards.add(new Card(Suit.HEART, Rank.ACE)));

        hand.clear();
        assertEquals(0, hand.getCardCount());
        assertEquals(0, hand.calculatePoints());
    }
}
