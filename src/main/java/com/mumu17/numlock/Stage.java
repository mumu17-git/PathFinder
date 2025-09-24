package com.mumu17.numlock;

import javafx.geometry.Point2D;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static com.almasb.fxgl.dsl.FXGL.*;
import static com.mumu17.numlock.Vars.*;

public class Stage {

    public static final String STAGE_TITLE = "stageTitle";
    public static final String STAGE_DESCRIPTION = "stageDescription";
    public static final String IS_AVAILABLE = "isAvailable";
    public static final String STAGE_TIME_LIMIT = "stageTimeLimit";
    public static final String STAGE_MOVE_LIMIT = "stageMoveLimit";
    public static final String STAGE_NUMBER_RANGE = "stageNumberRange";
    public static final String TARGET_NUMBER_RANGE = "targetNumberRange";
    public static final String STAGE_NUMBER_RULE = "stageNumberRule";
    public static final String TARGET_NUMBER_RULE = "targetNumberRule";
    public static final String STAGE_COUNT = "stageCount";
    public static final String STAGE_CLEAR_COUNT_MIN = "stageClearCountMin";
    public static final String OPERATORS_ORDER = "operatorsOrder";

    public static int[] selectedStage = {-1, -1};

    public static Map<String, Object>[][] getStageMap() {
        Object stageMapObject = geto(STAGE_MAP);
        if (stageMapObject instanceof Object[][] sm) {
            Map<String, Object>[][] stageMap = new HashMap[sm.length][sm[0].length];
            for (int i = 0; i < sm.length; i++) {
                for (int j = 0; j < sm[i].length; j++) {
                    if (sm[i][j] instanceof Map<?, ?> map) {
                        stageMap[i][j] = (Map<String, Object>) map;
                    }
                }
            }
            return stageMap;
        }
        return null;
    }

    public static int[] getSelectedStagePos(Point2D entityPos) {
        Map<String, Object>[][] stageMap = getStageMap();
        if (entityPos != null && stageMap != null) {
            double ex = entityPos.getX();
            double ey = entityPos.getY();
            for (int i = 0; i < stageMap.length; i++) {
                for (int j = 0; j < stageMap[i].length; j++) {
                    double sx = MAP_OFFSET_X + j * (MAP_BLOCK_SIZE_W + MAP_BLOCK_MARGIN);
                    double sy = MAP_OFFSET_Y + i * (MAP_BLOCK_SIZE_H + MAP_BLOCK_MARGIN);
                    if (ex >= sx && ex <= sx + MAP_BLOCK_SIZE_W && ey >= sy && ey <= sy + MAP_BLOCK_SIZE_H) {
                        return new int[]{i, j};
                    }
                }
            }
        }
        return null;
    }

    public static String stageInfoToString(Map<String, Object> stageInfo) {
        if (stageInfo != null) {
            StringBuilder sb = new StringBuilder();
            String[] stageNumberRange = null;
            if (stageInfo.getOrDefault(STAGE_NUMBER_RANGE, null) != null) {
                List<Integer> _stageNumberRange = (ArrayList<Integer>) stageInfo.get(STAGE_NUMBER_RANGE);
                stageNumberRange = new String[_stageNumberRange.size()];
                int idx = 0;
                for (Integer n : _stageNumberRange) {
                    stageNumberRange[idx] = String.valueOf(n);
                    idx++;
                }
            }
            ArrayList<Integer> operatorsOrder;
            String[] DIRECTION = {"UP", "RIGHT", "DOWN", "LEFT"};
            Map<String, String> operatorsData = new HashMap<>(Map.of(
                    DIRECTION[1], "",
                    DIRECTION[2], "",
                    DIRECTION[3],"",
                    DIRECTION[0], ""
            ));
            if (stageInfo.getOrDefault(OPERATORS_ORDER, null) != null) {
                operatorsOrder = (ArrayList<Integer>) stageInfo.get(OPERATORS_ORDER);
                AtomicInteger i = new AtomicInteger(0);
                operatorsOrder.stream().map((op) -> OPERATOR_SYMBOLS.getOrDefault(op, "?")).forEach((symbol) -> {
                    operatorsData.put(DIRECTION[i.getAndIncrement()], symbol);
                });
            }
            StringBuilder operatorDirection = new StringBuilder();
            for (String dir : DIRECTION) {
                operatorDirection.append(dir).append(": ").append(operatorsData.get(dir));
                if (!Objects.equals(dir, DIRECTION[DIRECTION.length - 1])) {
                    operatorDirection.append(", ");
                }
            }
            sb.append(stageInfo.getOrDefault(STAGE_TITLE, "N/A")).append("\n\n\n");
            sb.append(stageInfo.getOrDefault(STAGE_DESCRIPTION, "N/A")).append("\n\n");
            sb.append("制限時間 ").append(stageInfo.getOrDefault(STAGE_TIME_LIMIT, "N/A")).append("秒").append("\n");
            sb.append("最大接続数 ").append(stageInfo.getOrDefault(STAGE_MOVE_LIMIT, "N/A")).append("個").append("\n");
            sb.append("盤面上の数値 ").append(stageNumberRange == null ? "" :stageNumberRange.length == 2 ? stageNumberRange[0] + " ~ " + stageNumberRange[1] : String.join(", ", stageNumberRange)).append("\n");
            sb.append("クリア条件 ").append(stageInfo.getOrDefault(STAGE_CLEAR_COUNT_MIN, "N/A")).append("個の目標を達成").append("\n");
            sb.append("演算記号の配置 ").append(operatorDirection).append("\n");
            return sb.toString();
        }
        return "No stage information available.";

    }
}
