module com.mumu17.numlock {
    requires javafx.controls;
    requires javafx.fxml;

    requires com.almasb.fxgl.all;
    requires javafx.graphics;
    requires java.desktop;
    requires annotations;
    requires com.almasb.fxgl.entity;
    requires com.almasb.fxgl.scene;
    requires javafx.base;
    requires com.almasb.fxgl.core;
    requires com.fasterxml.jackson.databind;
    requires javafx.media;

    opens com.mumu17.numlock to javafx.fxml;
    exports com.mumu17.numlock;
}