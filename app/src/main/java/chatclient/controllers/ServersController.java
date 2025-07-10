package chatclient.controllers;

import chatclient.App;
import chatclient.Constants;
import chatclient.UserSession;
import chatclient.listviewcells.ChatRoomModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.CreateRoom;
import chatclient.responses.ListRooms;
import chatclient.responses.Room;
import chatclient.scenes.ChatRoom;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpRequest;
import java.util.Optional;

public class ServersController extends Controller {
	@FXML private ListView<ChatRoomModel> serversView;
	private ObservableList<ChatRoomModel> servers;

	public ServersController(Stage mainStage) {
		super(mainStage);
		this.servers = FXCollections.observableArrayList();
	}
	
	@FXML
	public void initialize() {
		this.serversView.setItems(this.servers); // Link the ObservableList to the ListView
		this.serversView.setCellFactory(ServerListCell::new); // Apply the custom cell factory
	}
	
	/**
	 * Executed when refresh server list button is pressed
	 * @param ev action event from button pressed
	 */
	@FXML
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
	@FXML
	private void connectToRoom(ActionEvent ev) {
		ChatRoomModel currentServer = serversView.getSelectionModel().getSelectedItem();
		
		if (currentServer == null) { return; }
		
		ChatRoomController roomController = (ChatRoomController) App.getController("chatroom");
		boolean connected = roomController.initWebsocket(
				currentServer.getRoomId(),
				currentServer.getRoomName()
		);
		
		if (connected) {
			roomController.loadMessages();
			roomController.loadUsers();
			this.mainStage.setScene(App.getScene("chatroom"));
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
	@FXML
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
	
	@FXML
	private void logout(ActionEvent ev) {
		UserSession.getInstance().clearSession();
		this.servers.clear();
		
		this.mainStage.setScene(App.getScene("login"));
	}
}
