package ui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application{
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        primaryStage.setTitle("Pok Deng 1v1 - ป๊อกเด้ง");
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(760);

        showStartMenu();
        primaryStage.show();
    }

    private void showStartMenu() {
        Label titleLabel = new Label("POK DENG 1v1");
        titleLabel.setStyle(
                "-fx-font-size: 42px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #fde047;"
        );

        Label subtitleLabel = new Label("เกมไพ่ป๊อกเด้ง • เงินเริ่มต้น 1,000 บาท");
        subtitleLabel.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-text-fill: #e2e8f0;"
        );

        TextField nameField = new TextField("Player 1");
        nameField.setPromptText("กรอกชื่อผู้เล่น...");
        nameField.setMaxWidth(280);
        nameField.setAlignment(Pos.CENTER);
        nameField.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-padding: 10 14 10 14;" +
                        "-fx-background-radius: 10;"
        );

        Button startButton = new Button("START GAME");
        startButton.setStyle(
                "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-color: #16a34a;" +
                        "-fx-padding: 12 28 12 28;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;"
        );

        startButton.setOnAction(e -> {
            String inputName = nameField.getText().trim();
            String finalName = inputName.isEmpty() ? "Player 1" : inputName;
            launchGameScreen(finalName);
        });

        nameField.setOnAction(e -> startButton.fire());

        VBox menuRoot = new VBox(20, titleLabel, subtitleLabel, nameField, startButton);
        menuRoot.setAlignment(Pos.CENTER);
        menuRoot.setPadding(new Insets(40));
        menuRoot.setStyle(
                "-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #166534, #064e3b);"
        );

        Scene menuScene = new Scene(menuRoot, 960, 720);
        primaryStage.setScene(menuScene);
    }

    private void launchGameScreen(String playerName) {
        GameView gameView = new GameView(playerName);
        Scene gameScene = new Scene(gameView, 960, 800);
        primaryStage.setScene(gameScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
