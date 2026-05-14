# Team Tic Tac Toe

Browser-based tic tac toe with **real-time two-player** matches. The server is a single Spring Boot application: REST for room create/join and WebSockets for moves and state.

## Requirements

- **JDK 21** (or compatible) on the machine that runs the server
- No global Maven install required if you use the included wrapper (`mvnw.cmd` on Windows, `mvnw` on Unix)

## Build

From this directory:

```powershell
$env:JAVA_HOME = "C:\Path\To\jdk-21"   # if not already set
.\mvnw.cmd clean package
```

The runnable JAR is `target/tic-tac-toe-1.0.0-SNAPSHOT.jar`.

## Run (team URL on your LAN)

```powershell
$env:JAVA_HOME = "C:\Path\To\jdk-21"
java -jar target/tic-tac-toe-1.0.0-SNAPSHOT.jar
```

Default listen address is **all interfaces** (`0.0.0.0`) on port **8080** (see `src/main/resources/application.properties`). Share with teammates:

`http://<server-hostname-or-ip>:8080/`

**Windows firewall:** allow inbound TCP on the chosen port for other machines on the network.

### Change port or bind address

Override Spring Boot properties, for example:

```powershell
java -jar target/tic-tac-toe-1.0.0-SNAPSHOT.jar --server.port=9090
```

## How to play

1. **Player X:** open the app in a browser, click **Create game**. The address bar will show a `#room=...&token=...` fragment; keep this tab (it is your private token).
2. **Player X:** click **Copy invite link** and send it to **Player O**. The link uses `?join=<roomId>` so O can open it in a new browser (or device); the app will call join and attach O’s token.
3. **Player O:** can also use **Join game** and paste the room id manually.
4. Moves sync over **WebSocket** (`/ws/game`). The server validates turns, occupancy, and game-over state.

## Development

```powershell
.\mvnw.cmd spring-boot:run
```

Then browse to `http://localhost:8080/`.

## HTTPS and WebSockets behind a reverse proxy

If you terminate TLS at a reverse proxy, expose the app over HTTPS and ensure the proxy **supports WebSocket upgrade** (`Upgrade` and `Connection` headers). The browser will use `wss://` automatically when the page is served over `https://`.

## Project layout

| Area | Location |
|------|----------|
| REST API | `src/main/java/com/team/tictactoe/api/` |
| WebSocket | `src/main/java/com/team/tictactoe/ws/` |
| Game rules | `src/main/java/com/team/tictactoe/game/` |
| UI | `src/main/resources/static/` |

## Tests

```powershell
.\mvnw.cmd test
```

## Push to GitHub

Do this on your PC (install [Git for Windows](https://git-scm.com/download/win) if `git` is not recognized).

1. **Create an empty repository** on GitHub (no README/license if you want a clean first push):  
   GitHub → **New repository** → choose a name (e.g. `tic-tac-toe`) → **Create repository**.

2. **In PowerShell**, from this project folder:

```powershell
cd "d:\Practice\Java\tic tac toe game"

git init
git add .
git commit -m "Initial commit: Spring Boot tic tac toe with WebSocket multiplayer"

git branch -M main
git remote add origin https://github.com/YOUR_USERNAME/YOUR_REPO.git
git push -u origin main
```

Replace `YOUR_USERNAME` and `YOUR_REPO` with your GitHub username and repository name.

3. **Authentication:** GitHub no longer accepts account passwords for `git push`. Use one of:
   - **HTTPS:** a [Personal Access Token (classic)](https://github.com/settings/tokens) with `repo` scope when Git asks for a password, or sign in via **Git Credential Manager** (bundled with Git for Windows); or  
   - **SSH:** add an SSH key in GitHub settings, then use  
     `git remote add origin git@github.com:YOUR_USERNAME/YOUR_REPO.git` instead of the HTTPS URL.

After the first successful `git push`, your code will be on GitHub.
