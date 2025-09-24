package com.mumu17.numlock;

import com.almasb.fxgl.app.GameApplication;
import com.almasb.fxgl.app.GameSettings;
import com.almasb.fxgl.app.MenuItem;
import com.almasb.fxgl.core.math.FXGLMath;
import com.almasb.fxgl.dsl.FXGL;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.input.Input;
import com.almasb.fxgl.input.MouseTrigger;
import com.almasb.fxgl.input.TriggerListener;
import com.almasb.fxgl.particle.ParticleComponent;
import com.almasb.fxgl.particle.ParticleEmitters;
import com.almasb.fxgl.ui.FontType;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.media.Media;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.almasb.fxgl.dsl.FXGL.*;
import static com.mumu17.numlock.Board.*;
import static com.mumu17.numlock.Block.*;
import static com.mumu17.numlock.Stage.*;
import static com.mumu17.numlock.Vars.*;
import static com.mumu17.numlock.Status.*;
import static com.mumu17.numlock.Util.*;


public class Application extends GameApplication {

    private static int tick = 0;
    private static double gameTime = 0.0D;
    private static List<Double> calcResults = new ArrayList<>(List.of());
    private static int targetIndex = -1;
    public static int lastTargetIndex = -1;
    private static int targetHoldIndex = -1;
    private static boolean canHold = true;
    private static double lastTimerCount = -1.0D;
    private static boolean timeUpRunOnce = true;
    private static boolean readyGameRunOnce = true;

    @Override
    protected void initSettings(GameSettings settings) {
        settings.setWidth(1280);
        settings.setHeight(720);
        settings.setGameMenuEnabled(true);
        settings.setMainMenuEnabled(true);
        settings.setTitle("PathFinder");
        settings.setVersion("0.1.0");
        settings.setAppIcon("icon.png");
        settings.setIntroEnabled(false);
        settings.setCredits(List.of("Developed by mumu17"));
        settings.setEnabledMenuItems(EnumSet.of(MenuItem.EXTRA));
        settings.setFullScreenAllowed(true);
        settings.setFullScreenFromStart(false);
        settings.setSceneFactory(new GameSceneFactory());
    }

    @Override
    protected void initGame() {
        System.out.println("initGame");
    }

    @Override
    protected void onPreInit() {
        Image icon = null;
        try {
            icon = FXGL.getAssetLoader().loadImage(Objects.requireNonNull(Application.class.getResource("assets/ui/icons/icon.png")).toURI().toURL());
        } catch (MalformedURLException | URISyntaxException e) {
            throw new RuntimeException(e);
        }
        getPrimaryStage().getIcons().add(icon);
        if (GAME_SOUNDS.isEmpty()) {
            for (Sounds s : Sounds.values()) {
                URL url = Application.class.getResource("assets/sounds/"+s.getFileName());
                if (url != null) {
                    Media media;
                    try {
                        media = new Media(url.toURI().toString());
                    } catch (URISyntaxException e) {
                        throw new RuntimeException(e);
                    }
                    GAME_SOUNDS.put(s, media);
                    GAME_SOUNDS_PLAYING.put(s, false);
                }
            }
        }
        System.out.println("onPreInit");
    }

    @Override
    protected void initUI() {
        System.out.println("initUI");
        getGameScene().setBackgroundColor(UI_COLORS.get(1));
    }

    @Override
    protected void initGameVars(Map<String, Object> vars) {
        System.out.println("initGameVars");
        initAppVars();

        int[][] board = new int[BOARD_SIZE_H][BOARD_SIZE_W];
        for (int i = 0; i < BOARD_SIZE_H; i++) {
            for (int j = 0; j < BOARD_SIZE_W; j++) {
                board[i][j] = 0;
            }
        }
        vars.put(BOARD, board);

        Status[][] boardState = new Status[board.length][board[0].length];
        try {
            for (int i = 0; i < boardState.length; i++) {
                for (int j = 0;j < boardState[i].length; j++) {
                    boardState[i][j] = Status.class.getConstructor().newInstance();
                }
            }
        } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        vars.put(BOARD_STATE, boardState);

        Map<String, Object>[][] stageMap = new HashMap[MAP_SIZE_H][MAP_SIZE_W];
        for (int i = 0; i < MAP_SIZE_H; i++) {
            for (int j = 0; j < MAP_SIZE_W; j++) {
                Map<String, Object> stage = getMapFromJson("Stage" + (i * MAP_SIZE_W + j + 1)+".json");
                if (stage != null) {
                    System.out.println(stage);
                    stageMap[i][j] = new HashMap<>(stage);
                } else {
                    stageMap[i][j] = null;
                }
            }
        }

        vars.put(STAGE_MAP, stageMap);

        vars.put(CURSOR_POS, new int[]{0, 0});

        vars.put(TIMESTAMP, -1.0D);
        vars.put(LAST_TIMESTAMP, -1.0D);
    }

    @Override
    protected void initInput() {
        Input input = getInput();

        KeyCode keyCode = KeyCode.SPACE;
        input.addAction(new UserKeyAction("Hold", this::doHold), keyCode);

        input.addTriggerListener(new TriggerListener() {

            private int[] lastBlockPos = null;
            private int lastDirection = -1;
            private boolean isPressed = false;
            private List<int[]> highlightList = new ArrayList<>(List.of());

            @Override
            protected void onButton(@NotNull MouseTrigger mouseTrigger) {
                super.onButton(mouseTrigger);
                Point2D mousePos = Util.Input$getMousePosition();
                getGameWorld().getEntitiesByType(Types.BLOCK).forEach((entity) -> {
                    if (entity.getViewComponent().getParent().contains(mousePos)) {
                        int[] pos = getBlockPos(entity);
                        int direction = getDirectionOfCursorOnBlock(entity);
                        if (isPressed) {
                            if (direction != -1 && direction != lastDirection && highlightList.size() < MOVE_LIMIT && (!highlightList.isEmpty() && (Arrays.equals(pos, highlightList.get(highlightList.size() - 1)) || (!Arrays.equals(pos, highlightList.get(highlightList.size() - 1)) && isAdjacent(pos, highlightList.get(highlightList.size() - 1)))))) {
                                setBlockState(pos[0], pos[1], Names.selectedOperator, direction);
                                lastDirection = direction;
                            }
                            if (!Arrays.equals(pos, lastBlockPos)) {
                                if (highlightList.stream().anyMatch((p) -> Arrays.equals(p, pos))) {
                                    int index = Arrays$indexOfInt(highlightList, pos);
                                    if (index != -1) {
                                        List<int[]> removedList = highlightList.subList(index + 1, highlightList.size());
                                        for (int[] p : removedList) {
                                            setAllBlockState(p[0], p[1], Map.of(
                                                    Names.isViewOperators, false,
                                                    Names.selectedOperator, -1,
                                                    Names.hideOperators, new ArrayList<>(List.of())
                                            ));
                                        }
                                        highlightList = highlightList.subList(0, index + 1);
                                        calcResults = calcResults.subList(0, index + 1);
                                    }
                                } else {
                                    if (highlightList.isEmpty() || (isAdjacent(pos, highlightList.get(highlightList.size() - 1)) && highlightList.size() < MOVE_LIMIT)) {
                                        int op = -1;
                                        if (!highlightList.isEmpty()) {
                                            op = getAdjacentOperator(pos, highlightList.get(highlightList.size() - 1));
                                            setBlockState(highlightList.get(highlightList.size() - 1)[0], highlightList.get(highlightList.size() - 1)[1], Names.selectedOperator, getAdjacentDirection(pos, highlightList.get(highlightList.size() - 1)));
                                        }
                                        highlightList.add(pos);
                                        if (!calcResults.isEmpty()) {
                                            if (op >= 0) {
                                                double lastResult = calcResults.get(calcResults.size() - 1);
                                                double blockNumber = getBlockNumber(pos[0], pos[1]);
                                                switch (op) {
                                                    case 0 -> calcResults.add(lastResult + blockNumber); // a+b
                                                    case 1 -> calcResults.add(lastResult - blockNumber); // a-b
                                                    case 2 -> calcResults.add(lastResult * blockNumber); // a*b
                                                    case 3 -> calcResults.add(blockNumber == 0 ? 0 : lastResult / blockNumber); // a/b
                                                    case 4 -> calcResults.add(Math.pow(lastResult, blockNumber)); // a^b
                                                    case 5 -> calcResults.add(lastResult % blockNumber); // a%b
                                                }
                                            }
                                        } else {
                                            calcResults.add((double) getBlockNumber(pos[0], pos[1]));
                                        }
                                        playSound(Sounds.BLOCK_CONNECT);
                                    }
                                }
                                if (lastBlockPos != null) {
                                    setAllBlockState(lastBlockPos[0], lastBlockPos[1], Map.of(
                                            Names.isViewOperators, false,
                                            Names.hideOperators, new ArrayList<>(List.of())
                                    ));
                                }
                                Map<Enum<?>, Object> map = new HashMap<>(Map.of(Names.isViewOperators, true));
                                if (highlightList.size() >= 2) {
                                    List<Integer> hideOperatorIndex;
                                    if (!(highlightList.size() < MOVE_LIMIT)) {
                                        hideOperatorIndex = new ArrayList<>(List.of(0, 1, 2, 3));
                                        map.put(Names.isViewOperators, false);
                                        map.put(Names.selectedOperator, -1);
                                        System.out.println(highlightList.size());
                                    } else {
                                        hideOperatorIndex = getHideOperatorIndexList(pos, highlightList);
                                    }
                                    map.put(Names.hideOperators, hideOperatorIndex);
                                }
                                setAllBlockState(pos[0], pos[1], map);
                                lastBlockPos = pos;
                            }
                        }
                    }
                });
                getGameWorld().getEntitiesByType(Types.GAME_UI).forEach((entity) -> {
                    if (entity.getViewComponent().getParent().contains(mousePos)) {
                        if (isHoldUI(entity)) {
                            doHold();
                        }
                    }
                });
                for (int i = 0; i < BOARD_SIZE_H; i++) {
                    for (int j = 0; j < BOARD_SIZE_W; j++) {
                        boolean isHighlights = getBlockState(i, j, Names.isHighlights) instanceof Boolean bool && bool;
                        int finalI = i;
                        int finalJ = j;
                        boolean shouldHighlight = highlightList.stream().anyMatch((p) -> Arrays.equals(p, new int[]{finalI, finalJ}));
                        if (shouldHighlight != isHighlights) {
                            setBlockState(i, j, Names.isHighlights, shouldHighlight);
                        }
                    }
                }
            }

            @Override
            protected void onButtonBegin(@NotNull MouseTrigger mouseTrigger) {
                super.onButtonBegin(mouseTrigger);
                Point2D mousePos = Util.Input$getMousePosition();
                getGameWorld().getEntitiesByType(Types.MAP).forEach((entity) -> {
                    if (entity.getViewComponent().getParent().contains(mousePos)) {
                        int[] pos = getSelectedStagePos(entity.getPosition());
                        if (pos != null) {
                            playSound(Sounds.BUTTON_CLICK);
                            selectedStage = pos;
                        }
                    }
                });
                isPressed = true;
            }

            @Override
            protected void onButtonEnd(@NotNull MouseTrigger mouseTrigger) {
                super.onButtonEnd(mouseTrigger);
                if (lastBlockPos != null) {
                    Map<Enum<?>, Object> map = Map.of(
                            Names.isViewOperators, false,
                            Names.selectedOperator, -1,
                            Names.hideOperators, new ArrayList<>(List.of())
                    );
                    setAllBlockState(lastBlockPos[0], lastBlockPos[1], map);
                }

                AtomicBoolean isSuccess = new AtomicBoolean(false);
                getGameWorld().getEntitiesByType(Types.BLOCK).forEach((entity) -> {
                    for (int[] pos: highlightList) {
                        setAllBlockState(pos[0], pos[1], Map.of(
                                Names.isHighlights, false,
                                Names.isViewOperators, false,
                                Names.selectedOperator, -1,
                                Names.hideOperators, new ArrayList<>(List.of())
                        ));
                        if (!calcResults.isEmpty() && !CALC_TARGETS.isEmpty()) {
                            double lastResult = calcResults.get(calcResults.size() - 1);
                            double target = CALC_TARGETS.get(targetIndex);
                            if (lastResult == target) {
                                removeBlock(pos[0], pos[1]);
                                isSuccess.set(true);
                            }
                        }
                    }
                });
                if (SCREEN_ID == 2) {
                    if (isSuccess.get()) {
                        TARGET_CLEAR_COUNT++;
                        playSound(Sounds.IS_TARGET);
                        nextTarget();
                    } else {
                        playSound(Sounds.IS_NOT_TARGET);
                    }
                    updateBoardBlocks();
                }
                isPressed = false;
                lastBlockPos = null;
                lastDirection = -1;
                calcResults = new ArrayList<>(List.of());
                highlightList = new ArrayList<>(List.of());
            }
        });
    }

    @Override
    protected void onUpdate(double tpf) {
        if (SCREEN_ID == 1) {
            MapRepaint();
        } else if (SCREEN_ID == 2) {
            GameRepaint();
        }
        ++tick;
        gameTime += tpf;
    }

    public static void initAppVars() {
        tick = 0;
        gameTime = 0.0D;
        calcResults = new ArrayList<>(List.of());
        targetIndex = -1;
        lastTargetIndex = -1;
        targetHoldIndex = -1;
        canHold = true;
        lastTimerCount = -1.0D;
        timeUpRunOnce = true;
        readyGameRunOnce = true;

        int[][] board = new int[BOARD_SIZE_H][BOARD_SIZE_W];
        for (int i = 0; i < BOARD_SIZE_H; i++) {
            for (int j = 0; j < BOARD_SIZE_W; j++) {
                board[i][j] = 0;
            }
        }
        set(BOARD, board);

        Status[][] boardState = new Status[board.length][board[0].length];
        try {
            for (int i = 0; i < boardState.length; i++) {
                for (int j = 0;j < boardState[i].length; j++) {
                    boardState[i][j] = Status.class.getConstructor().newInstance();
                }
            }
        } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }

        set(BOARD_STATE, boardState);

        Map<String, Object>[][] stageMap = new HashMap[MAP_SIZE_H][MAP_SIZE_W];
        for (int i = 0; i < MAP_SIZE_H; i++) {
            for (int j = 0; j < MAP_SIZE_W; j++) {
                Map<String, Object> stage = getMapFromJson("Stage" + (i * MAP_SIZE_W + j + 1)+".json");
                if (stage != null) {
                    System.out.println(stage);
                    stageMap[i][j] = new HashMap<>(stage);
                } else {
                    stageMap[i][j] = null;
                }
            }
        }

        set(STAGE_MAP, stageMap);

        set(CURSOR_POS, new int[]{0, 0});

        set(TIMESTAMP, -1.0D);
        set(LAST_TIMESTAMP, -1.0D);
    }

    private long getGameTick() {
        return tick;
    }

    private static double getGameTime() {
        return gameTime;
    }

    private void setGameTimestamp(double t) {
        set(TIMESTAMP, t);
    }

    private static double getGameTimestamp() {
        return getd(TIMESTAMP);
    }

    private double getLastGameTimestamp() {
        return getd(LAST_TIMESTAMP);
    }

    public static void updateGameTimestamp() {
        double t = getGameTime();
        double lt = getGameTimestamp();
        set(LAST_TIMESTAMP, lt);
        set(TIMESTAMP, t);
    }

    public void doHold() {
        if (canHold && !CALC_TARGETS.isEmpty()) {
            if (targetHoldIndex == -1) {
                targetHoldIndex = targetIndex;
                do {
                    updateTargetIndex(Vars.TARGET_NUMBER_RULE);
                } while (targetIndex == targetHoldIndex && CALC_TARGETS.size() > 1);
            } else {
                int t = targetIndex;
                targetIndex = targetHoldIndex;
                targetHoldIndex = t;
            }
            canHold = false;
        }
    }

    private void updateTargetIndex(int targetRule) {
        switch (targetRule) {
            case 0: targetIndex = randomInt(0, CALC_TARGETS.size() - 1);
            case 1: targetIndex = (++targetIndex % CALC_TARGETS.size());
        }
        if (targetIndex < 0 || targetIndex >= CALC_TARGETS.size()) {
            targetIndex = 0;
        }
    }

    private void nextTarget() {
        TARGET_NOW_COUNT++;
        if (TARGET_NOW_COUNT >= Vars.STAGE_COUNT) {
            gameFinish(TARGET_CLEAR_COUNT >= Vars.STAGE_CLEAR_COUNT_MIN ? 4 : 3);
        } else {
            updateGameTimestamp();
            lastTargetIndex = targetIndex;
            updateTargetIndex(Vars.TARGET_NUMBER_RULE);
            canHold = true;
        }
    }

    private void gameFinish(int type) {
        System.out.println(type == 4 ? "Game Clear!" : "Game Over!");
        GAME_STATUS = type;
    }

    private void readyGame() {
        System.out.println("Game Ready!");
        readyGameRunOnce = true;
        GAME_STATUS = 1;
    }

    private void MapRepaint() {
        Map<String, Object>[][] stageMap = getStageMap();
        if (stageMap != null) {
            getGameWorld().getEntitiesByType(Types.MAP).forEach(Entity::removeFromWorld);
            getGameWorld().getEntitiesByType(Types.BLOCK).forEach(Entity::removeFromWorld);
            getGameWorld().getEntitiesByType(Types.OPERATOR).forEach(Entity::removeFromWorld);
            for (int i = 0; i < stageMap.length; i++) {
                for (int j = 0; j < stageMap[i].length; j++) {
                    Map<String, Object> stage = stageMap[i][j];
                    if (stage != null) {
                        if (stage.containsKey(STAGE_TITLE) && stage.get(STAGE_TITLE) instanceof String title) {
                            Entity[] entity = Repaint$getTextView(j * (MAP_BLOCK_SIZE_W+MAP_BLOCK_MARGIN) + MAP_OFFSET_X, i * (MAP_BLOCK_SIZE_H+MAP_BLOCK_MARGIN) + MAP_OFFSET_Y, MAP_BLOCK_SIZE_W, MAP_BLOCK_SIZE_H, UI_COLORS.get(0), MAP_BLOCK_ARC, MAP_BLOCK_STROKE_WIDTH, UI_COLORS.get(2), UI_COLORS.get(1), MAP_BLOCK_FONT_SIZE, title, Types.MAP);
                            if (stage.containsKey(IS_AVAILABLE) && stage.get(IS_AVAILABLE) instanceof Boolean isAvailable && isAvailable && selectedStage[0] == i && selectedStage[1] == j) {
                                Glow effect = new Glow();
                                effect.setLevel(0.3D);
                                entity[1].getViewComponent().getParent().setEffect(effect);
                            }
                            getGameWorld().addEntities(entity[0], entity[1]);
                        }
                    }
                }
            }
            getGameWorld().getEntitiesByType(Types.GAME_UI).forEach(Entity::removeFromWorld);
            String stageInfoText = selectedStage[0] != -1 && selectedStage[1] != -1 ? stageInfoToString(stageMap[selectedStage[0]][selectedStage[1]]) : "No Stage Selected";
            Entity[] stageInfoEntity = Repaint$getTextView(STAGE_INFO_OFFSET_X, STAGE_INFO_OFFSET_Y, STAGE_INFO_WIDTH, STAGE_INFO_HEIGHT, UI_COLORS.get(0), STAGE_INFO_ARC, STAGE_INFO_STROKE_WIDTH+1, UI_COLORS.get(2), UI_COLORS.get(1), STAGE_INFO_FONT_SIZE, stageInfoText, Types.GAME_UI, true);
            getGameWorld().addEntities(stageInfoEntity[0], stageInfoEntity[1]);
            Node button = createButton("Start", STAGE_START_BUTTON_OFFSET_X, STAGE_START_BUTTON_OFFSET_Y, STAGE_START_BUTTON_WIDTH, STAGE_START_BUTTON_HEIGHT, STAGE_START_BUTTON_FONT_SIZE, () -> {
                playSound(Sounds.BUTTON_CLICK);
                if (selectedStage[0] != -1 && selectedStage[1] != -1) {
                    fadeOut(() -> {
                        Map<String, Object> stage = stageMap[selectedStage[0]][selectedStage[1]];
                        if (stage != null && stage.getOrDefault(IS_AVAILABLE, false) instanceof Boolean isAvailable && isAvailable) {
                            System.out.println("Start Stage " + (selectedStage[0] * MAP_SIZE_W + selectedStage[1] + 1));
                            startGame(stage);
                            updateTargetIndex(Vars.TARGET_NUMBER_RULE);
                            targetHoldIndex = -1;
                            readyGame();
                            fadeIn();
                        }
                    });

                }
            });
            if (getGameWorld().getEntitiesByType(Types.ONCE).isEmpty()) {
                Entity buttonEntity = entityBuilder().type(Types.ONCE).view(button).build();
                System.out.println("Add Start Button");
                getGameWorld().addEntity(buttonEntity);
            }
        }
    }

    private void GameRepaint() {
        Object board = geto(BOARD);
        Status[][] boardState = getBoardState();
        if (board instanceof int[][] b && boardState != null) {
            getGameWorld().getEntitiesByType(Types.ONCE).forEach(Entity::removeFromWorld);
            getGameWorld().getEntitiesByType(Types.MAP).forEach(Entity::removeFromWorld);
            getGameWorld().getEntitiesByType(Types.BLOCK).forEach(Entity::removeFromWorld);
            Map<Entity, List<Text>> paintEntities = new HashMap<>();
            for (int i = 0; i < b.length; i++) {
                for (int j = 0; j < b[i].length; j++) {
                    if (b[i][j] != 0) {
                        Rectangle rect = new Rectangle(BLOCK_SIZE_W, BLOCK_SIZE_H, UI_COLORS.get(0));
                        rect.setArcWidth(BLOCK_ARC);
                        rect.setArcHeight(BLOCK_ARC);
                        var entity = entityBuilder()
                                .type(Types.BLOCK)
                                .view(rect)
                                .at(j * (BLOCK_SIZE_W + BLOCK_MARGIN) + BOARD_OFFSET_X, i * (BLOCK_SIZE_H + BLOCK_MARGIN) + BOARD_OFFSET_Y)
                                .build();
                        Text text = getUIFactoryService().newText(String.valueOf(b[i][j]), UI_COLORS.get(1), FontType.UI, 40.0);
                        text.setWrappingWidth(BLOCK_SIZE_W);
                        text.setLayoutY(text.getY() + (double) BLOCK_SIZE_H / 2.0D);
                        text.setTextOrigin(VPos.CENTER);
                        text.setTextAlignment(TextAlignment.CENTER);
                        entity.getViewComponent().addChild(text);
                        if (boardState[i][j] != null) {
                            Status status = boardState[i][j];
                            Map<Enum<?>, Object> allState = getAllBlockState(i, j);
                            if (allState.get(Names.isSelection) instanceof Boolean isSelection) {
                                if (isSelection) {
                                    if (getGameTick() % 90 == 0) {
                                        setBlockState(status, i, j, Names.isVisible, true);
                                    } else if (getGameTick() % 90 == 60) {
                                        setBlockState(status, i, j, Names.isVisible, false);
                                    }
                                }
                                if (allState.get(Names.isVisible) instanceof Boolean isVisible) {
                                    entity.setVisible(isVisible);
                                }
                            }
                            if (allState.get(Names.isVisible) instanceof Boolean isVisible) {
                                entity.setVisible(isVisible);
                            }
                            if (allState.get(Names.isHighlights) instanceof Boolean isHighlights) {
                                if (isHighlights) {
                                    Glow effect = new Glow();
                                    effect.setLevel(0.3D);
                                    rect.setEffect(effect);
                                }
                            }
                            if (allState.get(Names.isViewOperators) instanceof Boolean isViewOperators) {
                                if (allState.get(Names.selectedOperator) instanceof Integer selectedOperator && allState.get(Names.hideOperators) instanceof List<?> hideOperatorIndex) {
                                    List<Integer> hideOperatorIndexList = new ArrayList<>(List.of());
                                    hideOperatorIndex.forEach((o) -> hideOperatorIndexList.add((Integer) o));
                                    if (selectedOperator >= 0) {
                                        for (int idx = 0; idx < OPERATORS.length; idx++) {
                                            int op = OPERATORS[idx];
                                            if ((isViewOperators || idx == selectedOperator) && !hideOperatorIndexList.contains(idx)) {
                                                Text opText = getUIFactoryService().newText(OPERATOR_SYMBOLS.get(op), UI_COLORS.get(1), FontType.GAME, 40.0);
                                                opText.setWrappingWidth(BLOCK_SIZE_W);
                                                opText.setLayoutY(text.getY() + (double) BLOCK_SIZE_H / 2.0D);
                                                opText.setTextOrigin(VPos.CENTER);
                                                opText.setTextAlignment(TextAlignment.CENTER);
                                                double scale = 0.5D;
                                                double angle = Math.PI / 2 * (idx % 4);
                                                double radius = (double) BLOCK_SIZE_W / 2.0D;
                                                double offsetX = Math.cos(angle) * radius;
                                                double offsetY = Math.sin(angle) * radius;
                                                opText.setTranslateX(offsetX);
                                                opText.setTranslateY(offsetY);
                                                opText.setScaleX(scale);
                                                opText.setScaleY(scale);
                                                opText.setStroke(opText.getFill());
                                                opText.setStrokeWidth(3.0D);
                                                opText.setStyle("-fx-font-weight: bold;");
                                                if (idx == selectedOperator) {
                                                    opText.setFill(new LinearGradient(0, 0, 1, 1, true, null,
                                                            new Stop(0, Color.DARKORANGE),
                                                            new Stop(1, Color.GOLD)
                                                    ));
                                                    opText.setStroke(UI_COLORS.get(2));
                                                    //opText.setStrokeWidth(2.0D);
                                                    opText.setScaleX(scale * 1.5D);
                                                    opText.setScaleY(scale * 1.5D);
                                                }
                                                if (paintEntities.containsKey(entity)) {
                                                    paintEntities.get(entity).add(opText);
                                                    continue;
                                                }
                                                paintEntities.put(entity, new ArrayList<>(List.of(opText)));
                                                // entity.getViewComponent().addChild(opText);
                                            }
                                        }
                                    }
                                }
                            }
                            if (allState.get(Names.isSparkParticle) instanceof Boolean isSparkParticle && isSparkParticle) {
                                int finalI1 = i;
                                int finalJ1 = j;

                                var emitter = ParticleEmitters.newSparkEmitter();
                                emitter.setMaxEmissions(1);
                                emitter.setColor(Color.YELLOW);
                                emitter.setNumParticles(30);
                                emitter.setEmissionRate(1);
                                emitter.setSize(1, 3);
                                emitter.setScaleFunction(c -> FXGLMath.randomPoint2D().multiply(0.01));
                                emitter.setExpireFunction(c -> Duration.seconds(random(0.25, 1.0)));
                                emitter.setAccelerationFunction(() -> Point2D.ZERO);
                                emitter.setVelocityFunction(c -> FXGLMath.randomPoint2D().multiply(random(25, 45)));
                                emitter.setSpawnPointFunction((c) -> (new Point2D((finalJ1 * (BLOCK_SIZE_W + BLOCK_MARGIN) + BOARD_OFFSET_X - entity.getX()) + random(0, BLOCK_SIZE_W), (finalI1 * (BLOCK_SIZE_H + BLOCK_MARGIN) + BOARD_OFFSET_Y - entity.getY()) + random(0, BLOCK_SIZE_H))));
                                entity.addComponent(new ParticleComponent(emitter));
                                entity.setType(Types.BLOCK_ANIMATION);
                                setAllBlockState(i, j, Map.of(
                                        Names.isSparkParticle, false
                                ));
                            }
                            if (allState.get(Names.isAnimating) instanceof Boolean isAnimating && !isAnimating) {
                                getGameWorld().addEntity(entity);
                                if (allState.get(Names.droppedAnimation) instanceof Integer dropped && dropped > 0 && allState.get(Names.droppedAnimationDelay) instanceof Double delay) {
                                    final int finalI = i;
                                    final int finalJ = j;
                                    Point2D p = new Point2D(j * (BLOCK_SIZE_W + BLOCK_MARGIN) + BOARD_OFFSET_X, i * (BLOCK_SIZE_H + BLOCK_MARGIN) + BOARD_OFFSET_Y);
                                    animationBuilder()
                                            .onFinished(() -> {
                                                setBlockState(finalI, finalJ, Names.isAnimating, false);
                                                entity.setType(Types.BLOCK);
                                            })
                                            .delay(Duration.seconds(delay))
                                            .duration(Duration.seconds(DROPPED_BLOCK_ANIMATION_DURATION - delay))
                                            .translate(entity)
                                            .from(p.add(0, -BLOCK_SIZE_H * dropped))
                                            .to(p)
                                            .buildAndPlay();
                                    runOnce(() -> {
                                        entity.setVisible(true);
                                        setBlockState(finalI, finalJ, Names.isVisible, true);
                                    }, Duration.seconds(delay));
                                    entity.setType(Types.BLOCK_ANIMATION);
                                    setAllBlockState(i, j, Map.of(
                                            Names.droppedAnimation, 0,
                                            Names.droppedAnimationDelay, 0.0D,
                                            Names.isAnimating, true
                                    ));
                                }
                            }
                        }
                    }
                }
            }
            getGameWorld().getEntitiesByType(Types.OPERATOR).forEach(Entity::removeFromWorld);
            for (Entity entity : paintEntities.keySet()) {
                double[] parentPos = new double[]{entity.getX(), entity.getY()};
                paintEntities.get(entity).forEach((text) -> {
                    Rectangle rect = new Rectangle(OPERATOR_BACKGROUND_RECT_SIZE, OPERATOR_BACKGROUND_RECT_SIZE, UI_COLORS.get(0));
                    rect.setTranslateX(text.getTranslateX() + BLOCK_SIZE_W / 2.0D - OPERATOR_BACKGROUND_RECT_SIZE / 2.0D);
                    rect.setTranslateY(text.getTranslateY() + BLOCK_SIZE_H / 2.0D - OPERATOR_BACKGROUND_RECT_SIZE / 2.0D);
                    rect.setArcWidth(OPERATOR_BACKGROUND_RECT_ARC);
                    rect.setArcHeight(OPERATOR_BACKGROUND_RECT_ARC);
                    Glow effect = new Glow();
                    effect.setLevel(0.4D);
                    rect.setEffect(effect);
                    var entityOp = entityBuilder()
                            .type(Types.OPERATOR)
                            .view(rect)
                            .at(parentPos[0], parentPos[1])
                            .zIndex(10)
                            .build();
                    entityOp.getViewComponent().addChild(text);
                    getGameWorld().addEntity(entityOp);
                });
            }
        }
        getGameWorld().getEntitiesByType(Types.GAME_UI).forEach(Entity::removeFromWorld);

        String calc_result = formatNumberText(calcResults, calcResults.size() - 1);
        String calc_target = formatNumberText(CALC_TARGETS, targetIndex);
        String calc_target_hold = formatNumberText(CALC_TARGETS, targetHoldIndex);
        double countTime = TIMER_START;
        if (getGameTime() - getGameTimestamp() > countTime && GAME_STATUS == 2 && timeUpRunOnce) {
            timeUpRunOnce = false;
            nextTarget();
        }

        double time = lastTimerCount < 0.0D ? (getGameTimestamp() < 0.0D ? 0.0D : getGameTime() - getGameTimestamp()) : lastTimerCount;

        if (getLastGameTimestamp() != -1 && getGameTime() - getGameTimestamp() < getGameTime() - getLastGameTimestamp() && lastTimerCount > getGameTime() - getGameTimestamp()) {
            time -= 0.5D;
            lastTimerCount = time;
        } else if (!(getGameTimestamp() < 0.0D)) {
            lastTimerCount = getGameTime() - getGameTimestamp();
            timeUpRunOnce = true;
        }

        if (GAME_STATUS == 0) {
            time = 0;
            setGameTimestamp(-1.0D);
            lastTimerCount = -1.0D;
        } else if (GAME_STATUS == 3) {
            time = countTime;
        }

        Entity[] resultEntity = Repaint$getTextView(CALC_RESULT_X, CALC_RESULT_Y, CALC_RESULT_WIDTH, CALC_RESULT_HEIGHT, UI_COLORS.get(0), CALC_RESULT_ARC, CALC_RESULT_STROKE_WIDTH, UI_COLORS.get(2), UI_COLORS.get(1), CALC_RESULT_FONT_SIZE, calc_result, Types.GAME_UI);
        Entity[] targetEntity = Repaint$getTextView(CALC_TARGET_X, CALC_TARGET_Y, CALC_TARGET_WIDTH, CALC_TARGET_HEIGHT, UI_COLORS.get(0), CALC_TARGET_ARC, CALC_TARGET_STROKE_WIDTH, UI_COLORS.get(2), UI_COLORS.get(1), CALC_TARGET_FONT_SIZE, calc_target, Types.GAME_UI);
        Entity[] targetHoldEntity = Repaint$getTextView(CALC_TARGET_HOLD_X, CALC_TARGET_HOLD_Y, CALC_TARGET_HOLD_WIDTH, CALC_TARGET_HOLD_HEIGHT, UI_COLORS.get(0), CALC_TARGET_HOLD_ARC, CALC_TARGET_HOLD_STROKE_WIDTH, UI_COLORS.get(2), UI_COLORS.get(1), CALC_TARGET_HOLD_FONT_SIZE, calc_target_hold, Types.GAME_UI);
        Entity timerEntity = Repaint$getTimerView(TIMER_X, TIMER_Y, TIMER_WIDTH, TIMER_HEIGHT, TIMER_STROKE_WIDTH, UI_COLORS.get(0), UI_COLORS.get(2), UI_COLORS.get(1), TIMER_FONT_SIZE, time, countTime);
        Entity progressEntity = Repaint$getProgressView(TARGET_CLEAR_COUNT_X, TARGET_CLEAR_COUNT_Y, TARGET_CLEAR_COUNT_WIDTH, TARGET_CLEAR_COUNT_HEIGHT, UI_COLORS.get(0), UI_COLORS.get(2), UI_COLORS.get(1), TARGET_CLEAR_COUNT, TARGET_NOW_COUNT-TARGET_CLEAR_COUNT, Vars.STAGE_CLEAR_COUNT_MIN, Vars.STAGE_COUNT);
        getGameWorld().addEntities(resultEntity[0], resultEntity[1], targetEntity[0], targetEntity[1], targetHoldEntity[0], targetHoldEntity[1], timerEntity, progressEntity);

        if (GAME_STATUS == 4) {
            SCREEN_ID = 0;
            updateGameTimestamp();
            stageClearUI();
        } else if (GAME_STATUS == 3) {
            fadeOut(() -> {
                SCREEN_ID = 1;
                fadeIn();
            });
            updateGameTimestamp();
        } else if (GAME_STATUS == 1 && readyGameRunOnce) {
            readyGameRunOnce = false;
            stageReadyUI();
        }
    }
}
