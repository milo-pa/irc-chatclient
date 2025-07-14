package chatclient.controllers;

import chatclient.network.ApiClient;
import chatclient.App;
import chatclient.network.Constants;
import chatclient.network.UserSession;
import chatclient.listviewcells.MessageListCell;
import chatclient.listviewcells.MessageModel;
import chatclient.responses.*;
import com.google.gson.Gson;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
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
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;

public class ChatRoomController extends Controller{
	
	@FXML private TextField messageField;
	
	@FXML private ListView<String> usersView;
	private ObservableList<String> usersList;
	private HashMap<Integer, String> usernames;
	
	@FXML private ListView<MessageModel> messagesView;
	private ObservableList<MessageModel> messages;
	
	@FXML private Label chatRoomName;
	private int roomId;
	
	private Session session;
	private boolean firstMessage = true;
	
	public ChatRoomController(Stage primaryStage, ApiClient apiClient) {
		super(primaryStage, apiClient);
		this.usersList = FXCollections.observableArrayList();
		this.messages = FXCollections.observableArrayList();
		this.messages.addListener((ListChangeListener<MessageModel>) change -> {
			change.next();
			if (change.wasAdded()) {
				Platform.runLater(() -> {
					messagesView.scrollTo(messages.size() - 1);
				});
			}
		});
		
		this.usernames = new HashMap<>();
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
						// Why does't this lambda work?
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
			System.out.println("Failed server connect: " + e.getMessage());
			return false;
		}
		
		return true;
	}
	
	private void receiveMessage(String message) {
		
		if (firstMessage) {
			firstMessage = false;
			return;
		}
		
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
				this.usernames.put(wsm.getUser_id(), username);
				Platform.runLater(() -> {
					this.usersList.add(username + " (ID: " + wsm.getUser_id() + ")");
					addMessage(wsm);
				});
			}
			case "leave" -> {
				Platform.runLater(() -> {
					String userString = wsm.getUsername() + " (ID: " + wsm.getUser_id() + ")";
					long userCount = usersList.stream().filter(user -> user.equals(userString)).count();
					this.usersList.remove(userString);
					addMessage(wsm);
					if (userCount == 1)
						this.usernames.remove(wsm.getUser_id());
				});
			}
			case "error" ->
				// TODO: maybe give popup
					System.out.println("Error");
		}
	}
	
	@FXML
	private void sendMessage(ActionEvent actionEvent) {
		if (messageField.getText().isEmpty()) { return; }
		WebSocketMessage wsm = new WebSocketMessage();
		wsm.setEvent("message");
		wsm.setMessage(this.messageField.getText());
		wsm.setRoom_id(this.roomId);
		wsm.setUser_id(UserSession.getInstance().getUserId());
		this.session.getAsyncRemote().sendObject(new Gson().toJson(wsm));
		this.messageField.clear();
	}
	
	private void setSession (Session session) {
		this.session = session;
	}
	
	private void addMessage(WebSocketMessage wsm) {
		Instant instant = Instant.parse(wsm.getTimestamp());
		LocalDateTime localDateFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
		this.messages.add(
				new MessageModel(
						usernames.get(wsm.getUser_id()),
						wsm.getMessage(),
						localDateFromInstant,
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
		
		this.firstMessage = true;
		ServersController serversController = (ServersController) App.getController("servers");
		serversController.refreshServerList(null);
		this.mainStage.setScene(App.getScene("servers"));
		this.messageField.clear();
	}
	
	/**
	 * helper function to send an API request
	 * to get a list of usernames for a given
	 * chat room.
	 */
	public void loadUsers() {
		ListUsers luResponse = apiClient.fetchUsers(roomId);
		
		// Validate response
		if (luResponse.getStatus().equals("error")) {
			return;
		}
		
		usersList.clear();
		
		if (luResponse.getUsers() == null) { return; }
		
//		luResponse.getUsers().removeLast(); // Hardcode remove myself because websocket already added me
//		luResponse.getUsers().remove();
		for (User usr : luResponse.getUsers()) {
			String username = usr.getUsername();
			usernames.put(usr.getUser_id(), username);
			usersList.add(username + " (ID: " + usr.getUser_id() + ")");
		}
	}
	
	/**
	 * helper function to send an API request
	 * to get a list of messages for a given
	 * chat room.
	 */
	public void loadMessages() {
		ListMessages lmResponse = apiClient.fetchMessages(roomId);
		
		// Validate response
		if (lmResponse.getStatus().equals("error")) {
			return;
		}
		
		// Update list
		messages.clear();
		if (lmResponse.getMessages() == null) { return; }
		for (Message msg : lmResponse.getMessages()) {
			Instant instant = Instant.parse(msg.getCreated_at());
			LocalDateTime localDateFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
			messages.add(
				new MessageModel(
					msg.getUsername(),
					msg.getText(),
					localDateFromInstant,
					null
				)
			);
		}
	}
}
