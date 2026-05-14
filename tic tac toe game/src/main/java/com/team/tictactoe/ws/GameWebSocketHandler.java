package com.team.tictactoe.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.team.tictactoe.game.GameSession;
import com.team.tictactoe.game.GameSessionRegistry;
import com.team.tictactoe.game.Mark;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GameWebSocketHandler extends TextWebSocketHandler {

    private final GameSessionRegistry sessionRegistry;
    private final RoomConnections roomConnections;
    private final GameStateBroadcaster broadcaster;
    private final ObjectMapper objectMapper;

    public GameWebSocketHandler(
            GameSessionRegistry sessionRegistry,
            RoomConnections roomConnections,
            GameStateBroadcaster broadcaster,
            ObjectMapper objectMapper
    ) {
        this.sessionRegistry = sessionRegistry;
        this.roomConnections = roomConnections;
        this.broadcaster = broadcaster;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        URI uri = session.getUri();
        if (uri == null) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        String roomId = firstQuery(uri, "roomId");
        String token = firstQuery(uri, "token");
        if (roomId == null || token == null) {
            session.close(CloseStatus.BAD_DATA.withReason("roomId and token are required"));
            return;
        }
        GameSession game;
        try {
            game = sessionRegistry.require(roomId);
        } catch (Exception e) {
            session.close(CloseStatus.BAD_DATA.withReason("Room not found"));
            return;
        }
        Mark mark = game.markForToken(token);
        if (mark == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Invalid token"));
            return;
        }
        session.getAttributes().put("roomId", roomId);
        session.getAttributes().put("mark", mark);
        roomConnections.add(roomId, session);
        broadcaster.broadcast(roomId);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String roomId = (String) session.getAttributes().get("roomId");
        Mark mark = (Mark) session.getAttributes().get("mark");
        if (roomId == null || mark == null) {
            return;
        }
        JsonNode root = objectMapper.readTree(message.getPayload());
        String type = root.path("type").asText("");
        if (!"MOVE".equals(type)) {
            sendError(session, "Unknown message type.");
            return;
        }
        if (!root.hasNonNull("cell") || !root.get("cell").isIntegralNumber()) {
            sendError(session, "Missing or invalid cell.");
            return;
        }
        int cell = root.get("cell").asInt();
        if (cell < 0 || cell > 8) {
            sendError(session, "Cell must be 0..8.");
            return;
        }
        GameSession game = sessionRegistry.require(roomId);
        GameSession.MoveResult result = game.applyMove(mark, cell);
        if (!result.success()) {
            sendError(session, result.message());
            return;
        }
        broadcaster.broadcast(roomId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        roomConnections.remove(session);
        String roomId = (String) session.getAttributes().get("roomId");
        if (roomId != null) {
            broadcaster.broadcast(roomId);
        }
    }

    private void sendError(WebSocketSession session, String message) throws IOException {
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("type", "ERROR");
        err.put("message", message);
        session.sendMessage(new TextMessage(objectMapper.writeValueAsString(err)));
    }

    private static String firstQuery(URI uri, String name) {
        List<String> values = UriComponentsBuilder.fromUri(uri).build().getQueryParams().get(name);
        if (values == null || values.isEmpty()) {
            return null;
        }
        return values.getFirst();
    }
}
