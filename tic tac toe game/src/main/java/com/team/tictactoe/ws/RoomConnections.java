package com.team.tictactoe.ws;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

@Component
public class RoomConnections {

    private final ConcurrentHashMap<String, Set<WebSocketSession>> roomToSessions = new ConcurrentHashMap<>();

    public void add(String roomId, WebSocketSession session) {
        roomToSessions.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void remove(WebSocketSession session) {
        String roomId = (String) session.getAttributes().get("roomId");
        if (roomId == null) {
            return;
        }
        Set<WebSocketSession> set = roomToSessions.get(roomId);
        if (set != null) {
            set.remove(session);
            if (set.isEmpty()) {
                roomToSessions.remove(roomId, set);
            }
        }
    }

    public void forEachOpenInRoom(String roomId, Consumer<WebSocketSession> action) {
        Set<WebSocketSession> set = roomToSessions.get(roomId);
        if (set == null) {
            return;
        }
        for (WebSocketSession s : new HashSet<>(set)) {
            if (s.isOpen()) {
                action.accept(s);
            }
        }
    }
}
