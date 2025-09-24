package com.mumu17.numlock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.almasb.fxgl.dsl.FXGL.geto;
import static com.almasb.fxgl.dsl.FXGL.set;

import static com.mumu17.numlock.Block.*;
import static com.mumu17.numlock.Util.*;
import static com.mumu17.numlock.Vars.*;
import static com.mumu17.numlock.Status.*;

public class Board {

    public static int[][] getBoard() {
        Object board = geto(BOARD);
        if (board instanceof int[][] bs) {
            return bs;
        }
        return null;
    }

    public static Status[][] getBoardState() {
        Object boardState = geto(BOARD_STATE);
        if (boardState instanceof Status[][] bs) {
            return bs;
        }
        return null;
    }

    public static void setBoardState(Object[][] bs) {
        set(BOARD_STATE, bs);
    }

    public static void setToBoard(int i, int j, int val) {
        Object board = geto(BOARD);
        if (board instanceof int[][] b) {
            b[i][j] = val;
            set(BOARD, b);
        }
    }

    public static void setToBoardState(int i, int j, Status val) {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            boardState[i][j] = val;
            setBoardState(boardState);
        }
    }

    public static boolean isAdjacent(int[] a, int[] b) {
        return getAdjacentOperator(a, b) != -1;
    }

    public static int getAdjacentOperator(int[] a, int[] b) {
        int dir = getAdjacentDirection(a, b);
        if (dir != -1) {
            return OPERATORS[dir];
        }
        return -1;
    }

    public static int getAdjacentDirection(int[] a, int[] b) {
        if (a.length != 2 || b.length != 2) {
            return -1;
        }
        int dx = a[1] - b[1];
        int dy = a[0] - b[0];
        if (dx == 1 && dy == 0) return 0;  // right
        if (dx == 0 && dy == 1) return 1;  // down
        if (dx == -1 && dy == 0) return 2; // left
        if (dx == 0 && dy == -1) return 3; // up
        return -1; // not adjacent
    }

    public static List<Integer> getHideDirections(int[] pos, List<int[]> highlights) {
        List<Integer> directions = new ArrayList<>(List.of());
        for (int[] highlight : highlights) {
            int dir = getAdjacentDirection(highlight, pos);
            if (dir != -1) {
                directions.add(dir);
            } else if (isBoardEdge(pos)) {
                directions.addAll(getBoardEdgeDirections(pos));
            }
        }
        return directions;
    }

    public static List<Integer> getBoardEdgeDirections(int[] pos) {
        List<Integer> directions = new ArrayList<>(List.of());
        if (pos[0] == 0) directions.add(3); // top edge
        if (pos[0] == BOARD_SIZE_H - 1) directions.add(1); // bottom edge
        if (pos[1] == 0) directions.add(2); // left edge
        if (pos[1] == BOARD_SIZE_W - 1) directions.add(0); // right edge
        return directions;
    }

    public static boolean isBoardEdge(int[] pos) {
        List<Integer> boardEdgeDirections = getBoardEdgeDirections(pos);
        return !boardEdgeDirections.isEmpty();
    }

    public static List<Integer> getHideOperatorIndexList(int[] pos, List<int[]> highlights) {
        return getHideDirections(pos, highlights);
    }

    public static void removeBlock(int i, int j) {
        setToBoard(i, j, 0);
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            boardState[i][j] = new Status();
            setBoardState(boardState);
        }
    }

    public static void updateBoardBlocks() {
        drop();
        release();
    }

    public static void drop() {
        for (int j = 0; j < BOARD_SIZE_W; j++) {
            for (int i = BOARD_SIZE_H - 1; i > 0; i--) {
                for (int c = 1; i - c >= 0;) {
                    if (getBlockNumber(i, j) == 0 && getBlockNumber(i - c, j) != 0) {
                        Status[][] boardState = getBoardState();
                        if (boardState != null) {
                            setToBoard(i, j, getBlockNumber(i - c, j));
                            setToBoard(i - c, j, 0);
                            setToBoardState(i, j, boardState[i - c][j]);
                            setToBoardState(i - c, j, new Status());
                            setAllBlockState(i, j, Map.of(
                                    Names.droppedAnimation, c,
                                    Names.isSparkParticle, true,
                                    Names.isAnimating, false
                            ));
                            break;
                        }
                    } else {
                        c++;
                    }
                }
            }
        }
    }

    public static void release() {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            for (int j = 0; j < BOARD_SIZE_W; j++) {
                int a = 1;
                for (int i = BOARD_SIZE_H - 1; i >= 0; i--) {
                    if (getBlockNumber(i, j) == 0) {
                        int newNum = getNewBlockNumber(STAGE_BLOCK_NUMBER_RULE);
                        setToBoard(i, j, newNum);
                        setToBoardState(i, j, new Status());
                        double delay = (double) DROPPED_BLOCK_ANIMATION_DURATION / (double) (i+a) * (double) (a-1);
                        setAllBlockState(i, j, Map.of(
                                Names.droppedAnimation, i + 1,
                                Names.droppedAnimationDelay, delay,
                                Names.isAnimating, false,
                                Names.isVisible, delay <= 0.0D
                        ));
                        a++;
                    }
                }
            }
        }
    }

    public static int getNewBlockNumber(int rule) {
        int index = getNewBlockNumberIndex(rule);
        if (rule != 1 && (index < 0 || index >= BLOCK_NUMBERS.size())) {
            return 0;
        }
        return rule == 0 ? BLOCK_NUMBERS.get(index).intValue() : rule == 1 ? index : CALC_TARGETS.get(index).intValue();
    }

    public static int getNewBlockNumberIndex(int block_rule) {
        switch (block_rule) {
            case 0: return randomInt(0, BLOCK_NUMBERS.size() - 1);
            case 1: return TARGET_NOW_COUNT+1;
            case 2: return Application.lastTargetIndex;
            default: return 0;
        }
    }
}
