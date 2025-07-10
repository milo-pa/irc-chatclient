package chatclient.scenes;


import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.listviewcells.MessageModel;
import chatclient.listviewcells.MessageListCell;
import chatclient.responses.*;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.glassfish.tyrus.client.ClientManager;

import javax.websocket.*;
import java.io.IOException;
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
	
	private Session session;
	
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
		messagesView.setPrefWidth(350);
		messagesView.setPrefHeight(250);
		HBox.setHgrow(messagesView, Priority.ALWAYS);
		
		usersView.setPrefWidth(100);
		usersView.setPrefHeight(250);
		
		HBox middleRow = new HBox(messagesView, usersView);
		VBox.setVgrow(middleRow, Priority.ALWAYS);
		
		// Bottom
		// TODO: delete this after implementing web sockets
		Button refreshButton = new Button("Refresh");
		refreshButton.setOnAction(e -> {
			this.loadMessages();
			this.loadUsers();
		});
		
		messageField = new TextField();
		HBox.setHgrow(messageField, Priority.ALWAYS);
		
		Button sendButton = new Button("Send");
		sendButton.setOnAction(this::sendMessage);
		
		HBox bottomRow = new HBox(refreshButton, messageField, sendButton);
		
		this.root.getChildren().addAll(titleRow, middleRow, bottomRow);
		
		return this.root;
	}
	
	/**
	 * Connect a WS to the server to receive and send messages
	 * It is recommended this function be called BEFORE switching to the
	 * chatroom scene.
	 * @param roomId id of room to join
	 * @param roomName name of room you are joining
	 * @return a boolean whether the connection was successful.
	 */
	public boolean initWebsocket(int roomId, String roomName) {
		this.chatRoomName = roomName;
		this.roomId = roomId;
		
		final ClientEndpointConfig config = ClientEndpointConfig.Builder.create().build();

		final URI uri = URI.create(Constants.WSS_DOMAIN+"/chat?room_id=%d&user_id=%d&token=%s".formatted(
				roomId,
				UserSession.getInstance().getUserId(),
				UserSession.getInstance().getToken()
		));
		
		Endpoint endpoint = new Endpoint() {
			@Override
			public void onOpen(Session session, EndpointConfig endpointConfig) {
				session.addMessageHandler(
						(MessageHandler.Whole<String>) message -> receiveMessage(message)
				);
				setSession(session);
			}
			
			@Override
			public void onError(Session session, Throwable throwable) {
				super.onError(session, throwable);
//				System.out.println(throwable.getMessage());
				throwable.printStackTrace();
			}
			
			@Override
			public void onClose(Session session, CloseReason closeReason) {
				super.onClose(session, closeReason);
				System.out.println(closeReason.getReasonPhrase());
				exitWebsocket(null);
			}
		};
		
		final ClientManager clientManager = ClientManager.createClient();
		try {
			clientManager.connectToServer(endpoint, config, uri);
		} catch (IOException | DeploymentException e) {
			throw new RuntimeException(e);
		}
		
		Alert alert = new Alert(Alert.AlertType.INFORMATION);
		alert.showAndWait();
		
		return true;
	}
	
	public void exitWebsocket(ActionEvent ev) {
		
		try {
			session.close();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		
		this.mainStage.setScene(App.getScene("servers"));
	}
	
	public void sendMessage(ActionEvent actionEvent) {
		final String message = this.messageField.getText();
		WebSocketMessage wms = new WebSocketMessage();
		wms.setMessage(message);
	}
	
	private void receiveMessage(String message) {
		System.out.println("Received message: " + message);
		/*
		WebSocketMessage wsm = new Gson().fromJson(message, WebSocketMessage.class);
		
		switch (wsm.getEvent()) {
			case "message" -> {
				// Have to wrap this in a platofrm because javafx won't let you modify the gui from
				// a different thread. The websocket runs on a different thread.
				Platform.runLater(() -> {
					this.messages.add(
							new MessageModel(
									wsm.getUsername(),
									wsm.getMessage(),
									wsm.getTimestamp(),
									null
							)
					);
				});
				System.out.println(wsm.getMessage());
			}
			case "join" -> {
				Platform.runLater(() -> {
					this.usersList.add(wsm.getUsername());
					this.messages.add(
							new MessageModel(
									wsm.getUsername(),
									wsm.getMessage(),
									wsm.getTimestamp(),
									null
							)
					);
				});
			}
			case "leave" -> {
			
			}
			case "error", "delete_message" -> {
				System.out.println(message);
			}
		}
		
		 */
	}
	
	private void setSession (Session session) {
		this.session = session;
	}
	
	/**
	 * helper function to send an API request
	 * to get a list of users for a given
	 * chat room.
	 */
	public void loadUsers() {
		//TODO: this should be called again when a new user connects
		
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
		
		usersList.clear();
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
