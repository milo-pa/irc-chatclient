package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.listviewcells.MessageModel;
import chatclient.listviewcells.MessageListCell;
import chatclient.responses.*;
import com.google.gson.Gson;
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


public class ChatRoom implements Screen {
	private final Stage mainStage;
	
	private VBox root;
	private TextField messageField;
	
	private ListView<String> usersView;
	private ObservableList<String> usersList;
	
	private ListView<MessageModel> messagesView;
	private ObservableList<MessageModel> messages;
	
	private String chatRoomName;
	private int roomId;
	
	public ChatRoom(Stage primaryStage) {
		this.mainStage = primaryStage;
		
		this.messages = FXCollections.observableArrayList();
		this.messagesView = new ListView<>(this.messages);
		this.messagesView.setCellFactory(lv -> new MessageListCell(lv));
		
		this.usersList = FXCollections.observableArrayList();
		this.usersView = new ListView<>(usersList);
	}
	
	/**
	 * builds chat room scene.
	 * Should allow the user to do the following:
	 *  -- see all messages for chat room
	 *  -- see all users in chat room
	 *  -- a text field to type in a message
	 *  -- a button to send a message
	 *  -- a button to leave the room.
	 */
	public Pane build() {
		this.root = new VBox(10);
		root.setPadding(new Insets(10));
		VBox.setVgrow(this.root, Priority.ALWAYS);
		
		// Top
		Label title = new Label("Chat Room: " + chatRoomName);
		Region topSpacer = new Region();
		HBox.setHgrow(topSpacer, Priority.ALWAYS);
		
		Button logoutButton = new Button("Exit");
		logoutButton.setOnAction(this::exitWebsocket);
		
		HBox titleRow = new HBox(title, topSpacer, logoutButton);
		
		// Middle
		messagesView.setPrefWidth(250);
		messagesView.setPrefHeight(250);
		HBox.setHgrow(messagesView, Priority.ALWAYS);
		
		usersView.setPrefWidth(100);
		usersView.setPrefHeight(250);
		
		HBox middleRow = new HBox(messagesView, usersView);
		VBox.setVgrow(middleRow, Priority.ALWAYS);
		
		// Bottom
		messageField = new TextField();
		HBox.setHgrow(messageField, Priority.ALWAYS);
		
		Button sendButton = new Button("Send");
		sendButton.setOnAction(this::sendMessage);
		
		HBox bottomRow = new HBox(messageField, sendButton);
		
		this.root.getChildren().addAll(titleRow, middleRow, bottomRow);
		
		return this.root;
	}
	
	public void sendMessage(ActionEvent actionEvent) {
		System.out.println("sendMessage not yet implemented");
	}
	
	/**
	 * Connect a WS to the server to receive and send messages
	 * It is recommended this function be called BEFORE switching to the
	 * chatroom scene.
	 * @param roomId id of room to join
	 * @param userId userId of logged in user joining the room
	 * @param roomName name of room you are joining
	 * @return a boolean whether or not the connection was successful.
	 */
	public boolean initWebsocket(int roomId, int userId, String roomName) {
		System.out.println("initWebsocket not yet implemented");
		this.chatRoomName = roomName;
		this.roomId = roomId;
		return true;
	}
	
	public void exitWebsocket(ActionEvent ev) {
		Pane serverScreen = App.getScreen("servers").build();
		this.mainStage.setScene(new Scene(serverScreen));
	}
	
	/**
	 * helper function to send an API request
	 * to get a list of users for a given
	 * chat room.
	 */
	public void loadUsers() {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d/users".formatted(Constants.API_DOMAIN, roomId)))
				.header("Authorization", "Bearer %s".formatted(Constants.MY_TOKEN))
				.GET()
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		ListUsers luResponse = new Gson().fromJson(response, ListUsers.class);
		
		// Validate response
		if (luResponse.getStatus().equals("error")) {
			return;
		}
		
		if (luResponse.getUsers() != null) {
			for (User usr : luResponse.getUsers()) {
				System.out.println(usr.getUsername());
				usersView.getItems().add(usr.getUsername());
			}
		}
	}
	
	/**
	 * helper function to send an API request
	 * to get a list of messages for a given
	 * chat room.
	 */
	public void loadMessages() {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d/messages".formatted(Constants.API_DOMAIN, roomId)))
				.header("Authorization", "Bearer %s".formatted(Constants.MY_TOKEN))
				.GET()
				.build();
		
		// Send request and store response
		String response = App.sendHTTPRequest(request);
		ListMessages lmResponse = new Gson().fromJson(response, ListMessages.class);
		
		// Validate response
		if (lmResponse.getStatus().equals("error")) {
			return;
		}
		
		messages.clear();
		if (lmResponse.getMessages() != null) {
			for (Message msg : lmResponse.getMessages()) {
				System.out.println(msg.getText());
				messagesView.getItems().add(
						new MessageModel(
								msg.getUsername(),
								msg.getText(),
								msg.getCreated_at(),
								null
						)
				);
			}
		}
	}
}
