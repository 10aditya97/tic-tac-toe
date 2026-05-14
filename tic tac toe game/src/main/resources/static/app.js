const $ = (id) => document.getElementById(id);

const screenHome = $("screen-home");
const screenGame = $("screen-game");
const homeError = $("home-error");
const gameStatus = $("game-status");
const gameRoom = $("game-room");
const bannerOffline = $("banner-offline");
const boardEl = $("board");

let ws = null;
let latestState = null;

function showHome() {
    screenHome.hidden = false;
    screenGame.hidden = true;
    teardownWs();
    history.replaceState(null, "", location.pathname + location.search);
}

function showGame(roomId) {
    screenHome.hidden = true;
    screenGame.hidden = false;
    gameRoom.textContent = roomId;
}

function setHomeError(msg) {
    if (!msg) {
        homeError.hidden = true;
        homeError.textContent = "";
    } else {
        homeError.hidden = false;
        homeError.textContent = msg;
    }
}

function parseHash() {
    const h = location.hash.replace(/^#/, "");
    const params = new URLSearchParams(h.startsWith("?") ? h : "?" + h);
    const room = params.get("room");
    const token = params.get("token");
    if (room && token) {
        return { room, token };
    }
    return null;
}

function goToGame(room, token) {
    const u = new URL(location.href);
    u.search = "";
    const q = new URLSearchParams({ room, token });
    u.hash = "#" + q.toString();
    history.replaceState(null, "", u.toString());
}

function buildBoard() {
    boardEl.innerHTML = "";
    for (let i = 0; i < 9; i++) {
        const btn = document.createElement("button");
        btn.type = "button";
        btn.className = "cell";
        btn.dataset.cell = String(i);
        btn.addEventListener("click", () => sendMove(i));
        boardEl.appendChild(btn);
    }
}

function teardownWs() {
    if (ws) {
        ws.onopen = ws.onclose = ws.onmessage = ws.onerror = null;
        try {
            ws.close();
        } catch (_) {
        }
        ws = null;
    }
    bannerOffline.hidden = true;
    latestState = null;
}

function connectWs(room, token) {
    teardownWs();
    const proto = location.protocol === "https:" ? "wss:" : "ws:";
    const url = `${proto}//${location.host}/ws/game?roomId=${encodeURIComponent(room)}&token=${encodeURIComponent(token)}`;
    ws = new WebSocket(url);
    bannerOffline.hidden = true;

    ws.onmessage = (ev) => {
        let data;
        try {
            data = JSON.parse(ev.data);
        } catch {
            return;
        }
        if (data.type === "ERROR") {
            gameStatus.textContent = data.message || "Error";
            return;
        }
        if (data.type === "STATE") {
            latestState = data;
            renderState(data);
        }
    };

    ws.onclose = () => {
        bannerOffline.hidden = false;
    };

    ws.onerror = () => {
        bannerOffline.hidden = false;
    };
}

function sendMove(cell) {
    if (!ws || ws.readyState !== WebSocket.OPEN) {
        return;
    }
    if (!latestState || latestState.status !== "PLAYING") {
        return;
    }
    if (latestState.turn !== latestState.yourMark) {
        return;
    }
    ws.send(JSON.stringify({ type: "MOVE", cell }));
}

function renderState(s) {
    const cells = boardEl.querySelectorAll(".cell");
    for (let i = 0; i < 9; i++) {
        const btn = cells[i];
        const v = s.board[i];
        btn.textContent = v == null ? "" : v;
        btn.classList.remove("mark-X", "mark-O", "interactive");
        if (v === "X") {
            btn.classList.add("mark-X");
        } else if (v === "O") {
            btn.classList.add("mark-O");
        }
        const myTurn = s.status === "PLAYING" && s.turn === s.yourMark;
        const empty = v == null;
        const playable = myTurn && empty;
        btn.disabled = !playable;
        if (playable) {
            btn.classList.add("interactive");
        }
    }

    if (s.status === "WAITING") {
        gameStatus.textContent = "Waiting for opponent to join…";
    } else if (s.status === "PLAYING") {
        gameStatus.textContent =
            s.turn === s.yourMark ? "Your turn (" + s.yourMark + ")." : "Opponent's turn (" + s.turn + ").";
    } else if (s.status === "DRAW") {
        gameStatus.textContent = "Draw.";
    } else if (s.status === "X_WINS" || s.status === "O_WINS") {
        const w = s.winner || (s.status === "X_WINS" ? "X" : "O");
        gameStatus.textContent = w === s.yourMark ? "You win!" : "Opponent wins.";
    } else {
        gameStatus.textContent = s.status;
    }
}

async function apiCreate() {
    const res = await fetch("/api/games", { method: "POST" });
    if (!res.ok) {
        throw new Error("Could not create game.");
    }
    return res.json();
}

async function apiJoin(roomId) {
    const res = await fetch(`/api/games/${encodeURIComponent(roomId)}/join`, { method: "POST" });
    if (res.status === 404) {
        throw new Error("Room not found.");
    }
    if (res.status === 409) {
        throw new Error("Room is full or already started.");
    }
    if (!res.ok) {
        throw new Error("Could not join game.");
    }
    return res.json();
}

function inviteUrlForRoom(roomId) {
    const u = new URL(location.href);
    u.hash = "";
    u.search = "";
    u.searchParams.set("join", roomId);
    return u.toString();
}

async function tryJoinFromQuery() {
    const params = new URLSearchParams(location.search);
    const joinRoom = params.get("join");
    if (!joinRoom) {
        return;
    }
    setHomeError("");
    try {
        const body = await apiJoin(joinRoom.trim());
        goToGame(body.roomId, body.playerToken);
    } catch (e) {
        setHomeError(e.message || String(e));
        const u = new URL(location.href);
        u.searchParams.delete("join");
        history.replaceState(null, "", u.pathname + u.search);
    }
}

function initFromHash() {
    const parsed = parseHash();
    if (parsed) {
        showGame(parsed.room);
        buildBoard();
        connectWs(parsed.room, parsed.token);
        gameStatus.textContent = "Connecting…";
        return;
    }
    showHome();
}

window.addEventListener("hashchange", () => {
    initFromHash();
});

$("btn-create").addEventListener("click", async () => {
    setHomeError("");
    try {
        const body = await apiCreate();
        goToGame(body.roomId, body.playerToken);
    } catch (e) {
        setHomeError(e.message || String(e));
    }
});

$("form-join").addEventListener("submit", async (ev) => {
    ev.preventDefault();
    const room = $("input-room").value.trim();
    if (!room) {
        setHomeError("Enter a room ID.");
        return;
    }
    setHomeError("");
    try {
        const body = await apiJoin(room);
        goToGame(body.roomId, body.playerToken);
    } catch (e) {
        setHomeError(e.message || String(e));
    }
});

$("btn-copy").addEventListener("click", async () => {
    const room = gameRoom.textContent.trim();
    if (!room) {
        return;
    }
    const text = inviteUrlForRoom(room);
    try {
        await navigator.clipboard.writeText(text);
        gameStatus.textContent = "Invite link copied.";
        if (latestState) {
            renderState(latestState);
        }
    } catch {
        gameStatus.textContent = "Copy failed — share room ID manually.";
    }
});

$("btn-back").addEventListener("click", () => {
    showHome();
});

$("btn-new").addEventListener("click", () => {
    showHome();
    $("input-room").value = "";
});

buildBoard();
tryJoinFromQuery().finally(() => {
    initFromHash();
});
