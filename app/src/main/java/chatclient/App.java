package chatclient;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import chatclient.controllers.ChatRoomController;
import chatclient.controllers.Controller;
import chatclient.controllers.LoginController;
import chatclient.controllers.ServersController;
import chatclient.scenes.ChatRoom;
import chatclient.scenes.Screen;

import java.util.HashMap;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {
	
	private static final Map<String, Scene> scenes = new HashMap<>();
	private static final Map<String, Controller> controllers = new HashMap<>();
	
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
//		System.out.println(response.body());
		return response.body();
	}
	
	public static void main(String[] args) {
		Application.launch(args);
	}
	
	@Override
	public void start(Stage primaryStage) throws IOException {
		Application.setUserAgentStylesheet("css/cupertino-light.css");
		
		primaryStage.getIcons().add(new Image("/icons/chatroom96.png"));
		
		FXMLLoader loginLoader = loadFXML("scenes/Login.fxml", primaryStage, "login");
		FXMLLoader serverLoader = loadFXML("scenes/Servers.fxml", primaryStage, "servers");
		FXMLLoader chatRoomLoader = loadFXML("scenes/ChatRoom.fxml", primaryStage, "chatroom");
		
		// preload scenes to map for easier switching
		scenes.put("login", new Scene(loginLoader.load(), 250, 170));
		scenes.put("servers", new Scene(serverLoader.load()));
		scenes.put("chatroom", new Scene(chatRoomLoader.load()));
		
		primaryStage.setTitle("Chat Client");
		primaryStage.setScene(getScene("login"));
		primaryStage.show();
	}
	
	public FXMLLoader loadFXML(String fxmlPath, Stage primaryStage, String hashKey) {
		FXMLLoader loader = new FXMLLoader(App.class.getClassLoader().getResource(fxmlPath));
		
		// Controller factory used in order to call the constructor with Stage argument and to store the controller
		// Controllers are stored in hashmap in order to enable preloading before switching scenes
		loader.setControllerFactory(type -> {
			try {
				@SuppressWarnings("unchecked")
				Constructor<? extends Controller> constructor = (Constructor<? extends Controller>) type.getDeclaredConstructor(Stage.class);
				Controller controller = constructor.newInstance(primaryStage);
				controllers.put(hashKey, controller);
				return controller;
			} catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
					 InvocationTargetException e) {
				throw new RuntimeException("Could not load fxml and controller", e);
			}
		});
		
		return loader;
	}
	
	public static Scene getScene(String screenName) {
		return App.scenes.get(screenName);
	}
	
	public static Controller getController(String controllerName) {
		return App.controllers.get(controllerName);
	}
}
