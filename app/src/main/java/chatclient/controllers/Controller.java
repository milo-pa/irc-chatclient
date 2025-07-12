package chatclient.controllers;

import chatclient.network.ApiClient;
import javafx.stage.Stage;

public abstract class Controller {
	protected final Stage mainStage;
	protected final ApiClient apiClient;
	
	public Controller(Stage primaryStage, ApiClient apiClient) {
		this.mainStage = primaryStage;
		this.apiClient = apiClient;
	}
}
