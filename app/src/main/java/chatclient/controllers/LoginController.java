package chatclient.controllers;

import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.responses.LoginResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;

public class LoginController extends Controller {
	@FXML private TextField usernameField;
	@FXML private PasswordField passwordField;
	
	public LoginController(Stage primaryStage) {
		super(primaryStage);
	}
	
	@FXML
	private void handleSkip(ActionEvent ev) {
		// Initiate user session
		UserSession.getInstance().initSession(
				Constants.MY_USERNAME,
				Constants.MY_ID,
				Constants.MY_TOKEN
		);
		
		// Open server GUI screen
		Scene serverScene = App.getScene("servers");
		
		loadServerGUI();
	}
	
	@FXML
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
		
		loadServerGUI();
	}
	
	/**
	 * resets text fields on button press
	 * @param ev
	 */
	@FXML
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
	
	private void loadServerGUI() {
		// Open server GUI screen
//		Servers servers = (Servers) App.getScreen("servers");
//		servers.refreshServerList(null);
//		Pane serversPane = servers.build();
//		this.mainStage.setScene(new Scene(serversPane));
		
		ServersController serverController = (ServersController) App.getController("servers");
		serverController.refreshServerList(null);
		this.mainStage.setScene(App.getScene("servers"));
	}
}
