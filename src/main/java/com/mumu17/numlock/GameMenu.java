package com.mumu17.numlock;

import com.almasb.fxgl.app.scene.FXGLMenu;
import com.almasb.fxgl.app.scene.MenuType;
import com.almasb.fxgl.dsl.FXGLForKtKt;
import javafx.animation.FadeTransition;
import javafx.scene.Node;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.util.Objects;

import static com.almasb.fxgl.dsl.FXGL.random;
import static com.mumu17.numlock.Util.*;
import static com.mumu17.numlock.Vars.*;

public class GameMenu extends FXGLMenu {
    public GameMenu(MenuType type) {
        super(type);
        Node bg = createBackground(UI_COLORS.get(1));
        getContentRoot().getChildren().add(bg);
        ImageView logo = null;
        try {
            logo = new ImageView(FXGLForKtKt.getAssetLoader().loadImage(Objects.requireNonNull(Application.class.getResource("assets/textures/logo.png")).toURI().toURL()));
        } catch (URISyntaxException | MalformedURLException e) {
            throw new RuntimeException(e);
        }
        logo.setX(getAppWidth()/2.0D - MENU_LOGO_IMAGE_WIDTH/2);
        logo.setY(getAppHeight()/3.0D - MENU_LOGO_IMAGE_HEIGHT/2);
        logo.setFitWidth(MENU_LOGO_IMAGE_WIDTH);
        logo.setFitHeight(MENU_LOGO_IMAGE_HEIGHT);


        getContentRoot().getChildren().addAll(
                logo,
                createButton("Play", getAppWidth()/2.0D-MENU_BUTTON_WIDTH/2, getAppHeight()/2.0D+MENU_BUTTON_OFFSET_Y, MENU_BUTTON_WIDTH, MENU_BUTTON_HEIGHT, MENU_BUTTON_FONT_SIZE, () -> {
                    playSound(Sounds.BUTTON_CLICK);
                    Node fg = createBackground(Color.BLACK);
                    getContentRoot().getChildren().add(fg);
                    FadeTransition ft = new FadeTransition(Duration.seconds(1.5), fg);
                    ft.setFromValue(0);
                    ft.setToValue(1);
                    ft.setOnFinished(e -> {
                        fg.setOpacity(1.0);
                        SCREEN_ID = 1;
                        this.fireNewGame();
                        getContentRoot().getChildren().remove(fg);
                        fadeIn();
                    });
                    ft.play();
                }),
                createButton("Exit", getAppWidth()/2.0D-MENU_BUTTON_WIDTH/2, getAppHeight()/2.0D+MENU_BUTTON_OFFSET_Y+MENU_BUTTON_HEIGHT+20.0D, MENU_BUTTON_WIDTH, MENU_BUTTON_HEIGHT, MENU_BUTTON_FONT_SIZE, () -> {
                    playSound(Sounds.BUTTON_CLICK);
                    fireExit();
                }));

        Node fg = createBackground(Color.BLACK);
        getContentRoot().getChildren().add(fg);
        FadeTransition ft = new FadeTransition(Duration.seconds(1.5), fg);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> {
            getContentRoot().getChildren().remove(fg);
        });
        ft.play();
    }
}
