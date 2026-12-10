
package logic;

import model.BotPlayer;
import model.Deck;
import model.HumanPlayer;
import model.Player;

public class GameEngine {
    public enum TurnAction {
        HIT,
        STAY,
        SURRENDER
    }

    public enum RoundOutcome {
        PLAYER_WIN,
        BOT_WIN,
        TIE,
        PLAYER_SURRENDER,
        BOT_SURRENDER
    }

    public static final int INITIAL_BALANCE = 1000;
    public static final int STANDARD_BET = 100;
    public static final int MIN_BET = 50;

    private final HumanPlayer humanPlayer;
    private final BotPlayer botPlayer;
    private final Deck deck;

    private int currentBet;
    private int roundNumber;
    private boolean roundActive;

    private RoundOutcome lastOutcome;
    private String lastSummary;

    public GameEngine(String playerName) {
        this.humanPlayer = new HumanPlayer(playerName, INITIAL_BALANCE);
        this.botPlayer = new BotPlayer("Bot", INITIAL_BALANCE);
        this.deck = new Deck();
        this.roundNumber = 0;
        this.roundActive = false;
    }

    public void startNewRound() {
        if (isGameOver()) {
            throw new IllegalStateException("เกมจบลงแล้ว ไม่สามารถเริ่มรอบใหม่ได้");
        }

        roundNumber++;
        roundActive = true;
        lastOutcome = null;
        lastSummary = "";

        // รีเซ็ตไพ่และสถานะ surrendered / turnFinished ของทั้งสองฝ่าย
        humanPlayer.prepareForNewRound();
        botPlayer.prepareForNewRound();

        // รีเซ็ตและสับสำรับไพ่ใหม่ (ใน deck.reset() มีเรียก shuffle() ให้แล้ว)
        deck.reset();

        // คำนวณยอดเดิมพันของรอบนี้ (ปกติ 100 แต่ถ้าฝ่ายใดฝ่ายหนึ่งเหลือ 50 จะลง 50)
        int maxPossibleBet = Math.min(humanPlayer.getBalance(), botPlayer.getBalance());
        currentBet = (maxPossibleBet == MIN_BET) ? MIN_BET : STANDARD_BET;
        botPlayer.setCurrentBet(currentBet);

        // แจกไพ่เริ่มต้นคนละ 2 ใบ (สลับกันแจกทีละใบ)
        humanPlayer.getHand().addCard(deck.draw());
        botPlayer.getHand().addCard(deck.draw());
        humanPlayer.getHand().addCard(deck.draw());
        botPlayer.getHand().addCard(deck.draw());

        // เช็กป๊อก 8 / ป๊อก 9 ทันทีหลังแจกครบ 2 ใบ
        HandResult humanResult = HandEvaluator.evaluate(humanPlayer.getHand());
        HandResult botResult = HandEvaluator.evaluate(botPlayer.getHand());

        if (humanResult.isPok() || botResult.isPok()) {
            resolveShowdown();
        }
    }

    public void processHumanAction(TurnAction action) {
        if (!roundActive) {
            throw new IllegalStateException("ไม่อยู่ในระหว่างรอบการเล่น");
        }

        switch (action) {
            case SURRENDER -> {
                if (!canHumanSurrender()) {
                    throw new IllegalStateException("ไม่สามารถยอมแพ้ได้เมื่อเดิมพัน 50 หรือจั่วไพ่ไปแล้ว");
                }
                humanPlayer.surrender();

                int penalty = currentBet / 2;
                humanPlayer.adjustBalance(-penalty);
                botPlayer.adjustBalance(penalty);

                roundActive = false;
                lastOutcome = RoundOutcome.PLAYER_SURRENDER;
                lastSummary = humanPlayer.getName() + " ยอมแพ้! เสียเงินครึ่งหนึ่ง (-" + penalty + ")";
            }
            case HIT -> {
                if (humanPlayer.getHand().getCardCount() < 3) {
                    humanPlayer.hit(deck.draw());
                }
                processBotTurnAndFinish();
            }
            case STAY -> {
                humanPlayer.stay();
                processBotTurnAndFinish();
            }
        }
    }

    private void processBotTurnAndFinish() {
        botPlayer.setCurrentBet(currentBet);
        botPlayer.takeTurn(deck); // บอทตัดสินใจและเรียก hit(deck.draw()), stay() หรือ surrender() เอง

        if (botPlayer.isSurrendered()) {
            int penalty = currentBet / 2;
            botPlayer.adjustBalance(-penalty);
            humanPlayer.adjustBalance(penalty);

            roundActive = false;
            lastOutcome = RoundOutcome.BOT_SURRENDER;
            lastSummary = botPlayer.getName() + " ยอมแพ้! คุณได้รับเงินครึ่งหนึ่ง (+" + penalty + ")";
            return;
        }

        resolveShowdown();
    }

    public void resolveShowdown() {
        HandResult humanResult = HandEvaluator.evaluate(humanPlayer.getHand());
        HandResult botResult = HandEvaluator.evaluate(botPlayer.getHand());

        int comparison = humanResult.compareTo(botResult);

        if (comparison > 0) {
            humanPlayer.adjustBalance(currentBet);
            botPlayer.adjustBalance(-currentBet);
            lastOutcome = RoundOutcome.PLAYER_WIN;
            lastSummary = "คุณชนะ! (" + humanResult + " ชนะ " + botResult + ") ได้รับ +" + currentBet;
        } else if (comparison < 0) {
            humanPlayer.adjustBalance(-currentBet);
            botPlayer.adjustBalance(currentBet);
            lastOutcome = RoundOutcome.BOT_WIN;
            lastSummary = "คุณแพ้! (" + humanResult + " แพ้ " + botResult + ") เสีย -" + currentBet;
        } else {
            lastOutcome = RoundOutcome.TIE;
            lastSummary = "เสมอกัน! (" + humanResult + " เท่ากับ " + botResult + ") คืนเงินเดิมพัน";
        }

        roundActive = false;
    }

    public boolean canHumanSurrender() {
        return roundActive && humanPlayer.canSurrender(currentBet);
    }

    public boolean isGameOver() {
        return humanPlayer.isOutOfMoney() || botPlayer.isOutOfMoney();
    }

    public String getFinalWinnerName() {
        if (!isGameOver()) {
            return null;
        }
        return !humanPlayer.isOutOfMoney() ? humanPlayer.getName() : botPlayer.getName();
    }

    // --- Getters ---

    public HumanPlayer getHumanPlayer() {
        return humanPlayer;
    }

    public BotPlayer getBotPlayer() {
        return botPlayer;
    }

    public int getCurrentBet() {
        return currentBet;
    }

    public int getRoundNumber() {
        return roundNumber;
    }

    public boolean isRoundActive() {
        return roundActive;
    }

    public RoundOutcome getLastOutcome() {
        return lastOutcome;
    }

    public String getLastSummary() {
        return lastSummary;
    }
}