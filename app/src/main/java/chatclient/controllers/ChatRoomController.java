package chatclient.controllers;

import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.listviewcells.MessageListCell;
import chatclient.listviewcells.MessageModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.*;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.glassfish.tyrus.client.ClientManager;

import javax.websocket.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.util.HashMap;

public class ChatRoomController extends Controller{
	
	@FXML private TextField messageField;
	
	@FXML private ListView<String> usersView;
	private ObservableList<String> usersList;
	private HashMap<Integer, String> users;
	
	@FXML private ListView<MessageModel> messagesView;
	private ObservableList<MessageModel> messages;
	
	@FXML private Label chatRoomName;
	private int roomId;
	
	private Session session;
	
	public ChatRoomController(Stage primaryStage) {
		super(primaryStage);
		this.usersList = FXCollections.observableArrayList();
		this.messages = FXCollections.observableArrayList();
		this.users = new HashMap<>();
	}
	
	@FXML
	public void initialize() {
		this.usersView.setItems(this.usersList);
		
		this.messagesView.setItems(this.messages);
		this.messagesView.setCellFactory(MessageListCell::new);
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
		this.chatRoomName.setText(roomName + " (#" + roomId + ")");
		this.roomId = roomId;
		
		final ClientEndpointConfig config = ClientEndpointConfig.Builder.create().build();
		
		final URI uri = URI.create("%s/chat?room_id=%d&user_id=%d&token=%s".formatted(
				Constants.WSS_DOMAIN,
				roomId,
				UserSession.getInstance().getUserId(),
				UserSession.getInstance().getToken()
		));
		
		Endpoint endpoint = new Endpoint() {
			@Override
			public void onOpen(Session session, EndpointConfig endpointConfig) {
				session.addMessageHandler(
//						(MessageHandler.Whole<String>) message -> receiveMessage(message)

//						(MessageHandler.Whole<String>) message -> {
//							System.out.println(message);
//							receiveMessage(message);
//						}
				
						new MessageHandler.Whole<String>() {
							@Override
							public void onMessage(String message) {
								receiveMessage(message);
							}
						}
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
			//TODO: Give popup
			System.out.println("mcdonalds ice cream machine");
			return false;
		}
		
		return true;
	}
	
	@FXML
	private void sendMessage(ActionEvent actionEvent) {
		WebSocketMessage wsm = new WebSocketMessage();
		wsm.setEvent("message");
		wsm.setMessage(this.messageField.getText());
		wsm.setRoom_id(this.roomId);
		wsm.setUser_id(UserSession.getInstance().getUserId());
		this.session.getAsyncRemote().sendObject(new Gson().toJson(wsm));
		this.messageField.clear();
	}
	
	private void receiveMessage(String message) {
		System.out.println(message);
		
		WebSocketMessage wsm = new Gson().fromJson(message, WebSocketMessage.class);
		
		switch (wsm.getEvent()) {
			case "message" ->
				// Have to wrap this in a platofrm because javafx won't let you modify the gui from
				// a different thread. The websocket runs on a different thread.
				Platform.runLater(() -> {
					addMessage(wsm);
				});
			case "join" -> {
				String username = wsm.getUsername();
				this.users.put(wsm.getUser_id(), username);
				Platform.runLater(() -> {
					this.usersList.add(username);
					addMessage(wsm);
				});
			}
			case "leave" -> {
				Platform.runLater(() -> {
					this.usersList.remove(wsm.getUsername());
					addMessage(wsm);
					this.users.remove(wsm.getUser_id());
				});
			}
			case "error", "delete_message" ->
				System.out.println(message);
		}
	}
	
	private void setSession (Session session) {
		this.session = session;
	}
	
	private void addMessage(WebSocketMessage wsm) {
		this.messages.add(
				new MessageModel(
						users.get(wsm.getUser_id()),
						wsm.getMessage(),
						wsm.getTimestamp(),
						null
				)
		);
	}
	
	@FXML
	private void exitWebsocket(ActionEvent ev) {
		
		try {
			if (this.session != null)
				session.close();
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		
		this.mainStage.setScene(App.getScene("servers"));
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
		
		usersList.clear();
		
		if (luResponse.getUsers() == null) { return; }
		
		luResponse.getUsers().removeFirst(); // Hardcode remove myself because websocket already added me
		for (User usr : luResponse.getUsers()) {
			String username = usr.getUsername();
			users.put(usr.getUser_id(), username);
			usersList.add(username);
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
		
		// Update list
		messages.clear();
		if (lmResponse.getMessages() == null) { return; }
		lmResponse.getMessages().removeLast();	// Hardcode remove message of me joining because websocket already added it
		for (Message msg : lmResponse.getMessages()) {
			messages.add(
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
