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
	private void handleLogin(ActionEvent ev) {
		if (usernameField.getText().isEmpty() || passwordField.getText().isEmpty()) {
			this.showError();
			return;
		}
		
		LoginResponse loginResponse = apiClient.login(usernameField.getText(), passwordField.getText());
		
		// Validate response
		if (loginResponse.getStatus().equals("error")) {
			this.showError();
			return;
		}
		
		// Initiate user session
		UserSession.getInstance().initSession(
				loginResponse.getUsername(),
				loginResponse.getUser_id(),
				loginResponse.getToken()
		);
		
		handleReset(ev);
		loadServerGUI();
	}
	
	/**
	 * resets text fields on button press
	 * @param ev
	 */
	@FXML
	private void handleReset(ActionEvent ev) {
		usernameField.setStyle("");
		passwordField.setStyle("");
		this.usernameField.clear();
		this.passwordField.clear();
	}
	
	private void showError() {
		usernameField.setStyle("-fx-border-radius: 5; -fx-border-color: #ff4040;");
		passwordField.setStyle("-fx-border-radius: 5; -fx-border-color: #ff4040;");
		passwordField.setText("");
	}
	
	private void loadServerGUI() {
		ServersController serverController = (ServersController) App.getController("servers");
		serverController.refreshServerList(null);
		UserSession usrSesh = UserSession.getInstance();
		serverController.setUser(usrSesh.getUsername(), String.valueOf(usrSesh.getUserId()));
		this.mainStage.setScene(App.getScene("servers"));
		mainStage.centerOnScreen();
	}
}
