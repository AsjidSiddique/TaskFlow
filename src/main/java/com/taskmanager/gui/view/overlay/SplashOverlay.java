package com.taskmanager.gui.view.overlay;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.view.component.LogoNode;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Start screen: the logo pops in, the name appears letter by letter and a bar fills.
 *
 * @author Asjid Siddique (30-C)
 */
public class SplashOverlay extends StackPane {

    /**
     * Creates the splash screen.
     *
     * @param onFinished action that runs after the splash has faded out
     */
    public SplashOverlay(Runnable onFinished) {
        getStyleClass().add("splash");

        LogoNode logo = new LogoNode(96);
        HBox name = new HBox(1);
        name.setAlignment(Pos.CENTER);
        String text = "TaskFlow";
        for (int i = 0; i < text.length(); i++) {
            Label letter = new Label(String.valueOf(text.charAt(i)));
            letter.getStyleClass().add("splash-title");
            name.getChildren().add(letter);
            Animations.riseIn(letter, 22, 420, 500 + i * 55L);
        }
        Label subtitle = new Label("Task Management System - ( Asjid Siddique 30-C )");
        subtitle.getStyleClass().add("splash-subtitle");

        Rectangle track = new Rectangle(220, 4);
        track.setArcWidth(4);
        track.setArcHeight(4);
        track.getStyleClass().add("splash-track");
        Rectangle fill = new Rectangle(0, 4);
        fill.setArcWidth(4);
        fill.setArcHeight(4);
        fill.getStyleClass().add("splash-fill");
        StackPane bar = new StackPane(track, fill);
        bar.setMaxSize(220, 4);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);

        VBox box = new VBox(18, logo, name, subtitle, bar);
        box.setAlignment(Pos.CENTER);
        VBox.setMargin(bar, new javafx.geometry.Insets(26, 0, 0, 0));
        getChildren().add(box);

        Animations.popIn(logo, 600);
        logo.playDrawCheck(350);
        Animations.fadeIn(subtitle, 500, 1000);
        Animations.fadeIn(bar, 300, 900);
        Timeline load = new Timeline(new KeyFrame(Duration.millis(1100),
                new KeyValue(fill.widthProperty(), 220, Animations.EASE_IN_OUT)));
        load.setDelay(Duration.millis(900));
        load.play();

        PauseTransition hold = new PauseTransition(Duration.millis(2200));
        hold.setOnFinished(e -> {
            Timeline out = new Timeline(new KeyFrame(Duration.millis(520),
                    new KeyValue(opacityProperty(), 0, Animations.EASE_OUT),
                    new KeyValue(box.scaleXProperty(), 1.08, Animations.EASE_OUT),
                    new KeyValue(box.scaleYProperty(), 1.08, Animations.EASE_OUT)));
            out.setOnFinished(ev -> onFinished.run());
            out.play();
        });
        new SequentialTransition(hold).play();
    }
}
