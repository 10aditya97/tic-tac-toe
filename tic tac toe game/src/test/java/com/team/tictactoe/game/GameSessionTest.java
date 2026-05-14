package com.team.tictactoe.game;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GameSessionTest {

    @Test
    void waitingUntilOJoins() {
        GameSession g = new GameSession("room1", "tx");
        assertThat(g.snapshotFor(Mark.X).status()).isEqualTo(MatchStatus.WAITING);
    }

    @Test
    void playingAfterOAssigned() {
        GameSession g = new GameSession("room1", "tx");
        assertThat(g.assignOIfWaiting("to")).isTrue();
        assertThat(g.snapshotFor(Mark.X).status()).isEqualTo(MatchStatus.PLAYING);
        assertThat(g.snapshotFor(Mark.X).currentTurn()).isEqualTo(Mark.X);
    }

    @Test
    void cannotJoinTwice() {
        GameSession g = new GameSession("room1", "tx");
        assertThat(g.assignOIfWaiting("to")).isTrue();
        assertThat(g.assignOIfWaiting("to2")).isFalse();
    }

    @Test
    void wrongTurnRejected() {
        GameSession g = new GameSession("room1", "tx");
        g.assignOIfWaiting("to");
        assertThat(g.applyMove(Mark.O, 4).success()).isFalse();
        assertThat(g.applyMove(Mark.X, 4).success()).isTrue();
        assertThat(g.applyMove(Mark.X, 5).success()).isFalse();
    }

    @Test
    void winStopsPlay() {
        GameSession g = new GameSession("room1", "tx");
        g.assignOIfWaiting("to");
        g.applyMove(Mark.X, 0);
        g.applyMove(Mark.O, 3);
        g.applyMove(Mark.X, 1);
        g.applyMove(Mark.O, 4);
        g.applyMove(Mark.X, 2);
        assertThat(g.snapshotFor(Mark.X).status()).isEqualTo(MatchStatus.X_WINS);
        assertThat(g.applyMove(Mark.O, 5).success()).isFalse();
    }
}
