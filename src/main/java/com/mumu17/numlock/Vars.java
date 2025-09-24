package com.mumu17.numlock;

import com.almasb.fxgl.audio.Audio;
import com.almasb.fxgl.audio.AudioPlayer;
import com.almasb.fxgl.dsl.FXGL;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mumu17.numlock.Board.*;


public class Vars {

    public static List<Double> BLOCK_NUMBERS = new ArrayList<>(List.of(0.0));
    public static List<Double> CALC_TARGETS = new ArrayList<>(List.of(0.0));
    public static int TIMER_START = 0;
    public static int MOVE_LIMIT = 0;
    public static int STAGE_BLOCK_NUMBER_RULE = 0; // 0: Random, 1: Same as stage number, 2: Same as target number
    public static int TARGET_NUMBER_RULE = 0; // 0: Random, 1: Ordered
    public static int STAGE_COUNT = 0;
    public static int TARGET_CLEAR_COUNT = 0;
    public static int TARGET_NOW_COUNT = 0;
    public static int STAGE_CLEAR_COUNT_MIN = 0;
    public static int[] OPERATORS = new int[]{0, 3, 1, 2}; // Right, Down, Left, Up
    public static int SCREEN_ID = 0; // 0: Menu, 1: Map, 2: Game
    public static int GAME_STATUS = 0; // 0: Map, 1: Ready, 2: Playing, 3: GameOver, 4: StageClear

    public static final String BOARD = "board";
    public static final String BOARD_STATE = "boardState";
    public static final String STAGE_MAP = "stageMap";
    public static final String CURSOR_POS = "cursorPos";
    public static final String TIMESTAMP = "timestamp";
    public static final String LAST_TIMESTAMP = "lastTimestamp";

    public static final int BLOCK_SIZE_W = 76;
    public static final int BLOCK_SIZE_H = 76;
    public static final double BLOCK_MARGIN = 4.0D;
    public static final double BLOCK_ARC = 24.0D;

    public static final int BOARD_OFFSET_X = 180;
    public static final int BOARD_OFFSET_Y = 240;
    public static final int BOARD_SIZE_W = 11;
    public static final int BOARD_SIZE_H = 5;

    public static final int CALC_RESULT_X = 740;
    public static final int CALC_RESULT_Y = 100;
    public static final int CALC_RESULT_WIDTH = 320;
    public static final int CALC_RESULT_HEIGHT = 120;
    public static final double CALC_RESULT_ARC = 32.0D;
    public static final double CALC_RESULT_FONT_SIZE = 80.0D;
    public static final double CALC_RESULT_STROKE_WIDTH = 4.0D;

    public static final int CALC_TARGET_X = 180;
    public static final int CALC_TARGET_Y = 100;
    public static final int CALC_TARGET_WIDTH = 320;
    public static final int CALC_TARGET_HEIGHT = 120;
    public static final double CALC_TARGET_ARC = 32.0D;
    public static final double CALC_TARGET_FONT_SIZE = 80.0D;
    public static final double CALC_TARGET_STROKE_WIDTH = 4.0D;

    public static final int CALC_TARGET_HOLD_X = 350;
    public static final int CALC_TARGET_HOLD_Y = 30;
    public static final int CALC_TARGET_HOLD_WIDTH = 150;
    public static final int CALC_TARGET_HOLD_HEIGHT = 60;
    public static final double CALC_TARGET_HOLD_ARC = 32.0D;
    public static final double CALC_TARGET_HOLD_FONT_SIZE = 50.0D;
    public static final double CALC_TARGET_HOLD_STROKE_WIDTH = 4.0D;

    public static final int TARGET_CLEAR_COUNT_X = 740;
    public static final int TARGET_CLEAR_COUNT_Y = 30;
    public static final int TARGET_CLEAR_COUNT_WIDTH = 320;
    public static final int TARGET_CLEAR_COUNT_HEIGHT = 50;

    public static final int STAGE_CLEAR_UI_X = 0;
    public static final int STAGE_CLEAR_UI_Y = 240;
    public static final int STAGE_CLEAR_UI_WIDTH = FXGL.getAppWidth();
    public static final int STAGE_CLEAR_UI_HEIGHT = 160;
    public static final double STAGE_CLEAR_UI_STROKE_WIDTH = 4.0D;
    public static final double STAGE_CLEAR_UI_FONT_SIZE = 120.0D;
    public static final double STAGE_CLEAR_UI_ANIMATION_DURATION = 0.15D;

    public static final int OPERATOR_BACKGROUND_RECT_SIZE = 30;
    public static final double OPERATOR_BACKGROUND_RECT_ARC = 12.0D;

    public static final int TIMER_X = 560;
    public static final int TIMER_Y = 100;
    public static final int TIMER_WIDTH = 120;
    public static final int TIMER_HEIGHT = 120;
    public static final double TIMER_FONT_SIZE = 50.0D;
    public static final double TIMER_STROKE_WIDTH = 6.0D;

    public static final double MENU_BUTTON_WIDTH = 120.0D;
    public static final double MENU_BUTTON_HEIGHT = 60.0D;
    public static final double MENU_BUTTON_OFFSET_Y = 100.0D;
    public static final double MENU_BUTTON_FONT_SIZE = 20.0D;

    public static final double MENU_LOGO_IMAGE_WIDTH = 1024.0D;
    public static final double MENU_LOGO_IMAGE_HEIGHT = 1024.0D;

    public static final double DROPPED_BLOCK_ANIMATION_DURATION = 0.35D; // seconds

    public static final int MAP_OFFSET_X = 50;
    public static final int MAP_OFFSET_Y = 80;
    public static final int MAP_BLOCK_SIZE_W = 120;
    public static final int MAP_BLOCK_SIZE_H = 120;
    public static final int MAP_BLOCK_MARGIN = 20;
    public static final int MAP_SIZE_W = 4;
    public static final int MAP_SIZE_H = 4;
    public static final double MAP_BLOCK_ARC = 12.0D;
    public static final double MAP_BLOCK_STROKE_WIDTH = 4.0D;
    public static final double MAP_BLOCK_FONT_SIZE = 24.0D;

    public static final int STAGE_INFO_OFFSET_X = 720;
    public static final int STAGE_INFO_OFFSET_Y = 50;
    public static final int STAGE_INFO_WIDTH = 500;
    public static final int STAGE_INFO_HEIGHT = 500;
    public static final double STAGE_INFO_ARC = 4.0D;
    public static final double STAGE_INFO_STROKE_WIDTH = 4.0D;
    public static final double STAGE_INFO_FONT_SIZE = 20.0D;

    public static final double STAGE_START_BUTTON_WIDTH = 120.0D;
    public static final double STAGE_START_BUTTON_HEIGHT = 50.0D;
    public static final double STAGE_START_BUTTON_OFFSET_X = 910.0D;
    public static final double STAGE_START_BUTTON_OFFSET_Y = 610.0D;
    public static final double STAGE_START_BUTTON_FONT_SIZE = 20.0D;

    public static Map<Sounds, Media> GAME_SOUNDS = new HashMap<>(Map.of());
    public static Map<Sounds, Boolean> GAME_SOUNDS_PLAYING = new HashMap<>(Map.of());

    // 0: MAIN, 1: BASE, 3: HIGHLIGHT
    public static final Map<Integer, Color> UI_COLORS = Map.of(
            0, Color.web("#191970"),
            1, Color.web("#add8e6"),
            2, Color.web("#ffd700")
    );

    public static final Map<Integer, String> OPERATOR_SYMBOLS = Map.of(
            0, "+",
            1, "－",
            2, "×",
            3, "÷",
            4, "^",
            5, "%"
    );

    public static final Font FONT;

    static {
        try {
            URL url = Application.class.getResource("fonts/HackGen-Regular.ttf");
            if (url == null)
                throw new IOException("Font resource not found");
            InputStream stream = url.openStream();
            FONT = Font.loadFont(stream, 40.0F);
            stream.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void setField(Status instance, Enum<?> e, Object val, int i, int j) {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            Object tmp = setField(instance, e, val);
            boardState[i][j] = (Status) tmp;
            setBoardState(boardState);
        }
    }

    public static Object setField(Status instance, Enum<?> e, Object val) {
        Class<?> cls = instance.getClass();
        try {
            Class<?> type = cls.getField(e.name()).getType();
            if (type.equals(int.class)) {
                cls.getField(e.name()).setInt(instance, (Integer) val);
            } else if (type.equals(long.class)) {
                cls.getField(e.name()).setLong(instance, (Long) val);
            } else if (type.equals(String.class)) {
                cls.getField(e.name()).set(instance, val.toString());
            } else if (type.equals(boolean.class)) {
                cls.getField(e.name()).setBoolean(instance, (Boolean) val);
            } else if (type.equals(float.class)) {
                cls.getField(e.name()).setFloat(instance, (Float) val);
            } else if (type.equals(double.class)) {
                cls.getField(e.name()).setDouble(instance, (Double) val);
            } else {
                cls.getField(e.name()).set(instance, val);
            }
            return instance;
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new RuntimeException(ex);
        }
    }

    public static Object getField(Status instance, Enum<?> e) {
        Class<?> cls = instance.getClass();
        try {
            Class<?> type = cls.getField(e.name()).getType();
            if (type.equals(int.class)) {
                return cls.getField(e.name()).getInt(instance);
            } else if (type.equals(long.class)) {
                return cls.getField(e.name()).getLong(instance);
            } else if (type.equals(String.class)) {
                return cls.getField(e.name()).get(instance).toString();
            } else if (type.equals(boolean.class)) {
                return cls.getField(e.name()).getBoolean(instance);
            } else if (type.equals(float.class)) {
                return cls.getField(e.name()).getFloat(instance);
            } else if (type.equals(double.class)) {
                return cls.getField(e.name()).getDouble(instance);
            }
            return cls.getField(e.name()).get(instance);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new RuntimeException(ex);
        }
    }
}
