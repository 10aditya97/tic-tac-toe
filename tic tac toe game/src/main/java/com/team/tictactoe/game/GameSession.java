package com.team.tictactoe.game;

import java.util.UUID;

/**
 * Mutable per-room state; all public methods are thread-safe.
 */
public final class GameSession {

    private final Object lock = new Object();
    private final String roomId;
    private final String tokenX;
    private String tokenO;
    private Board board = new Board();
    private MatchStatus status = MatchStatus.WAITING;
    private Mark currentTurn = Mark.X;

    public GameSession(String roomId, String tokenX) {
        this.roomId = roomId;
        this.tokenX = tokenX;
    }

    public String roomId() {
        return roomId;
    }

    public String tokenX() {
        return tokenX;
    }

    public String tokenO() {
        return tokenO;
    }

    public boolean assignOIfWaiting(String tokenOValue) {
        synchronized (lock) {
            if (status != MatchStatus.WAITING || tokenO != null) {
                return false;
            }
            this.tokenO = tokenOValue;
            this.status = MatchStatus.PLAYING;
            this.currentTurn = Mark.X;
            return true;
        }
    }

    public Mark markForToken(String token) {
        if (tokenX.equals(token)) {
            return Mark.X;
        }
        if (tokenO != null && tokenO.equals(token)) {
            return Mark.O;
        }
        return null;
    }

    public MoveResult applyMove(Mark player, int cell) {
        synchronized (lock) {
            if (status != MatchStatus.PLAYING) {
                return MoveResult.error("Game is not in progress.");
            }
            if (player != currentTurn) {
                return MoveResult.error("Not your turn.");
            }
            if (!board.isCellEmpty(cell)) {
                return MoveResult.error("Cell is already taken.");
            }
            Board next = board.withMove(player, cell);
            if (next == null) {
                return MoveResult.error("Illegal move.");
            }
            board = next;
            MatchStatus after = board.outcomeAfter(player);
            if (after == MatchStatus.PLAYING) {
                currentTurn = player == Mark.X ? Mark.O : Mark.X;
                status = MatchStatus.PLAYING;
            } else {
                status = after;
            }
            return MoveResult.ok();
        }
    }

    public Snapshot snapshotFor(Mark viewerMark) {
        synchronized (lock) {
            return new Snapshot(
                    roomId,
                    board.snapshot(),
                    status,
                    status == MatchStatus.PLAYING ? currentTurn : null,
                    winnerFromStatus(status),
                    viewerMark
            );
        }
    }

    private static Mark winnerFromStatus(MatchStatus s) {
        return switch (s) {
            case X_WINS -> Mark.X;
            case O_WINS -> Mark.O;
            default -> null;
        };
    }

    public static String newRoomId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public static String newToken() {
        return UUID.randomUUID().toString();
    }

    public record Snapshot(
            String roomId,
            Mark[] board,
            MatchStatus status,
            Mark currentTurn,
            Mark winner,
            Mark yourMark
    ) {}

    public record MoveResult(boolean success, String message) {
        public static MoveResult ok() {
            return new MoveResult(true, null);
        }

        public static MoveResult error(String message) {
            return new MoveResult(false, message);
        }
    }
}
