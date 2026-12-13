package model;
import org.junit.jupiter.api.Test;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
public class PlayerAndBotTest {
    @Test
    void testPlayerBalanceAndValidation() {
        assertThrows(IllegalArgumentException.class, () -> new HumanPlayer("Invalid", -100));

        Player human = new HumanPlayer("Worralop", 1000);
        assertEquals("Worralop", human.getName());
        assertEquals(1000, human.getBalance());
        assertFalse(human.isOutOfMoney());

        human.adjustBalance(-400);
        assertEquals(600, human.getBalance());

        human.adjustBalance(-1000);
        assertEquals(0, human.getBalance());
        assertTrue(human.isOutOfMoney());
    }

    @Test
    void testPlayerActionsAndRoundReset() {
        HumanPlayer human = new HumanPlayer("Player1", 1000);
        human.getHand().addCard(new Card(Suit.SPADE, Rank.TWO));
        human.getHand().addCard(new Card(Suit.HEART, Rank.THREE));

        assertTrue(human.canSurrender(100));
        // ถ้าเดิมพันเหลือ 50 -> ห้ามยอมแพ้
        assertFalse(human.canSurrender(50));

        human.hit(new Card(Suit.CLUB, Rank.FOUR));
        assertEquals(3, human.getHand().getCardCount());
        assertTrue(human.isTurnFinished());
        assertFalse(human.canSurrender(100));

        human.prepareForNewRound();
        assertEquals(0, human.getHand().getCardCount());
        assertFalse(human.isTurnFinished());
        assertFalse(human.isSurrendered());

        human.getHand().addCard(new Card(Suit.SPADE, Rank.ACE));
        human.getHand().addCard(new Card(Suit.DIAMOND, Rank.ACE));
        human.surrender();
        assertTrue(human.isSurrendered());
        assertTrue(human.isTurnFinished());
    }

    @Test
    void testBotTakeTurnLowPointsSurrenderOrHit() {
        Deck deck = new Deck();

        BotPlayer botSurrender = new BotPlayer("Bot1", 1000, new Random() {
            @Override
            public int nextInt(int bound) {
                return 10;
            }
        });
        botSurrender.setCurrentBet(100);
        botSurrender.getHand().addCard(new Card(Suit.SPADE, Rank.ACE));
        botSurrender.getHand().addCard(new Card(Suit.HEART, Rank.ACE));

        botSurrender.takeTurn(deck);
        assertTrue(botSurrender.isSurrendered());
        assertTrue(botSurrender.isTurnFinished());
        assertEquals(2, botSurrender.getHand().getCardCount());

        BotPlayer botMustHit = new BotPlayer("Bot2", 50, new Random() {
            @Override
            public int nextInt(int bound) {
                return 10;
            }
        });
        botMustHit.setCurrentBet(50);
        botMustHit.getHand().addCard(new Card(Suit.SPADE, Rank.ACE));
        botMustHit.getHand().addCard(new Card(Suit.CLUB, Rank.ACE));

        botMustHit.takeTurn(deck);
        assertFalse(botMustHit.isSurrendered());
        assertTrue(botMustHit.isTurnFinished());
        assertEquals(3, botMustHit.getHand().getCardCount());
    }

    @Test
    void testBotTakeTurnHighPointsStay() {
        Deck deck = new Deck();
        BotPlayer botStay = new BotPlayer("Bot3", 1000, new Random() {
            @Override
            public int nextInt(int bound) {
                return 50;
            }
        });
        botStay.getHand().addCard(new Card(Suit.SPADE, Rank.FOUR));
        botStay.getHand().addCard(new Card(Suit.HEART, Rank.THREE));
        botStay.takeTurn(deck);
        assertFalse(botStay.isSurrendered());
        assertTrue(botStay.isTurnFinished());
        assertEquals(2, botStay.getHand().getCardCount());
    }
}
