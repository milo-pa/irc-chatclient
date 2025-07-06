package chatclient;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import chatclient.scenes.ChatRoom;
import chatclient.scenes.Login;
import chatclient.scenes.Screen;
import chatclient.scenes.Servers;

import java.util.HashMap;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
	
	private static final Map<String, Screen> screens = new HashMap<>();
	private static final HttpClient httpClient;
	
	static {
		 httpClient = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NORMAL)
			.version(HttpClient.Version.HTTP_1_1)
			.connectTimeout(Duration.ofSeconds(10))
			.build();
	}
	
	public static String sendHTTPRequest(HttpRequest request) {
		HttpResponse<String> response;
		try {
			response = App.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException | InterruptedException e) {
			throw new RuntimeException(e.getMessage(), e);
		}
		System.out.println(response.body());
		return response.body();
	}
	
	public static void main(String[] args) {
		Application.launch(args);
	}
	
	@Override
	public void start(Stage primaryStage) {
		/*
		 * sets app wide css, can be changed or use custom CSS theme,
		 * check the app/src/resources/css for more themes.
		 */
		Application.setUserAgentStylesheet("css/cupertino-light.css");
		// create Login Scene
		Login loginScreen = new Login(primaryStage);
		// create Server Screen Scene
		Servers serverScreen = new Servers(primaryStage);
		// create Chat Room Scene
		ChatRoom cr = new ChatRoom(primaryStage);
		// add scenes to Map to easing switching.
		App.screens.put("login", loginScreen);
		App.screens.put("servers", serverScreen);
		App.screens.put("chatroom", cr);
		Scene login = new Scene(App.screens.get("login").build());
		primaryStage.setTitle("Chat Client");
		primaryStage.setScene(login);
		primaryStage.show();
	}
	
	public static Screen getScreen(String screenName) {
		return App.screens.get(screenName);
	}
}
