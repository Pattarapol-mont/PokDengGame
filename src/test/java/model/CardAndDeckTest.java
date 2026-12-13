package model;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
public class CardAndDeckTest {
    @Test
    void testCardPropertiesAndRankMethods() {
        Card aceSpade = new Card(Suit.SPADE, Rank.ACE);
        assertEquals(Suit.SPADE, aceSpade.getSuit());
        assertEquals(Rank.ACE, aceSpade.getRank());
        assertEquals(1, aceSpade.getPoint());
        assertEquals(1, aceSpade.getSequenceValue());
        assertFalse(aceSpade.getRank().isFaceCard());
        assertEquals("SPADE_ACE.jpg", aceSpade.getImageFileName());
        assertEquals("ACE of SPADE", aceSpade.toString());

        Card kingHeart = new Card(Suit.HEART, Rank.KING);
        assertEquals(0, kingHeart.getPoint());
        assertEquals(13, kingHeart.getSequenceValue());
        assertTrue(kingHeart.getRank().isFaceCard());
        assertEquals("HEART_KING.jpg", kingHeart.getImageFileName());

        Card tenDiamond = new Card(Suit.DIAMOND, Rank.TEN);
        assertEquals(0, tenDiamond.getPoint());
        assertEquals(10, tenDiamond.getSequenceValue());
        assertFalse(tenDiamond.getRank().isFaceCard());
    }

    @Test
    void testCardEquality() {
        Card c1 = new Card(Suit.CLUB, Rank.QUEEN);
        Card c2 = new Card(Suit.CLUB, Rank.QUEEN);
        Card c3 = new Card(Suit.DIAMOND, Rank.QUEEN);

        assertEquals(c1, c2);
        assertNotEquals(c1, c3);
        assertNotEquals(c1, null);
    }

    @Test
    void testDeckCreationDrawAndReset() {
        Deck deck = new Deck();
        assertEquals(52, deck.remainingCards());

        Set<Card> drawnCards = new HashSet<>();
        for (int i = 0; i < 52; i++) {
            Card drawn = deck.draw();
            assertNotNull(drawn);
            drawnCards.add(drawn);
        }

        assertEquals(52, drawnCards.size());
        assertEquals(0, deck.remainingCards());

        assertThrows(IllegalStateException.class, deck::draw);

        deck.reset();
        assertEquals(52, deck.remainingCards());
    }
}
