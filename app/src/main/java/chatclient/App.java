package chatclient;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;

import chatclient.controllers.Controller;

import java.util.HashMap;

import chatclient.network.ApiClient;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class App extends Application {
	
	private static final Map<String, Scene> scenes = new HashMap<>();
	private static final Map<String, Controller> controllers = new HashMap<>();
	
	public static void main(String[] args) {
		Application.launch(args);
	}
	
	@Override
	public void start(Stage primaryStage) throws IOException {
		Application.setUserAgentStylesheet("css/cupertino-light.css");
		
		primaryStage.getIcons().add(new Image("/icons/chatroom48.png"));
		
		ApiClient apiClient = new ApiClient();
		FXMLLoader loginLoader = loadFXML("scenes/Login.fxml", "login", primaryStage, apiClient);
		FXMLLoader serverLoader = loadFXML("scenes/Servers.fxml", "servers", primaryStage, apiClient);
		FXMLLoader chatRoomLoader = loadFXML("scenes/ChatRoom.fxml", "chatroom", primaryStage, apiClient);
		
		// preload scenes to map for easier switching
		scenes.put("login", new Scene(loginLoader.load(), 250, 170));
		scenes.put("servers", new Scene(serverLoader.load(), 800, 600));
		scenes.put("chatroom", new Scene(chatRoomLoader.load(), 800, 600));
		
		primaryStage.setTitle("Chat Client");
		primaryStage.setScene(getScene("login"));
		primaryStage.show();
	}
	
	public FXMLLoader loadFXML(String fxmlPath, String hashKey, Stage primaryStage, ApiClient apiClient) {
		FXMLLoader loader = new FXMLLoader(App.class.getClassLoader().getResource(fxmlPath));
		
		// Controller factory used in order to call the constructor with Stage argument and to store the controller
		// Controllers are stored in hashmap in order to enable preloading before switching scenes
		loader.setControllerFactory(type -> {
			try {
				@SuppressWarnings("unchecked")
				Constructor<? extends Controller> constructor =
						(Constructor<? extends Controller>) type.getDeclaredConstructor(
								Stage.class,
								ApiClient.class
						);
				Controller controller = constructor.newInstance(primaryStage, apiClient);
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
