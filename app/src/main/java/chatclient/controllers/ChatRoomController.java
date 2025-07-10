package chatclient.controllers;

import chatclient.App;
import chatclient.Constants;
import chatclient.listviewcells.MessageListCell;
import chatclient.listviewcells.MessageModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.ListMessages;
import chatclient.responses.ListUsers;
import chatclient.responses.Message;
import chatclient.responses.User;
import com.google.gson.Gson;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import javax.websocket.Session;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;

public class ChatRoomController extends Controller{
	
	@FXML private TextField messageField;
	
	@FXML private ListView<String> usersView;
	private ObservableList<String> usersList;
	
	@FXML private ListView<MessageModel> messagesView;
	private ObservableList<MessageModel> messages;
	
	@FXML private Label chatRoomName;
	private int roomId;
	
	private Session session;
	
	public ChatRoomController(Stage primaryStage) {
		super(primaryStage);
		this.usersList = FXCollections.observableArrayList();
		this.messages = FXCollections.observableArrayList();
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
		this.chatRoomName.setText(roomName);
		this.roomId = roomId;
		return true;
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
