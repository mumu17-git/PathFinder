package com.mumu17.numlock;

import com.almasb.fxgl.core.math.FXGLMath;
import com.almasb.fxgl.dsl.FXGLForKtKt;
import com.almasb.fxgl.entity.Entity;
import com.almasb.fxgl.particle.ParticleComponent;
import com.almasb.fxgl.particle.ParticleEmitters;
import com.almasb.fxgl.ui.FontType;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ScaleTransition;
import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.Glow;
import javafx.scene.effect.Shadow;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextBoundsType;
import javafx.util.Duration;
import org.jetbrains.annotations.Nullable;

import java.io.*;
import java.net.URL;
import java.text.DecimalFormat;
import java.util.*;

import static com.almasb.fxgl.dsl.FXGL.*;
import static com.almasb.fxgl.dsl.FXGLForKtKt.getInput;
import static com.almasb.fxgl.dsl.FXGLForKtKt.getUIFactoryService;
import static com.mumu17.numlock.Board.updateBoardBlocks;
import static com.mumu17.numlock.Stage.*;
import static com.mumu17.numlock.Vars.*;

public class Util {
    public static int Arrays$indexOfInt(List<int[]> list, int[] target) {
        for (int i = 0; i < list.size(); i++) {
            if (Arrays.equals(list.get(i), target)) {
                return i;
            }
        }
        return -1;
    }

    public static Point2D Input$getMousePosition() {
        return getInput().getMousePositionUI();
    }

    public static String formatNumberText(List<Double> list, int index) {
        DecimalFormat df = new DecimalFormat("0.######");
        if (!list.isEmpty() && index >= 0 && index < list.size()) {
            double lastResult = list.get(index);
            String t = df.format(lastResult);
            return ((t.contains(".") && t.substring(t.indexOf(".")).length() > 4) ? t+"..." : t);
        }
        return "";
    }

    public static boolean isHoldUI(Entity entity) {
        return getHoldUIIndex(entity) != -1;
    }

    // 0: target, 1: hold
    public static int getHoldUIIndex(Entity entity) {
        if (entity == null) return -1;
        double ex = entity.getX();
        double ey = entity.getY();
        if (ex == CALC_TARGET_X && ey == CALC_TARGET_Y) {
            return 0;
        } else if (ex == CALC_TARGET_HOLD_X && ey == CALC_TARGET_HOLD_Y) {
            return 1;
        }
        return -1;
    }

    public static Entity[] Repaint$getTextView(int x, int y, int width, int height, Color rectFillColor, double arc, double rectStrokeWidth, Color rectStrokeColor, Color textColor, double textSize, String value, Types type) {
        return Repaint$getTextView(x, y, width, height, rectFillColor, arc, rectStrokeWidth, rectStrokeColor, textColor, textSize, value, type, false);
    }

    public static Entity[] Repaint$getTextView(int x, int y, int width, int height, Color rectFillColor, double arc, double rectStrokeWidth, Color rectStrokeColor, Color textColor, double textSize, String value, Types type, boolean canBreak) {
        Entity entity1 = getTextView(x, y, width, height, rectFillColor, arc, rectStrokeWidth+1, rectFillColor, textColor, textSize, "", canBreak);
        Entity entity2 = getTextView(x, y, width, height, rectFillColor, arc, rectStrokeWidth, rectStrokeColor, textColor, textSize, value, canBreak);
        entity1.setType(type);
        entity2.setType(type);
        return new Entity[] {entity1, entity2};
    }

    private static Entity getTextView(int x, int y, int width, int height, Color rectFillColor, double arc, double rectStrokeWidth, Color rectStrokeColor, Color textColor, double textSize, String value, boolean canBreak) {
        Rectangle rect = new Rectangle(width, height, rectFillColor);
        rect.setArcWidth(arc);
        rect.setArcHeight(arc);
        rect.setStroke(rectStrokeColor);
        rect.setStrokeWidth(rectStrokeWidth);
        var entity = entityBuilder()
                .view(rect)
                .at(x, y)
                .build();
        Text calcResultText = getUIFactoryService().newText(value, textColor, FontType.GAME, textSize);
        double _width = (calcResultText.getBoundsInLocal().getWidth()+20 > width) ? calcResultText.getBoundsInLocal().getWidth()+20 : width;
        if (canBreak) {
            calcResultText.setWrappingWidth(width-20.0D);
            calcResultText.setTranslateX(10.0D);
        } else {
            calcResultText.setWrappingWidth(_width);
            calcResultText.setScaleX((double) width / _width);
            calcResultText.setTranslateX(-(_width-width)/2.0D);
        }
        calcResultText.setLayoutY(calcResultText.getY() + (double) height / 2.0D);
        calcResultText.setTextOrigin(VPos.CENTER);
        calcResultText.setTextAlignment(TextAlignment.CENTER);
        entity.getViewComponent().addChild(calcResultText);
        return entity;
    }

    public static Entity Repaint$getTimerView(int x, int y, int width, int height, double arcStrokeWidth, Color arcFillColor, Color arcStrokeColor, Color textColor, double textSize, double count, double maxCount) {
        double cd = (maxCount - count >= 0 ? maxCount - count : 0.0D);
        Arc arc = new Arc();
        arc.setCenterX(width / 2.0D);
        arc.setCenterY(height / 2.0D);
        arc.setRadiusX(width / 2.0D);
        arc.setRadiusY(height / 2.0D);
        arc.setStartAngle(90);
        arc.setLength(cd / maxCount * -360.0D);
        arc.setFill(Color.TRANSPARENT);
        arc.setStroke(arcStrokeColor);
        arc.setStrokeType(StrokeType.OUTSIDE);
        arc.setStrokeWidth(arcStrokeWidth);
        arc.setType(ArcType.ROUND);
        Arc arc2 = new Arc();
        arc2.setCenterX(width / 2.0D);
        arc2.setCenterY(height / 2.0D);
        arc2.setRadiusX(width / 2.0D);
        arc2.setRadiusY(height / 2.0D);
        arc2.setStartAngle(90);
        arc2.setLength(360.0D);
        arc2.setFill(arcFillColor);
        Arc arc3 = new Arc();
        arc3.setCenterX(width / 2.0D);
        arc3.setCenterY(height / 2.0D);
        arc3.setRadiusX(width / 2.0D + arcStrokeWidth + 1.0D);
        arc3.setRadiusY(height / 2.0D + arcStrokeWidth + 1.0D);
        arc3.setStartAngle(90);
        arc3.setLength(360.0D);
        arc3.setFill(arcFillColor);
        var entity = entityBuilder()
                .type(Types.GAME_UI)
                .view(arc3)
                .view(arc)
                .view(arc2)
                .at(x, y)
                .build();
        DecimalFormat df = new DecimalFormat("0.0");
        String timeStr = df.format(cd);
        Text timerText = getUIFactoryService().newText(timeStr, textColor, FontType.UI, textSize);
        timerText.setWrappingWidth(width);
        timerText.setLayoutY(height/2.0D);
        timerText.setTextOrigin(VPos.CENTER);
        timerText.setTextAlignment(TextAlignment.CENTER);
        entity.getViewComponent().addChild(timerText);
        return entity;
    }

    public static Entity Repaint$getProgressView(int x, int y, int width, int height, Color rectFillColor, Color lineStrokeColor, Color backgroundColor, double clearCount, double failedCount, double countBorder, double maxCount) {
        double cd = (clearCount >= 0 ? clearCount : 0.0D);
        Rectangle rect0 = new Rectangle(width, height+10.0D, rectFillColor);
        rect0.setTranslateY(-5.0D);
        Rectangle rect1 = new Rectangle(width, height+8.0D, lineStrokeColor);
        rect1.setTranslateY(-4.0D);
        Rectangle rect2 = new Rectangle(width, height, rectFillColor);
        Rectangle rect3 = new Rectangle(width - (cd / maxCount * (double) width), height-4.0D, backgroundColor);
        rect3.setTranslateX(cd / maxCount * (double) width);
        rect3.setTranslateY(2.0D);
        rect3.setArcWidth(0.0D);
        rect3.setArcHeight(0.0D);
        var entity = entityBuilder()
                .type(Types.GAME_UI)
                .view(rect0)
                .view(rect1)
                .view(rect2)
                .view(rect3)
                .at(x, y)
                .build();
        for (int c = 0; c < failedCount;c++) {
            double lx = (double) c / (double) maxCount * (double) width;
            double lx2 = ((double) c+1) / (double) maxCount * (double) width;
            Line _line = new Line(width-lx, 2.0D, width-lx2, height-2.0D);
            _line.setStroke(rectFillColor);
            _line.setStrokeLineCap(StrokeLineCap.SQUARE);
            _line.setStrokeWidth(2.0D);
            Line _line2 = new Line(width-lx2, 2.0D, width-lx, height-2.0D);
            _line2.setStroke(rectFillColor);
            _line2.setStrokeLineCap(StrokeLineCap.SQUARE);
            _line2.setStrokeWidth(2.0D);
            entity.getViewComponent().addChild(_line);
            entity.getViewComponent().addChild(_line2);
        }
        for (int c = 0; c <= maxCount;c++) {
            double lx = (double) c / (double) maxCount * (double) width;
            Line _line = new Line(lx, 2.0D, lx, height-2.0D);
            _line.setStroke(backgroundColor);
            _line.setStrokeLineCap(StrokeLineCap.SQUARE);
            _line.setStrokeWidth(2.0D);
            if (c == (int)countBorder) {
                _line.setStroke(lineStrokeColor);
                Line _line2 = new Line(lx, 2.0D, lx, height-2.0D);
                _line2.setStroke(rectFillColor);
                _line2.setStrokeLineCap(StrokeLineCap.SQUARE);
                _line2.setStrokeWidth(2.5D);
                entity.getViewComponent().addChild(_line2);
            }
            entity.getViewComponent().addChild(_line);
        }
        return entity;
    }

    public static Node createBackground(Color color) {
        Rectangle bg = new Rectangle(getAppWidth(), getAppHeight());
        bg.setFill(color);
        return bg;
    }

    public static Node createButton(String text, double x, double y, double w, double h, double fontSize, Runnable action) {
        Rectangle btn = new Rectangle(w, h);
        btn.setFill(UI_COLORS.get(0));
        btn.setStrokeType(StrokeType.OUTSIDE);
        btn.setStroke(Color.TRANSPARENT);
        btn.setStrokeWidth(4);
        btn.setArcWidth(10);
        btn.setArcHeight(10);
        btn.setTranslateX(x);
        btn.setTranslateY(y);

        Text btnText = new Text(text);
        btnText.setFont(getUIFactoryService().newFont(FontType.UI, fontSize));
        btnText.setFill(UI_COLORS.get(1));
        btnText.setTextOrigin(VPos.CENTER);
        btnText.setTextAlignment(TextAlignment.CENTER);
        btnText.setBoundsType(TextBoundsType.VISUAL);
        btnText.setTranslateX(x + (w - btnText.getLayoutBounds().getWidth()) / 2);
        btnText.setTranslateY(y + h / 2);

        btnText.setOnMouseClicked(e -> action.run());
        btnText.setOnMouseEntered(e -> btn.setStroke(UI_COLORS.get(2)));
        btnText.setOnMouseExited(e -> btn.setStroke(Color.TRANSPARENT));

        btn.setOnMouseClicked(e -> action.run());
        btn.setOnMouseEntered(e -> btn.setStroke(UI_COLORS.get(2)));
        btn.setOnMouseExited(e -> btn.setStroke(Color.TRANSPARENT));

        return new Group(btn, btnText);
    }

    public static void fadeIn() {
        fadeIn(null);
    }

    public static void fadeOut() {
        fadeOut(null);
    }

    public static void fadeOutIn() {
        fadeOut(Util::fadeIn);
    }

    public static void fadeIn(@Nullable Runnable onFinished) {
        FadeTransition ft = getFadeIn(onFinished);
        ft.play();
    }

    public static void fadeOut(@Nullable Runnable onFinished) {
        FadeTransition ft = getFadeOut(onFinished);
        ft.play();
    }

    public static FadeTransition getFadeIn(@Nullable Runnable onFinished) {
        Node fg = createBackground(Color.BLACK);
        getGameScene().getContentRoot().getChildren().add(fg);
        FadeTransition ft = new FadeTransition(Duration.seconds(1.0), fg);
        ft.setFromValue(1);
        ft.setToValue(0);
        ft.setOnFinished(e -> {
            getGameScene().getContentRoot().getChildren().remove(fg);
            if (onFinished != null)
                onFinished.run();
        });
        return ft;
    }

    public static FadeTransition getFadeOut(@Nullable Runnable onFinished) {
        Node fg = createBackground(Color.BLACK);
        fg.setOpacity(0);
        getGameScene().getContentRoot().getChildren().add(fg);
        FadeTransition ft = new FadeTransition(Duration.seconds(1.2D), fg);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.setOnFinished(e -> {
            getGameScene().getContentRoot().getChildren().remove(fg);
            if (onFinished != null)
                onFinished.run();
        });
        return ft;
    }

    public static int randomInt(int min, int max) {
        if (min == max) return -1;
        return random(min, max);
    }

    public static void stageReadyUI() {

        getGameWorld().getEntitiesByType(Types.OPERATOR).forEach(Entity::removeFromWorld);

        Rectangle rect0 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT, Color.TRANSPARENT);
        rect0.setX(STAGE_CLEAR_UI_X);
        rect0.setY(STAGE_CLEAR_UI_Y);
        rect0.setStrokeType(StrokeType.OUTSIDE);
        rect0.setStroke(UI_COLORS.get(0));
        rect0.setStrokeWidth(STAGE_CLEAR_UI_STROKE_WIDTH);

        Rectangle rect1 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT, UI_COLORS.get(0));
        rect1.setX(STAGE_CLEAR_UI_X);
        rect1.setY(STAGE_CLEAR_UI_Y);
        rect1.setStrokeType(StrokeType.INSIDE);
        rect1.setStroke(UI_COLORS.get(2));
        rect1.setStrokeWidth(STAGE_CLEAR_UI_STROKE_WIDTH);

        Text text0 = getUIFactoryService().newText("READY", UI_COLORS.get(1), FontType.UI, STAGE_CLEAR_UI_FONT_SIZE);
        text0.setX(STAGE_CLEAR_UI_X);
        text0.setY(STAGE_CLEAR_UI_Y+STAGE_CLEAR_UI_HEIGHT/2.0D);
        text0.setWrappingWidth(STAGE_CLEAR_UI_WIDTH);
        text0.setTextOrigin(VPos.CENTER);
        text0.setTextAlignment(TextAlignment.CENTER);
        text0.setBoundsType(TextBoundsType.LOGICAL_VERTICAL_CENTER);
        text0.setVisible(false);

        Rectangle rect2 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT-STAGE_CLEAR_UI_STROKE_WIDTH*2.0D, UI_COLORS.get(0));
        Glow effect = new Glow();
        effect.setLevel(0.4D);
        rect2.setEffect(effect);
        rect2.setX(STAGE_CLEAR_UI_X);
        rect2.setY(STAGE_CLEAR_UI_Y+STAGE_CLEAR_UI_STROKE_WIDTH);
        rect2.setVisible(false);

        getGameScene().getContentRoot().getChildren().addAll(rect0, rect1, text0, rect2);

        Duration sec0 = Duration.seconds(STAGE_CLEAR_UI_ANIMATION_DURATION);

        ScaleTransition st0 = new ScaleTransition(sec0, rect0);
        st0.setFromY(0.1D);
        st0.setToY(1.0D);
        st0.setInterpolator(Interpolator.EASE_IN);
        st0.play();

        ScaleTransition st1 = new ScaleTransition(sec0, rect1);
        st1.setFromY(0.1D);
        st1.setToY(1.0D);
        st1.setInterpolator(Interpolator.EASE_IN);
        st1.play();

        var entity1 = entityBuilder().view(rect1).at(0,0).buildAndAttach();

        ScaleTransition st3 = new ScaleTransition(sec0, text0);
        st3.setFromX(1.0D);
        st3.setToX(2.0D);
        st3.setFromY(1.0D);
        st3.setToY(2.0D);
        st3.setInterpolator(Interpolator.EASE_BOTH);
        st3.setOnFinished((e) -> {
            runOnce(() -> {
                getGameScene().getContentRoot().getChildren().removeAll(rect0, rect1, text0, rect2);
                getGameWorld().removeEntity(entity1);
                updateBoardBlocks();
                Application.updateGameTimestamp();
                GAME_STATUS = 2;
            }, sec0.multiply(0.20D));
        });

        ScaleTransition st2_0 = new ScaleTransition(sec0.multiply(2.0D), rect2);
        st2_0.setDelay(sec0);
        st2_0.setFromX(0.1D);
        st2_0.setToX(1.0D);
        st2_0.setInterpolator(Interpolator.EASE_IN);
        st2_0.setOnFinished(e -> {
            runOnce(() -> {
                text0.setText("GO!");
                st3.play();
            }, sec0.multiply(6.0D));
        });
        st2_0.play();
        runOnce(() -> {
            rect2.setVisible(true);
            text0.setVisible(true);
        }, sec0);
        animationBuilder().duration(sec0).delay(sec0).fade(rect2).from(0.0D).to(1.0D).buildAndPlay();
        animationBuilder().duration(sec0).delay(sec0.multiply(2.0D)).fade(rect2).from(1.0D).to(0.0D).buildAndPlay();

        ScaleTransition st4 = new ScaleTransition(sec0, text0);
        st4.setDelay(sec0);
        st4.setFromX(2.0D);
        st4.setToX(1.0D);
        st4.setFromY(2.0D);
        st4.setToY(1.0D);
        st4.setInterpolator(Interpolator.EASE_OUT);
        st4.play();

        var emitter = ParticleEmitters.newSparkEmitter();
        emitter.setMaxEmissions(10);
        emitter.setColor(UI_COLORS.get(1));
        emitter.setNumParticles(30);
        emitter.setEmissionRate(1);
        emitter.setSize(1, 5);
        emitter.setScaleFunction(c -> FXGLMath.randomPoint2D().multiply(0.01));
        emitter.setExpireFunction(c -> Duration.seconds(random(0.25, 1.0)));
        emitter.setAccelerationFunction(() -> Point2D.ZERO);
        emitter.setVelocityFunction(c -> FXGLMath.randomPoint2D().multiply(random(25, 45)));
        emitter.setSpawnPointFunction((c) -> (new Point2D(STAGE_CLEAR_UI_X + random(0, STAGE_CLEAR_UI_WIDTH), STAGE_CLEAR_UI_Y + random(0, STAGE_CLEAR_UI_HEIGHT))));
        entity1.addComponent(new ParticleComponent(emitter));
    }

    public static void stageClearUI() {

        getGameWorld().getEntitiesByType(Types.OPERATOR).forEach(Entity::removeFromWorld);

        Rectangle rect0 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT, Color.TRANSPARENT);
        rect0.setX(STAGE_CLEAR_UI_X);
        rect0.setY(STAGE_CLEAR_UI_Y);
        rect0.setStrokeType(StrokeType.OUTSIDE);
        rect0.setStroke(UI_COLORS.get(0));
        rect0.setStrokeWidth(STAGE_CLEAR_UI_STROKE_WIDTH);

        Rectangle rect1 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT, UI_COLORS.get(0));
        rect1.setX(STAGE_CLEAR_UI_X);
        rect1.setY(STAGE_CLEAR_UI_Y);
        rect1.setStrokeType(StrokeType.INSIDE);
        rect1.setStroke(UI_COLORS.get(2));
        rect1.setStrokeWidth(STAGE_CLEAR_UI_STROKE_WIDTH);

        Text text0 = getUIFactoryService().newText("CLEAR", UI_COLORS.get(1), FontType.UI, STAGE_CLEAR_UI_FONT_SIZE);
        text0.setX(STAGE_CLEAR_UI_X);
        text0.setY(STAGE_CLEAR_UI_Y+STAGE_CLEAR_UI_HEIGHT/2.0D);
        text0.setWrappingWidth(STAGE_CLEAR_UI_WIDTH);
        text0.setTextOrigin(VPos.CENTER);
        text0.setTextAlignment(TextAlignment.CENTER);
        text0.setBoundsType(TextBoundsType.LOGICAL_VERTICAL_CENTER);
        text0.setVisible(false);

        Rectangle rect2 = new Rectangle(STAGE_CLEAR_UI_WIDTH, STAGE_CLEAR_UI_HEIGHT-STAGE_CLEAR_UI_STROKE_WIDTH*2.0D, UI_COLORS.get(0));
        Glow effect = new Glow();
        effect.setLevel(0.4D);
        rect2.setEffect(effect);
        rect2.setX(STAGE_CLEAR_UI_X);
        rect2.setY(STAGE_CLEAR_UI_Y+STAGE_CLEAR_UI_STROKE_WIDTH);
        rect2.setVisible(false);

        getGameScene().getContentRoot().getChildren().addAll(rect0, rect1, text0, rect2);

        Duration sec0 = Duration.seconds(STAGE_CLEAR_UI_ANIMATION_DURATION);

        ScaleTransition st0 = new ScaleTransition(sec0, rect0);
        st0.setFromY(0.1D);
        st0.setToY(1.0D);
        st0.setInterpolator(Interpolator.EASE_IN);
        st0.play();

        ScaleTransition st1 = new ScaleTransition(sec0, rect1);
        st1.setFromY(0.1D);
        st1.setToY(1.0D);
        st1.setInterpolator(Interpolator.EASE_IN);
        st1.play();

        var entity1 = entityBuilder().view(rect1).at(0,0).buildAndAttach();

        ScaleTransition st2_0 = new ScaleTransition(sec0, rect2);
        st2_0.setDelay(sec0);
        st2_0.setFromX(0.1D);
        st2_0.setToX(1.0D);
        st2_0.setInterpolator(Interpolator.EASE_IN);
        st2_0.setOnFinished(e -> {
            runOnce(() -> {
                fadeOut(() -> {
                    SCREEN_ID = 1;
                    getGameScene().getContentRoot().getChildren().removeAll(rect0, rect1, text0, rect2);
                    getGameWorld().removeEntity(entity1);
                    fadeIn();
                });
            }, sec0.multiply(4.0D));
        });
        st2_0.play();
        runOnce(() -> {
            rect2.setVisible(true);
            text0.setVisible(true);
        }, sec0);
        animationBuilder().duration(sec0).delay(sec0).fade(rect2).from(0.0D).to(1.0D).buildAndPlay();
        animationBuilder().duration(sec0).delay(sec0.multiply(2.0D)).fade(rect2).from(1.0D).to(0.0D).buildAndPlay();

        ScaleTransition st3 = new ScaleTransition(sec0, text0);
        st3.setDelay(sec0);
        st3.setFromX(2.0D);
        st3.setToX(1.0D);
        st3.setFromY(2.0D);
        st3.setToY(1.0D);
        st3.setInterpolator(Interpolator.EASE_OUT);
        st3.play();

        var emitter = ParticleEmitters.newSparkEmitter();
        emitter.setMaxEmissions(10);
        emitter.setColor(UI_COLORS.get(1));
        emitter.setNumParticles(30);
        emitter.setEmissionRate(1);
        emitter.setSize(1, 5);
        emitter.setScaleFunction(c -> FXGLMath.randomPoint2D().multiply(0.01));
        emitter.setExpireFunction(c -> Duration.seconds(random(0.25, 1.0)));
        emitter.setAccelerationFunction(() -> Point2D.ZERO);
        emitter.setVelocityFunction(c -> FXGLMath.randomPoint2D().multiply(random(25, 45)));
        emitter.setSpawnPointFunction((c) -> (new Point2D(STAGE_CLEAR_UI_X + random(0, STAGE_CLEAR_UI_WIDTH), STAGE_CLEAR_UI_Y + random(0, STAGE_CLEAR_UI_HEIGHT))));
        entity1.addComponent(new ParticleComponent(emitter));
    }

    public static Map<String, Object> getMapFromJson(String fileName) {
        String json = getJsonFileText(fileName);
        if (json != null) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                return (Map<String, Object>) mapper.readValue(json, Map.class);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static String getJsonFileText(String fileName) {
        FileReader fr = null;
        BufferedReader br = null;
        try {
            URL url = Application.class.getResource("assets/data/" + fileName);
            if (url == null) {
                System.err.println("Resource not found: assets/data/" + fileName);
                return null;
            }
            File file = new File(url.getPath());
            System.out.println("Reading JSON file: " +file.getAbsolutePath());
            if (!file.exists()) return null;
            fr = new FileReader(file);
            br = new BufferedReader(fr);

            String strLine;
            StringBuilder sbSentence = new StringBuilder();
            while ((strLine = br.readLine()) != null) {
                sbSentence.append(strLine);
            }
            return sbSentence.toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            try {
                if (br != null) {
                    br.close();
                }
                if (fr != null) {
                    fr.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void setCurrentStageInfo(Map<String, Object> stageInfo) {
        if (stageInfo.containsKey(TARGET_NUMBER_RANGE) && stageInfo.get(TARGET_NUMBER_RANGE) instanceof ArrayList<?> targetNumberRange) {
            CALC_TARGETS.clear();
            if (targetNumberRange.size() == 2) {
                if (targetNumberRange.get(0) instanceof Integer min && targetNumberRange.get(1) instanceof Integer max) {
                    for (int n = min; n <= max; n++) {
                        CALC_TARGETS.add((double) n);
                    }
                } else if (targetNumberRange.get(0) instanceof Double min && targetNumberRange.get(1) instanceof Double max) {
                    for (int n = (int) Math.nextUp(min); n <= max; n++) {
                        CALC_TARGETS.add((double) n);
                    }
                }
            } else {
                for (Object n : targetNumberRange) {
                    if (n instanceof Integer) {
                        CALC_TARGETS.add(((Integer) n).doubleValue());
                    } else if (n instanceof Double) {
                        CALC_TARGETS.add((Double) n);
                    }
                }
            }
        }

        if (stageInfo.containsKey(STAGE_NUMBER_RANGE) && stageInfo.get(STAGE_NUMBER_RANGE) instanceof ArrayList<?> stageNumberRange) {
            List<Integer> _stageNumberRange = (ArrayList<Integer>) stageNumberRange;
            BLOCK_NUMBERS.clear();
            if (_stageNumberRange.size() == 2) {
                int min = _stageNumberRange.get(0);
                int max = _stageNumberRange.get(1);
                for (int n = min; n <= max; n++) {
                    BLOCK_NUMBERS.add((double) n);
                }
            } else {
                for (Integer n : _stageNumberRange) {
                    BLOCK_NUMBERS.add(n.doubleValue());
                }
            }
        }

        if (stageInfo.containsKey(OPERATORS_ORDER) && stageInfo.get(OPERATORS_ORDER) instanceof ArrayList<?> operatorsOrder) {
            List<Integer> _operatorsOrder = (ArrayList<Integer>) operatorsOrder;
            if (_operatorsOrder.size() == 4) {
                OPERATORS = new int[4];
                for (int i = 0; i < 4; i++) {
                    OPERATORS[i] = _operatorsOrder.get(i);
                }
            }
        }

        if (stageInfo.containsKey(STAGE_NUMBER_RULE) && stageInfo.get(STAGE_NUMBER_RULE) instanceof Integer stageNumberRule) {
            STAGE_BLOCK_NUMBER_RULE = stageNumberRule;
        }

        if (stageInfo.containsKey(Stage.TARGET_NUMBER_RULE) && stageInfo.get(Stage.TARGET_NUMBER_RULE) instanceof Integer targetNumberRule) {
            Vars.TARGET_NUMBER_RULE = targetNumberRule;
        }

        if (stageInfo.containsKey(Stage.STAGE_COUNT) && stageInfo.get(Stage.STAGE_COUNT) instanceof Integer stageCount) {
            Vars.STAGE_COUNT = stageCount;
        }
        if (stageInfo.containsKey(Stage.STAGE_CLEAR_COUNT_MIN) && stageInfo.get(Stage.STAGE_CLEAR_COUNT_MIN) instanceof Integer stageClearCountMin) {
            Vars.STAGE_CLEAR_COUNT_MIN = stageClearCountMin;
        }

        if (stageInfo.containsKey(STAGE_TIME_LIMIT) && stageInfo.get(STAGE_TIME_LIMIT) instanceof Integer timeLimit) {
            Vars.TIMER_START = timeLimit;
        }
        if (stageInfo.containsKey(STAGE_MOVE_LIMIT) && stageInfo.get(STAGE_MOVE_LIMIT) instanceof Integer moveLimit) {
            Vars.MOVE_LIMIT = moveLimit;
        }

        GAME_STATUS = 0;
        TARGET_CLEAR_COUNT = 0;
        TARGET_NOW_COUNT = 0;
        Application.initAppVars();
    }

    public static void startGame(Map<String, Object> stageInfo) {
        if (stageInfo == null) return;
        setCurrentStageInfo(stageInfo);
        SCREEN_ID = 2;
    }

    public static void playSound(Sounds soundEnum) {
        URL url = Application.class.getResource("assets/sounds/"+soundEnum.getFileName());
        if (url == null) return;
        try {
            if (GAME_SOUNDS_PLAYING.containsKey(soundEnum) && !GAME_SOUNDS_PLAYING.get(soundEnum)) {
                System.out.println("Playing sound: " + soundEnum.getFileName());
                GAME_SOUNDS_PLAYING.put(soundEnum, true);
                var media = GAME_SOUNDS.get(soundEnum);
                MediaPlayer mediaPlayer = new MediaPlayer(media);
                mediaPlayer.currentTimeProperty().addListener((observable) -> {
                    if (GAME_SOUNDS_PLAYING.get(soundEnum) && (mediaPlayer.getCurrentTime().multiply(soundEnum.getNumber()).toMillis() >= mediaPlayer.getStopTime().toMillis())) {
                        GAME_SOUNDS_PLAYING.put(soundEnum, false);
                        System.out.println("Finished sound: " + soundEnum.getFileName());
                    }
                });
                mediaPlayer.play();
            }
        } catch (Exception e) {
            System.err.println("Error playing sound: " + soundEnum);
            e.printStackTrace();
        }
    }
}
