package logic;

import model.Card;
import model.Rank;
import model.Suit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        engine = new GameEngine("Player1");
    }

    private void startGuaranteedNonPokRound(int humanBalance, int botBalance) {
        do {
            engine.getHumanPlayer().adjustBalance(humanBalance - engine.getHumanPlayer().getBalance());
            engine.getBotPlayer().adjustBalance(botBalance - engine.getBotPlayer().getBalance());
            engine.startNewRound();
        } while (!engine.isRoundActive());
    }

    @Test
    void testInitialStateAndStartNewRound() {
        assertEquals(1000, engine.getHumanPlayer().getBalance());
        assertEquals(1000, engine.getBotPlayer().getBalance());
        assertFalse(engine.isRoundActive());

        engine.startNewRound();

        assertEquals(1, engine.getRoundNumber());
        assertEquals(100, engine.getCurrentBet());
        assertEquals(2, engine.getHumanPlayer().getHand().getCardCount());
        assertEquals(2, engine.getBotPlayer().getHand().getCardCount());
    }

    @Test
    void testPlayerSurrenderDeductsHalfBet() {
        startGuaranteedNonPokRound(1000, 1000);

        assertTrue(engine.canHumanSurrender());
        engine.processHumanAction(GameEngine.TurnAction.SURRENDER);

        assertFalse(engine.isRoundActive());
        assertEquals(GameEngine.RoundOutcome.PLAYER_SURRENDER, engine.getLastOutcome());
        assertEquals(950, engine.getHumanPlayer().getBalance());
        assertEquals(1050, engine.getBotPlayer().getBalance());
    }

    @Test
    void testMinBetFiftyDisablesSurrender() {
        startGuaranteedNonPokRound(50, 1000);

        assertEquals(50, engine.getCurrentBet());
        assertFalse(engine.canHumanSurrender());
        assertThrows(IllegalStateException.class,
                () -> engine.processHumanAction(GameEngine.TurnAction.SURRENDER));
    }

    @Test
    void testHitAndStayResolvesRound() {
        startGuaranteedNonPokRound(1000, 1000);

        engine.processHumanAction(GameEngine.TurnAction.HIT);

        assertEquals(3, engine.getHumanPlayer().getHand().getCardCount());
        assertFalse(engine.isRoundActive());
        assertNotNull(engine.getLastOutcome());
        assertFalse(engine.getLastSummary().isEmpty());
    }

    @Test
    void testShowdownAndGameOver() {
        startGuaranteedNonPokRound(100, 1000);

        engine.getHumanPlayer().prepareForNewRound();
        engine.getHumanPlayer().getHand().addCard(new Card(Suit.SPADE, Rank.FOUR));
        engine.getHumanPlayer().getHand().addCard(new Card(Suit.HEART, Rank.THREE));
        engine.getHumanPlayer().getHand().addCard(new Card(Suit.CLUB, Rank.TWO));

        engine.getBotPlayer().prepareForNewRound();
        engine.getBotPlayer().getHand().addCard(new Card(Suit.SPADE, Rank.ACE));
        engine.getBotPlayer().getHand().addCard(new Card(Suit.HEART, Rank.ACE));

        engine.resolveShowdown();
        assertEquals(GameEngine.RoundOutcome.PLAYER_WIN, engine.getLastOutcome());
        assertEquals(200, engine.getHumanPlayer().getBalance());
        assertFalse(engine.isGameOver());

        engine.getBotPlayer().adjustBalance(-engine.getBotPlayer().getBalance());
        assertTrue(engine.isGameOver());
        assertEquals("Player1", engine.getFinalWinnerName());
    }
}
