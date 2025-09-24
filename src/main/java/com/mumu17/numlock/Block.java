package com.mumu17.numlock;

import com.almasb.fxgl.entity.Entity;
import javafx.geometry.Point2D;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.mumu17.numlock.Board.*;
import static com.mumu17.numlock.Vars.*;

public class Block {

    public static Map<Enum<?>, Object> getAllBlockState(int i, int j) {
        Map<Enum<?>, Object> map = new HashMap<>();
        for (Status.Names name : Status.Names.values()) {
            Object val = getBlockState(i, j, name);
            if (val != null) {
                map.put(name, val);
            }
        }
        return map;
    }

    public static Object getBlockState(Status instance, Enum<?> e) {
        Class<?> cls = instance.getClass();
        if (Arrays.stream(cls.getFields()).anyMatch(f -> Objects.equals(f.getName(), e.name()))) {
            return getField(instance, e);
        }
        return null;
    }

    public static Object getBlockState(int i, int j, Enum<?> e) {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            if (boardState[i][j] != null) {
                Status instance = boardState[i][j];
                return getBlockState(instance, e);
            }
        }
        return null;
    }

    public static void setAllBlockState(int i, int j, Map<Enum<?>, Object> map) {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            if (boardState[i][j] != null) {
                Status status = boardState[i][j];
                for (Enum<?> e : map.keySet()) {
                    Object val = map.get(e);
                    setBlockState(status, i, j, e, val);
                }
            }
        }
    }

    public static void setBlockState(Status instance, int i, int j, Enum<?> e, Object val) {
        Class<?> cls = instance.getClass();
        if (Arrays.stream(cls.getFields()).anyMatch(f -> Objects.equals(f.getName(), e.name()))) {
            setField(instance, e, val, i, j);
        }
    }

    public static void setBlockState(int i, int j, Enum<?> e, Object val) {
        Status[][] boardState = getBoardState();
        if (boardState != null) {
            if (boardState[i][j] != null) {
                Status status = boardState[i][j];
                setBlockState(status, i, j, e, val);
            }
        }
    }

    public static int[] getBlockPos(Entity entity) {
        int j = (int) (((entity.getX() / entity.getScaleX()) - BOARD_OFFSET_X) / BLOCK_SIZE_W);
        int i = (int) (((entity.getY() / entity.getScaleY()) - BOARD_OFFSET_Y) / BLOCK_SIZE_H);
        return new int[]{i, j};
    }

    public static int getDirectionOfCursorOnBlock(Entity entity) {
        Point2D pos = Util.Input$getMousePosition();
        double dx = pos.getX() - entity.getX() - BLOCK_SIZE_W/2.0D;
        double dy = pos.getY() - entity.getY() - BLOCK_SIZE_H/2.0D;
        double angle = (Math.atan2(dy, dx)) % (2 * Math.PI);
        return ((int) Math.floor((angle + Math.PI / 4) / (Math.PI / 2)) + 4) % 4;
    }

    public static int getBlockNumber(int i, int j) {
        int[][] board = getBoard();
        if (board != null) {
            return board[i][j];
        }
        return 0;
    }
}
