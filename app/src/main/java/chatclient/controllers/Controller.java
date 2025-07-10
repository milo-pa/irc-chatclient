package chatclient.controllers;

import javafx.stage.Stage;

public abstract class Controller {
	protected final Stage mainStage;
	
	public Controller(Stage primaryStage) {
		this.mainStage = primaryStage;
	}
}
