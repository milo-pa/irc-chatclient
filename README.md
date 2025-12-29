## IRC Chat Client — Software Development (SFSU) Class Project

A lightweight desktop IRC-style chat client built as a class project for Software Development at San Francisco State University. This project demonstrates Java desktop application development, networked API and WebSocket integration, and modern UI design with JavaFX/FXML.

A functional chat client that authenticates with a backend API, lists chat rooms, allows creating/renaming/deleting rooms (via REST API), and connects to a WebSocket to send and receive real-time messages in a chat room.


### Highlights
- Java 21, JavaFX + FXML UI, Gradle build, HTTP API client (java.net.http + Gson), WebSocket real-time messaging (javax.websocket + Tyrus), thread-safe UI updates (Platform.runLater), scene/controller DI and preloading.
- Designed with clear separation between UI (FXML + controllers), networking (ApiClient for REST, WebSocket in ChatRoomController), and DTO/response classes (package chatclient.responses).

### How to run
1. Requirements:
	- Java 21 (or matching the Gradle toolchain)
	- Gradle (or use the included Gradle wrapper)
	- A running backend server that exposes the REST API and WebSocket endpoints.
2. Build and run from the `app` module:
	- `./gradlew :app:run`
	- Or run the project from an IDE
3. The client requires a running server (authentication + WebSocket). Without the server the UI will run but network features will be unavailable.

Note (for Macintoshers): the following benign error caused by the JavaFX library can be ignored  
`com.sun.glass.ui.mac.MacApplication lambda$waitForReactivation$6 WARNING: Timeout while waiting for app reactivation`

### Screenshots / Functional product photos
(Functional product requires the backend server to be running.)

Login

<img alt="Login" src="docs/images/login.png" width="300"/>

Servers (room list)

<img alt="Servers" src="docs/images/servers.png" width="500"/>

Servers — rename dialog

<img alt="Servers Rename" src="docs/images/servers-rename.png" width="500"/>

Chat room (live messages)

<img alt="Chat Room" src="docs/images/chat.png" width="500"/>

### Tools, languages, and libraries
- Language: Java (toolchain set to Java 21)
- Build: Gradle (application + javafx plugin)
- UI: JavaFX (FXML layouts in app/src/main/resources/scenes)
- JSON: Gson for parsing API/WebSocket payloads
- HTTP: java.net.http.HttpClient (used in ApiClient)
- WebSocket: javax.websocket API and Tyrus standalone client for runtime
- Packaging: executable jar configured via Gradle