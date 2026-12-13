package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import logic.GameEngine;

public class GameView extends BorderPane {

    private final String playerName;
    private GameEngine engine;

    private Label roundLabel;
    private Label betLabel;
    private Label bannerLabel;

    private PlayerZonePane botZone;
    private PlayerZonePane humanZone;

    private Button hitButton;
    private Button stayButton;
    private Button surrenderButton;
    private Button nextRoundButton;
    private Button newGameButton;

    public GameView(String playerName) {
        this.playerName = playerName;

        setStyle(
                "-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #166534, #064e3b);"
        );

        initGame();
    }

    private void initGame() {
        engine = new GameEngine(playerName);

        roundLabel = new Label("รอบที่: 1");
        roundLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");

        betLabel = new Label("เดิมพัน : 100 บาท");
        betLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #fef08a;" +
                        "-fx-background-color: rgba(0, 0, 0, 0.4);" +
                        "-fx-padding: 5 16 5 16;" +
                        "-fx-background-radius: 20;"
        );

        HBox topStatusBar = new HBox(24, roundLabel, betLabel);
        topStatusBar.setAlignment(Pos.CENTER);
        topStatusBar.setPadding(new Insets(14, 20, 4, 20));

        botZone = new PlayerZonePane(engine.getBotPlayer(), true);

        VBox topSection = new VBox(4, topStatusBar, botZone);
        topSection.setAlignment(Pos.CENTER);
        setTop(topSection);

        CardView deckVisual = new CardView(null, false);
        Label deckCaption = new Label("สำรับไพ่");
        deckCaption.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");
        VBox deckBox = new VBox(6, deckVisual, deckCaption);
        deckBox.setAlignment(Pos.CENTER);

        bannerLabel = new Label("ยินดีต้อนรับสู่เกมป๊อกเด้ง!");
        bannerLabel.setWrapText(true);
        bannerLabel.setMaxWidth(480);
        bannerLabel.setAlignment(Pos.CENTER);
        setBannerStyle("#1e293b", "#f8fafc");

        HBox centerTable = new HBox(36, deckBox, bannerLabel);
        centerTable.setAlignment(Pos.CENTER);
        centerTable.setPadding(new Insets(10, 20, 10, 20));
        setCenter(centerTable);

        humanZone = new PlayerZonePane(engine.getHumanPlayer(), false);

        hitButton = createActionButton("จั่วไพ่ (HIT)", "#2563eb");
        stayButton = createActionButton("อยู่ (STAY)", "#16a34a");
        surrenderButton = createActionButton("ยอมแพ้ (SURRENDER)", "#dc2626");
        nextRoundButton = createActionButton("เริ่มตาถัดไป", "#d97706");
        newGameButton = createActionButton("เริ่มเกมใหม่ (1,000 บาท)", "#7c3aed");

        setupButtonHandlers();

        HBox buttonBar = new HBox(14, hitButton, stayButton, surrenderButton, nextRoundButton, newGameButton);
        buttonBar.setAlignment(Pos.CENTER);
        buttonBar.setPadding(new Insets(10, 20, 22, 20));

        VBox bottomSection = new VBox(6, humanZone, buttonBar);
        bottomSection.setAlignment(Pos.CENTER);
        setBottom(bottomSection);

        startNextRound();
    }

    private void setupButtonHandlers() {
        hitButton.setOnAction(e -> {
            engine.processHumanAction(GameEngine.TurnAction.HIT);
            refreshUI();
        });

        stayButton.setOnAction(e -> {
            engine.processHumanAction(GameEngine.TurnAction.STAY);
            refreshUI();
        });

        surrenderButton.setOnAction(e -> {
            engine.processHumanAction(GameEngine.TurnAction.SURRENDER);
            refreshUI();
        });

        nextRoundButton.setOnAction(e -> startNextRound());

        newGameButton.setOnAction(e -> initGame());
    }

    private void startNextRound() {
        if (!engine.isGameOver()) {
            botZone.resetForNewRound();
            humanZone.resetForNewRound();
            engine.startNewRound();
            refreshUI();
        }
    }

    private void refreshUI() {
        boolean active = engine.isRoundActive();
        boolean gameOver = engine.isGameOver();

        roundLabel.setText("รอบที่: " + engine.getRoundNumber());
        betLabel.setText("เดิมพัน : " + engine.getCurrentBet() + " บาท");

        boolean revealBotCards = !active;
        botZone.refresh(revealBotCards);
        humanZone.refresh(true);

        if (active) {
            String hint = engine.canHumanSurrender()
                    ? "เลือก จั่วไพ่ (HIT), อยู่ (STAY) หรือ ยอมแพ้ (เสียครึ่งหนึ่ง)"
                    : "เลือก จั่วไพ่ (HIT) หรือ อยู่ (STAY) (เดิมพัน 50 ห้ามยอมแพ้)";
            bannerLabel.setText("ตาของคุณ!\n" + hint);
            setBannerStyle("rgba(15, 23, 42, 0.75)", "#f8fafc");
        } else if (gameOver) {
            String winner = engine.getFinalWinnerName();
            bannerLabel.setText(engine.getLastSummary() + "\n\nจบเกม! ผู้ชนะคือ: " + winner);
            setBannerStyle("rgba(124, 58, 237, 0.9)", "#ffffff");
        } else {
            bannerLabel.setText(engine.getLastSummary());
            updateOutcomeBannerColor(engine.getLastOutcome());
        }

        hitButton.setDisable(!active);
        stayButton.setDisable(!active);
        surrenderButton.setDisable(!engine.canHumanSurrender());

        nextRoundButton.setVisible(!active && !gameOver);
        nextRoundButton.setManaged(!active && !gameOver);

        newGameButton.setVisible(gameOver);
        newGameButton.setManaged(gameOver);
    }

    private void updateOutcomeBannerColor(GameEngine.RoundOutcome outcome) {
        if (outcome == null) return;
        switch (outcome) {
            case PLAYER_WIN, BOT_SURRENDER -> setBannerStyle("rgba(22, 101, 52, 0.9)", "#dcfce7");
            case BOT_WIN, PLAYER_SURRENDER -> setBannerStyle("rgba(153, 27, 27, 0.9)", "#fee2e2");
            case TIE -> setBannerStyle("rgba(146, 64, 14, 0.9)", "#fef3c7");
        }
    }

    private void setBannerStyle(String bgColor, String textColor) {
        bannerLabel.setStyle(
                "-fx-font-size: 17px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + textColor + ";" +
                        "-fx-background-color: " + bgColor + ";" +
                        "-fx-padding: 16 24 16 24;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: rgba(255, 255, 255, 0.25);" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 14;"
        );
    }

    private Button createActionButton(String text, String hexColor) {
        Button btn = new Button(text);
        btn.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-color: " + hexColor + ";" +
                        "-fx-padding: 10 20 10 20;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );
        return btn;
    }
}