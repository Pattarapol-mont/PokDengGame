package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import logic.HandEvaluator;
import logic.HandResult;
import model.Card;
import model.Player;

import java.util.List;

public class PlayerZonePane extends VBox {

    private final Player player;
    private final boolean isBot;

    private final Label nameLabel;
    private final Label balanceLabel;
    private final Label handStatusLabel;
    private final HBox cardsContainer;

    private int lastCardCount = 0;
    private boolean wasRevealed = false;

    public PlayerZonePane(Player player, boolean isBot) {
        this.player = player;
        this.isBot = isBot;

        setSpacing(6);
        setPadding(new Insets(6, 20, 6, 20));
        setAlignment(Pos.CENTER);

        nameLabel = new Label(player.getName());
        nameLabel.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #f8fafc;"
        );

        balanceLabel = new Label();
        balanceLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #fde047;" +
                        "-fx-background-color: rgba(0, 0, 0, 0.35);" +
                        "-fx-padding: 3 12 3 12;" +
                        "-fx-background-radius: 15;"
        );

        HBox headerBox = new HBox(14, nameLabel, balanceLabel);
        headerBox.setAlignment(Pos.CENTER);

        cardsContainer = new HBox(14);
        cardsContainer.setAlignment(Pos.CENTER);
        cardsContainer.setMinHeight(CardView.CARD_HEIGHT + 4);

        handStatusLabel = new Label("รอเริ่มรอบ");
        handStatusLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-background-color: rgba(15, 23, 42, 0.55);" +
                        "-fx-padding: 4 14 4 14;" +
                        "-fx-background-radius: 12;"
        );

        if (isBot) {
            getChildren().addAll(headerBox, cardsContainer, handStatusLabel);
        } else {
            getChildren().addAll(handStatusLabel, cardsContainer, headerBox);
        }

        refresh(false);
    }

    public void resetForNewRound() {
        cardsContainer.getChildren().clear();
        lastCardCount = 0;
        wasRevealed = false;
    }

    public void refresh(boolean revealCards) {
        balanceLabel.setText(String.format("เงินคงเหลือ: %,d บาท", player.getBalance()));

        List<Card> cards = player.getHand().getCards();
        int currentCount = cards.size();

        boolean isNewRound = (currentCount < lastCardCount)
                || (currentCount == 0)
                || (wasRevealed && !revealCards);

        if (isNewRound) {
            resetForNewRound();
        }

        for (int i = lastCardCount; i < currentCount; i++) {
            Card card = cards.get(i);
            boolean showFace = !isBot || revealCards;

            CardView cardView = new CardView(card, showFace);
            cardsContainer.getChildren().add(cardView);

            Duration dealDelay = Duration.millis((i - lastCardCount) * 140);
            cardView.playDealAnimation(dealDelay);

            if (isBot && revealCards) {
                cardView.setFaceUp(false);
                cardView.playFlipAnimation(dealDelay.add(Duration.millis(260)));
            }
        }

        if (isBot && revealCards && !wasRevealed) {
            int idx = 0;
            for (Node node : cardsContainer.getChildren()) {
                if (node instanceof CardView cv && !cv.isFaceUp()) {
                    cv.playFlipAnimation(Duration.millis(idx * 160));
                    idx++;
                }
            }
        }

        lastCardCount = currentCount;
        wasRevealed = revealCards;

        updateHandStatusText(cards, revealCards);
    }

    private void updateHandStatusText(List<Card> cards, boolean revealCards) {
        if (cards.isEmpty()) {
            handStatusLabel.setText("ยังไม่มีไพ่ในมือ");
            return;
        }

        if (player.isSurrendered()) {
            handStatusLabel.setText("หมอบ / ยอมแพ้ (Surrender)");
            return;
        }

        if (isBot && !revealCards) {
            handStatusLabel.setText("ไพ่ในมือ " + cards.size() + " ใบ (ซ่อนแต้ม)");
            return;
        }

        HandResult result = HandEvaluator.evaluate(player.getHand());
        handStatusLabel.setText(formatHandResult(result));
    }

    private String formatHandResult(HandResult result) {
        return switch (result.getRank()) {
            case POK_NINE, POK_EIGHT -> result.getRank().getDisplayName() + "!";
            case THREE_YELLOW -> result.getRank().getDisplayName();
            case NORMAL -> result.getPoints() + " แต้ม";
            default -> result.getRank().getDisplayName() + " (" + result.getPoints() + " แต้ม)";
        };
    }
}