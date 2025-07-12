package chatclient.controllers;

import chatclient.network.ApiClient;
import chatclient.App;
import chatclient.network.Constants;
import chatclient.network.UserSession;
import chatclient.responses.LoginResponse;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController extends Controller {
	@FXML private TextField usernameField;
	@FXML private PasswordField passwordField;
	
	public LoginController(Stage primaryStage, ApiClient apiClient) {
		super(primaryStage, apiClient);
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
		
		LoginResponse loginResponse = apiClient.login(usernameField.getText(), passwordField.getText());
		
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
		UserSession usrSesh = UserSession.getInstance();
		serverController.setUsername(usrSesh.getUsername() + " (ID: " + usrSesh.getUserId() + ")");
		this.mainStage.setScene(App.getScene("servers"));
	}
}
