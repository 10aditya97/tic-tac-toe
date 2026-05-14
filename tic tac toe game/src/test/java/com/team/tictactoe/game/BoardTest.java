package com.team.tictactoe.game;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BoardTest {

    @Test
    void emptyBoardPlaying() {
        Board b = new Board();
        assertThat(b.outcomeAfter(Mark.X)).isEqualTo(MatchStatus.PLAYING);
    }

    @Test
    void rowWinForX() {
        Board b = new Board()
                .withMove(Mark.X, 0)
                .withMove(Mark.O, 3)
                .withMove(Mark.X, 1)
                .withMove(Mark.O, 4)
                .withMove(Mark.X, 2);
        assertThat(b.outcomeAfter(Mark.X)).isEqualTo(MatchStatus.X_WINS);
    }

    @Test
    void diagonalWinForO() {
        Board b = new Board()
                .withMove(Mark.X, 1)
                .withMove(Mark.O, 0)
                .withMove(Mark.X, 2)
                .withMove(Mark.O, 4)
                .withMove(Mark.X, 3)
                .withMove(Mark.O, 8);
        assertThat(b.outcomeAfter(Mark.O)).isEqualTo(MatchStatus.O_WINS);
    }

    @Test
    void draw() {
        Board b = new Board()
                .withMove(Mark.X, 0)
                .withMove(Mark.O, 1)
                .withMove(Mark.X, 2)
                .withMove(Mark.O, 4)
                .withMove(Mark.X, 3)
                .withMove(Mark.O, 5)
                .withMove(Mark.X, 7)
                .withMove(Mark.O, 6)
                .withMove(Mark.X, 8);
        assertThat(b.outcomeAfter(Mark.X)).isEqualTo(MatchStatus.DRAW);
    }

    @Test
    void occupiedCellReturnsNull() {
        Board b = new Board().withMove(Mark.X, 4);
        assertThat(b.withMove(Mark.O, 4)).isNull();
    }
}
