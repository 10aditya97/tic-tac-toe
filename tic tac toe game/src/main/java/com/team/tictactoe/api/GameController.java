package com.team.tictactoe.api;

import com.team.tictactoe.game.GameSession;
import com.team.tictactoe.game.GameSessionRegistry;
import com.team.tictactoe.ws.GameStateBroadcaster;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GameController {

    private final GameSessionRegistry registry;
    private final GameStateBroadcaster broadcaster;

    public GameController(GameSessionRegistry registry, GameStateBroadcaster broadcaster) {
        this.registry = registry;
        this.broadcaster = broadcaster;
    }

    @PostMapping("/api/games")
    public ResponseEntity<CreateGameResponse> createGame() {
        GameSession session = registry.createGame();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateGameResponse(session.roomId(), session.tokenX()));
    }

    @PostMapping("/api/games/{roomId}/join")
    public JoinGameResponse joinGame(@PathVariable String roomId) {
        String tokenO = registry.joinGameAndGetTokenO(roomId);
        broadcaster.broadcast(roomId);
        return new JoinGameResponse(roomId, tokenO);
    }

    public record CreateGameResponse(String roomId, String playerToken) {}

    public record JoinGameResponse(String roomId, String playerToken) {}
}
