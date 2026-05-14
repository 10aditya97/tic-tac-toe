package com.team.tictactoe.game;

import java.util.Arrays;
import java.util.Objects;

/**
 * Pure game rules: 3×3 grid, win and draw detection.
 */
public final class Board {

    private static final int[][] WIN_LINES = {
            {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
            {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
            {0, 4, 8}, {2, 4, 6}
    };

    private final Mark[] cells;

    public Board() {
        this.cells = new Mark[9];
    }

    private Board(Mark[] cells) {
        this.cells = Arrays.copyOf(cells, 9);
    }

    public Mark get(int index) {
        Objects.checkIndex(index, 9);
        return cells[index];
    }

    public boolean isCellEmpty(int index) {
        Objects.checkIndex(index, 9);
        return cells[index] == null;
    }

    /**
     * @return new board after placing mark, or null if cell occupied
     */
    public Board withMove(Mark mark, int index) {
        Objects.checkIndex(index, 9);
        if (cells[index] != null) {
            return null;
        }
        Mark[] next = Arrays.copyOf(cells, 9);
        next[index] = mark;
        return new Board(next);
    }

    public MatchStatus outcomeAfter(Mark lastPlaced) {
        for (int[] line : WIN_LINES) {
            Mark a = cells[line[0]];
            Mark b = cells[line[1]];
            Mark c = cells[line[2]];
            if (a != null && a == b && b == c) {
                return a == Mark.X ? MatchStatus.X_WINS : MatchStatus.O_WINS;
            }
        }
        for (Mark cell : cells) {
            if (cell == null) {
                return MatchStatus.PLAYING;
            }
        }
        return MatchStatus.DRAW;
    }

    public Mark[] snapshot() {
        return Arrays.copyOf(cells, 9);
    }
}
