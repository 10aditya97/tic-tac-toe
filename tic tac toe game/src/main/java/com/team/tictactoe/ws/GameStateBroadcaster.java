package com.team.tictactoe.ws;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.team.tictactoe.game.GameSession;
import com.team.tictactoe.game.GameSessionRegistry;
import com.team.tictactoe.game.Mark;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class GameStateBroadcaster {

    private final GameSessionRegistry sessionRegistry;
    private final RoomConnections roomConnections;
    private final ObjectMapper objectMapper;

    public GameStateBroadcaster(
            GameSessionRegistry sessionRegistry,
            RoomConnections roomConnections,
            ObjectMapper objectMapper
    ) {
        this.sessionRegistry = sessionRegistry;
        this.roomConnections = roomConnections;
        this.objectMapper = objectMapper;
    }

    public void broadcast(String roomId) {
        GameSession game = sessionRegistry.require(roomId);
        roomConnections.forEachOpenInRoom(roomId, ws -> {
            Mark viewer = (Mark) ws.getAttributes().get("mark");
            if (viewer == null) {
                return;
            }
            try {
                String json = objectMapper.writeValueAsString(statePayload(game, viewer));
                ws.sendMessage(new TextMessage(json));
            } catch (IOException ignored) {
                // ignore
            }
        });
    }

    private Map<String, Object> statePayload(GameSession game, Mark yourMark) {
        GameSession.Snapshot snap = game.snapshotFor(yourMark);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", "STATE");
        m.put("roomId", snap.roomId());
        m.put("board", snap.board());
        m.put("status", snap.status().name());
        m.put("turn", snap.currentTurn() == null ? null : snap.currentTurn().name());
        m.put("winner", snap.winner() == null ? null : snap.winner().name());
        m.put("yourMark", snap.yourMark().name());
        return m;
    }
}
