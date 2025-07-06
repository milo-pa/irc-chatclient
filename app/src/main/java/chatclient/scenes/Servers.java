package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.listviewcells.ChatRoomModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.CreateRoom;
import chatclient.responses.ListRooms;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;


public class Servers implements Screen {
	private final Stage mainStage;
	private VBox root;
	
	private ListView<ChatRoomModel> serversView;
	private ObservableList<ChatRoomModel> servers;
	
	
	public Servers(Stage mainStage) {
		this.mainStage = mainStage;
		this.servers = FXCollections.observableArrayList();
		this.serversView = new ListView<>(this.servers);
		this.serversView.setCellFactory(lv -> new ServerListCell(lv));
	}
	
	/**
	 * builds the Server List Screen
	 * This screen should allow users to do the following:
	 *  -- Show list of chat rooms to join
	 *  -- refresh/fill list of servers window from remote API.
	 *  -- logout (also transitions to login screen)
	 *  -- make a new room (this can be pop-up or a hidden form that shows when needed.)
	 *  -- join a chat room (this also requires connecting a WS BEFORE switch Scenes)
	 */
	public Pane build() {
		this.root = new VBox();
		VBox.setVgrow(this.root, Priority.ALWAYS);
		
		// Top
		Label title = new Label("Servers");
		Region topSpacer = new Region();
		HBox.setHgrow(topSpacer, Priority.ALWAYS);
		
		Button logoutButton = new Button("Logout");
		logoutButton.setOnAction(this::logout);
		
		HBox titleRow = new HBox(title, topSpacer, logoutButton);
		
		// Middle
		ListView<ChatRoomModel> serverList = new ListView<>(this.servers);
		serverList.setPrefWidth(250);
		serverList.setPrefHeight(150);
		
		// Bottom
		Button refreshButton = new Button("Refresh");
		refreshButton.setOnAction(this::refreshServerList);
		
		Region bottomSpacer = new Region();
		HBox.setHgrow(bottomSpacer, Priority.ALWAYS);
		
		Button createButton = new Button("Create");
		createButton.setOnAction(this::handleCreateRoom);
		
		Button joinButton = new Button("Join");
		joinButton.setOnAction(this::connectToRoom);
		
		HBox bottomRow = new HBox(refreshButton, bottomSpacer, createButton, joinButton);
		
		this.root.getChildren().addAll(titleRow, serverList, bottomRow);
		
		return this.root;
	}
	
	/**
	 * Executed when refresh server list button is pressed
	 * @param ev action event from button pressed
	 */
	private void refreshServerList(ActionEvent ev) {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Authorization", "Bearer %s".formatted(Constants.MY_TOKEN))
				.GET()
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		ListRooms listRooomsResponse = new Gson().fromJson(response, ListRooms.class);
		
		// Validate response
		if (listRooomsResponse.getStatus().equals("error")) {
			return;
		}
	}
	
	/**
	 * Excuted when join room button is clicked
	 * make sure to only switch to the chatroom scene
	 * when the connection to the Web Socket is successful
	 * @param ev
	 */
	private void connectToRoom(ActionEvent ev) {
		System.out.println("not yet implemented");
	}
	
	/**
	 * sends a API request to make new chat room
	 * execute when button is pressed
	 * @param ev
	 */
	private void handleCreateRoom(ActionEvent ev) {
		
		// Create payload
		JsonObject payload = new JsonObject();
		payload.addProperty("room_name", "berlin fandom message board");
		
		// Create createRoom request w/ payload
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer %s".formatted(Constants.MY_TOKEN))
				.POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		CreateRoom createRoomResponse = new Gson().fromJson(response, CreateRoom.class);
		
		// Validate response
		if (createRoomResponse.getStatus().equals("error")) {
			return;
		}
	}
	
	private void logout(ActionEvent ev) {
		UserSession.getInstance().clearSession();
		
		Pane loginScreen = App.getScreen("login").build();
		this.mainStage.setScene(new Scene(loginScreen));
	}
}
