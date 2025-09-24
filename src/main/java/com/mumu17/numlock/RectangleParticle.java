package com.mumu17.numlock;

import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.effect.Shadow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class RectangleParticle extends Rectangle {

    public RectangleParticle(double width, double height, Color color) {
        super(width, height);
        setFill(Color.TRANSPARENT);
        setStroke(color);
        setStrokeWidth(3.0D);
        setX(FXGL.random(0,FXGL.getAppWidth()));
        setY(FXGL.random(0,FXGL.getAppHeight()));
        setRotate(FXGL.random(0,360));
        setArcWidth(10.0D);
        setArcHeight(10.0D);
        setEffect(new Shadow(0.4, color));
    }
}
