package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.listviewcells.ChatRoomModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.CreateRoom;
import chatclient.responses.ListRooms;
import chatclient.responses.Room;
import chatclient.responses.User;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Optional;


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
		this.root = new VBox(10);
		root.setPadding(new Insets(10));
		VBox.setVgrow(this.root, Priority.ALWAYS);
		
		// Top
		Label title = new Label("Servers");
		Region topSpacer = new Region();
		HBox.setHgrow(topSpacer, Priority.ALWAYS);
		
		Button logoutButton = new Button("Logout");
		logoutButton.setOnAction(this::logout);
		
		HBox titleRow = new HBox(title, topSpacer, logoutButton);
		
		// Middle
		VBox.setVgrow(serversView, Priority.ALWAYS);
		serversView.setPrefWidth(350);
		serversView.setPrefHeight(250);
		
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
		
		this.root.getChildren().addAll(titleRow, serversView, bottomRow);
		
		return this.root;
	}
	
	/**
	 * Executed when refresh server list button is pressed
	 * @param ev action event from button pressed
	 */
	public void refreshServerList(ActionEvent ev) {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Authorization", "Bearer %s".formatted(Constants.MY_TOKEN))
				.GET()
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		ListRooms lrResponse = new Gson().fromJson(response, ListRooms.class);
		
		// Validate response
		if (lrResponse.getStatus().equals("error")) {
			return;
		}
		
		// Update server list
		servers.clear();
		if (lrResponse.getRooms() != null) {
			for (Room r : lrResponse.getRooms()) {
				System.out.println("\t" + r.getRoom_name());
				serversView.getItems().add(
						new ChatRoomModel(
								r.getRoom_name(),
								r.getOwner_id(),
								r.getId()
						)
				);
			}
		}
	}
	
	/**
	 * Excuted when join room button is clicked
	 * make sure to only switch to the chatroom scene
	 * when the connection to the Web Socket is successful
	 * @param ev
	 */
	private void connectToRoom(ActionEvent ev) {
		ChatRoomModel currentServer = serversView.getSelectionModel().getSelectedItem();
		
		if (currentServer == null) { return; }
		
		ChatRoom chatroom = (ChatRoom) App.getScreen("chatroom");
		boolean connected = chatroom.initWebsocket(
				currentServer.getRoomId(),
				UserSession.getInstance().getUserId(),
				currentServer.getRoomName()
		);
		
		if (connected) {
			chatroom.loadMessages();
			chatroom.loadUsers();
			this.mainStage.setScene(new Scene(chatroom.build()));
		} else {
			//TODO: should give popup
			System.out.println("connection failed");
		}
	}
	
	/**
	 * sends a API request to make new chat room
	 * execute when button is pressed
	 * @param ev
	 */
	private void handleCreateRoom(ActionEvent ev) {
		
		TextInputDialog dialog = new TextInputDialog("Default Room");
		
		dialog.setHeaderText(null);
		dialog.setGraphic(null);
		dialog.setTitle("User Input");
		dialog.setContentText("Room Name:");

		Optional<String> result = dialog.showAndWait();
		
		if (result.isEmpty()) {
			System.out.println("User cancelled the dialog.");
			return;
		}
		
		// Create payload
		JsonObject payload = new JsonObject();
		payload.addProperty("room_name", result.get());
		
		// Create createRoom request w/ payload
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		CreateRoom createRoomResponse = new Gson().fromJson(response, CreateRoom.class);
		
		// Validate response
		if (createRoomResponse.getStatus().equals("error")) {
			System.out.println("Create room failed.");
			return;
		}
		
		this.refreshServerList(ev);
	}
	
	private void logout(ActionEvent ev) {
		UserSession.getInstance().clearSession();
		this.servers.clear();
		
		Pane loginScreen = App.getScreen("login").build();
		this.mainStage.setScene(new Scene(loginScreen));
	}
}
