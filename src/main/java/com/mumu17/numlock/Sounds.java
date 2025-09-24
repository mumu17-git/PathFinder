package com.mumu17.numlock;

public enum Sounds {
    BLOCK_CONNECT("block_connect_success", 8),
    IS_TARGET("target_success", 2),
    IS_NOT_TARGET("is_not_target", 2),
    BUTTON_CLICK("button_click", 10),
    STAGE_SELECT("stage_select", 1),
    STAGE_CLEAR("stage_clear", 1);

    final String fileName;
    final double number;

    Sounds(String f, double n) {
        this.fileName = f + ".mp3";
        this.number = n;
    }

    public String getFileName() {
        return fileName;
    }

    public double getNumber() {
        return number;
    }
}
