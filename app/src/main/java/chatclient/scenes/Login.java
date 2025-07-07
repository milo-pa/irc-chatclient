package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.responses.LoginResponse;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;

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
		this.root = new VBox(10);
		root.setPadding(new Insets(10));
		Label title = new Label("Login");
		
		Label username = new Label("Username: ");
		this.usernameField = new TextField();
		HBox usernameRow = new HBox(username, usernameField);
		
		Label password = new Label("Password: ");
		this.passwordField = new PasswordField();
		HBox passwordRow = new HBox(password, passwordField);
		
		Button loginButton = new Button("Login");
		loginButton.setOnAction(this::handleLogin);
		
		Button resetButton = new Button("Reset");
		resetButton.setOnAction(this::handleReset);
		
		//TODO: Remove skip button and spacer after testing
		Region bottomSpacer = new Region();
		HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
		Button skipButton = new Button("Skip");
		skipButton.setOnAction(this::skipLogin);
		
		HBox buttonRow = new HBox (loginButton, resetButton, bottomSpacer, skipButton);
		
		this.root.getChildren().addAll(title, usernameRow, passwordRow, buttonRow);
		
		return this.root;
	}
	
	private void skipLogin(ActionEvent actionEvent) {
		// Initiate user session
		UserSession.getInstance().initSession(
				Constants.MY_USERNAME,
				Constants.MY_ID,
				Constants.MY_TOKEN
		);
		
		// Open server GUI screen
		Servers servers = (Servers) App.getScreen("servers");
		servers.refreshServerList(null);
		Pane serversPane = servers.build();
		this.mainStage.setScene(new Scene(serversPane));
	}
	
	/**
	 * attempts to log user in with a given username
	 * and password via the login REST API endpoint.
	 * If login success should transition to the Server Scene
	 * @param ev
	 */
	private void handleLogin(ActionEvent ev) {
		if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
			return;
		}
		
		// Create payload
		JsonObject jo = new JsonObject();
		jo.addProperty("username", usernameField.getText());
		jo.addProperty("password", passwordField.getText());
		
		// Create login request w/ payload
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/users/login/app".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(jo.toString()))
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		LoginResponse loginResponse = new Gson().fromJson(response, LoginResponse.class);
		
		// Validate response
		if (loginResponse.getStatus().equals("error")) {
			showPopUp("The username or password you entered is incorrect. Please try again.");
			return;
		}
		
		// Initiate user session
		UserSession.getInstance().initSession(
				loginResponse.getUsername(),
				loginResponse.getUser_id(),
				loginResponse.getToken()
		);
		
		// Open server GUI screen
		Servers servers = (Servers) App.getScreen("servers");
		servers.refreshServerList(null);
		Pane serversPane = servers.build();
		this.mainStage.setScene(new Scene(serversPane));
	}
	
	/**
	 * resets text fields on button press
	 * @param ev
	 */
	private void handleReset(ActionEvent ev) {
		this.usernameField.clear();
		this.passwordField.clear();
	}
	
	/**
	 * OPTIONAL
	 * but can be used to show pop-up windows for
	 * error events during login
	 * @param message the message to show in pup
	 */
	private void showPopUp(String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.initOwner(mainStage);
		alert.setHeaderText(null);
		alert.setGraphic(null);
		alert.setTitle("Login Failed");
		alert.setContentText(message);
		
		alert.showAndWait();
	}
}
