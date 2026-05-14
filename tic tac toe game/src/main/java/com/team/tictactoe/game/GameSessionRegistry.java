package com.team.tictactoe.game;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class GameSessionRegistry {

    private final ConcurrentHashMap<String, GameSession> sessions = new ConcurrentHashMap<>();

    public GameSession createGame() {
        String roomId = GameSession.newRoomId();
        String tokenX = GameSession.newToken();
        GameSession session = new GameSession(roomId, tokenX);
        sessions.put(roomId, session);
        return session;
    }

    public GameSession require(String roomId) {
        GameSession s = sessions.get(roomId);
        if (s == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found.");
        }
        return s;
    }

    /** Returns the O token when join succeeds. */
    public String joinGameAndGetTokenO(String roomId) {
        GameSession session = require(roomId);
        String tokenO = GameSession.newToken();
        if (!session.assignOIfWaiting(tokenO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room is full or game already started.");
        }
        return tokenO;
    }
}
