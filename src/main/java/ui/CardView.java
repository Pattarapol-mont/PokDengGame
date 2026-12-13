package ui;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import model.Card;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class CardView extends StackPane {

    public static final double CARD_WIDTH = 95;
    public static final double CARD_HEIGHT = 133;

    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>();

    private final Card card;
    private final ImageView imageView;
    private boolean faceUp;

    public CardView(Card card, boolean faceUp) {
        this.card = card;
        this.faceUp = faceUp;
        this.imageView = new ImageView();

        setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        setMinSize(CARD_WIDTH, CARD_HEIGHT);
        setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        setAlignment(Pos.CENTER);

        setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #cbd5e1;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setOffsetY(3);
        shadow.setColor(Color.rgb(0, 0, 0, 0.35));
        setEffect(shadow);

        getChildren().add(imageView);
        updateView();
    }

    public void setFaceUp(boolean faceUp) {
        if (this.faceUp != faceUp) {
            this.faceUp = faceUp;
            updateView();
        }
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public Card getCard() {
        return card;
    }


    public void playDealAnimation(Duration delay) {
        setOpacity(0);
        setTranslateY(-35);

        FadeTransition fade = new FadeTransition(Duration.millis(250), this);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(250), this);
        slide.setFromY(-35);
        slide.setToY(0);

        ParallelTransition dealAnim = new ParallelTransition(fade, slide);
        dealAnim.setDelay(delay);
        dealAnim.play();
    }


    public void playFlipAnimation(Duration delay) {
        if (faceUp || card == null) {
            return;
        }

        ScaleTransition shrink = new ScaleTransition(Duration.millis(150), this);
        shrink.setDelay(delay);
        shrink.setFromX(1.0);
        shrink.setToX(0.0);

        shrink.setOnFinished(e -> {
            setFaceUp(true);
            ScaleTransition expand = new ScaleTransition(Duration.millis(150), this);
            expand.setFromX(0.0);
            expand.setToX(1.0);
            expand.play();
        });

        shrink.play();
    }

    private void updateView() {
        if (faceUp && card != null) {
            Image frontImage = loadImage(card.getImageFileName());
            imageView.setImage(frontImage);
            imageView.setFitWidth(CARD_WIDTH - 4);
            imageView.setFitHeight(CARD_HEIGHT - 4);
            imageView.setPreserveRatio(true);
        } else {
            Image backImage = loadImage("BACK.jpg");
            imageView.setImage(backImage);
            imageView.setFitWidth(CARD_WIDTH - 12);
            imageView.setFitHeight(CARD_HEIGHT - 14);
            imageView.setPreserveRatio(false);
        }
    }

    public static Image loadImage(String fileName) {
        if (IMAGE_CACHE.containsKey(fileName)) {
            return IMAGE_CACHE.get(fileName);
        }

        Image img = tryLoadStream("/images/" + fileName);

        if (img == null && fileName.endsWith(".png")) {
            String jpgFallback = fileName.substring(0, fileName.length() - 4) + ".jpg";
            img = tryLoadStream("/images/" + jpgFallback);
        }

        if (img != null) {
            IMAGE_CACHE.put(fileName, img);
        }
        return img;
    }

    private static Image tryLoadStream(String resourcePath) {
        InputStream stream = CardView.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            return null;
        }
        return new Image(stream);
    }
}