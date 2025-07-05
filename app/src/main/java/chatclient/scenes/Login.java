package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.responses.LoginResponse;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class Login implements Screen {
	private Stage mainStage;
	private VBox root;
	public TextField usernameField;
	public PasswordField passwordField;
	
	public Login(Stage mainStage) {
		this.mainStage = mainStage;
	}
	
	/**
	 * Builds login Scene
	 * Should allow users to do the following:
	 *  -- enter username
	 *  -- enter password (passwords should be hidden)
	 *  -- button to try to log in
	 *  -- button to reset fields
	 */
	public Pane build() {
		this.root = new VBox();
		Label title = new Label("CSC 413 ChatClient");
//		this.root.getChildren().add(title);
		
		Label username = new Label("Username: ");
		this.usernameField = new TextField();
		HBox usernameRow = new HBox(username, usernameField);
		
		Label password = new Label("Password: ");
		this.passwordField = new PasswordField();
		HBox passwordRow = new HBox(password, passwordField);
		
		Button loginButton = new Button("Login");
		loginButton.setOnAction(this::handleLogin);
//		loginButton.getStyleClass().add(".button");
		
		Button resetButton = new Button("Reset");
		resetButton.setOnAction(this::handleReset);
		
		HBox buttonRow = new HBox (loginButton, resetButton);
		
		this.root.getChildren().addAll(title, usernameRow, passwordRow, buttonRow);
		
		return this.root;
	}
	
	/**
	 * attempts to log user in with a given username
	 * and password via the login REST API endpoint.
	 * If login success should transition to the Server Scene
	 * @param ev
	 */
	private void handleLogin(ActionEvent ev) {
		HttpClient httpClient = HttpClient.newBuilder()
				.followRedirects(HttpClient.Redirect.NORMAL)
				.version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(Duration.ofSeconds(10))
				.build();
		
		JsonObject jo = new JsonObject();
		jo.addProperty("username", usernameField.getText());
		jo.addProperty("password", passwordField.getText());

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/users/login/app".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(jo.toString()))
				.build();
		
		try {
			HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
			System.out.print(response.body());
			LoginResponse loginResponse = new Gson().fromJson(response.body(), LoginResponse.class);
		} catch (IOException | InterruptedException e) {
			throw new RuntimeException(e);
		}
		
		Pane serverScreen = App.getScreen("servers").build();
		this.mainStage.setScene(new Scene(serverScreen));
	}
	
	/**
	 * resets text fields on button press
	 * @param ev
	 */
	private void handleReset(ActionEvent ev) {
		System.out.println("Login.handleReset() not yet implemented");
	}
	
	/**
	 * OPTIONAL
	 * but can be used to show pop-up windows for
	 * error events during login
	 * @param message the message to show in pup
	 */
	private void showPopUp(String message) {
	
	}
}
