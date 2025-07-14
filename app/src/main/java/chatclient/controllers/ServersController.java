package chatclient.controllers;

import chatclient.listviewcells.MessageModel;
import chatclient.network.ApiClient;
import chatclient.App;
import chatclient.network.UserSession;
import chatclient.listviewcells.ChatRoomModel;
import chatclient.listviewcells.ServerListCell;
import chatclient.responses.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

public class ServersController extends Controller {
	@FXML private ListView<ChatRoomModel> serversView;
	private ObservableList<ChatRoomModel> servers;
	
	@FXML private Label usernameLabel;
	@FXML private Label userIdLabel;
	
	@FXML private Button joinButton;

	public ServersController(Stage mainStage, ApiClient apiClient) {
		super(mainStage, apiClient);
		this.servers = FXCollections.observableArrayList();
	}
	
	@FXML
	public void initialize() {
		this.joinButton.setDisable(true);
		this.serversView.setItems(this.servers);
		this.serversView.setCellFactory(lv -> {
			ServerListCell cell = new ServerListCell(lv);
			cell.setOnDeleteRoom(this::handleDeleteRoom);
			cell.setOnRenameRoom(this::handleRenameRoom);
			return cell;
		});
		this.serversView.setOnMouseClicked(event -> joinButton.setDisable(false));
	}
	
	/**
	 * Executed when refresh server list button is pressed
	 * @param ev action event from button pressed
	 */
	@FXML
	public void refreshServerList(ActionEvent ev) {
		
		ListRooms lrResponse = apiClient.fetchRooms();
		
		// Validate response
		if (lrResponse.getStatus().equals("error")) {
			return;
		}
		
		// Update server list
		servers.clear();
		if (lrResponse.getRooms() == null) { return; }
		
		for (Room r : lrResponse.getRooms()) {
			Instant instant = Instant.parse(r.getCreated_at());
			LocalDateTime localDateFromInstant = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
			servers.add(
				new ChatRoomModel(
					r.getRoom_name(),
					r.getOwner_id(),
					r.getId(),
					r.getUser_count(),
					localDateFromInstant
				)
			);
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
			double currentWidth = mainStage.getWidth();
			double currentHeight = mainStage.getHeight();
			this.mainStage.setScene(App.getScene("chatroom"));
			mainStage.setWidth(currentWidth);
			mainStage.setHeight(currentHeight);
		} else {
			showPopUp("connection failed");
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
		
		CreateRoom createRoomResponse = apiClient.makeRoom(result.get());
		
		// Validate response
		if (createRoomResponse.getStatus().equals("error")) {
			System.out.println("Create room failed.");
			return;
		}
		
		refreshServerList(null);
	}
	
	private void handleDeleteRoom(ChatRoomModel room) {
		DeleteRoom drResponse = apiClient.removeRoom(room.getRoomId());
		
		if (drResponse.getStatus().equals("error")) {
			showPopUp("delete room failed. This happens if it has messages in it");
			System.out.println("Delete room failed.");
		} else {
			refreshServerList(null);
		}
	}
	
	private void handleRenameRoom(ChatRoomModel room) {
//		System.out.println("Rename room API being initiated.");
//
//		TextInputDialog dialog = new TextInputDialog();
//
//		dialog.setHeaderText(null);
//		dialog.setGraphic(null);
//		dialog.setTitle("User Input");
//		dialog.setContentText("New Room Name:");
//
//		Optional<String> result = dialog.showAndWait();
//
//		if (result.isEmpty()) {
//			System.out.println("User cancelled the dialog.");
//			return;
//		}
		
		RenameRoom renameRoomResponse = apiClient.renameRoom(room.getRoomId(), room.getRoomName());
		
		// Validate response
		if (renameRoomResponse.getStatus().equals("error")) {
			System.out.println("Rename room failed.");
			return;
		}
		
		refreshServerList(null);
		//TODO: Does this work??
//		Room newRoom = renameRoomResponse.getRoom();
//		servers.add(new ChatRoomModel(
//				newRoom.getRoom_name(),
//				newRoom.getOwner_id(),
//				newRoom.getId()
//		));
	}
	
	@FXML
	private void logout(ActionEvent ev) {
		UserSession.getInstance().clearSession();
		this.servers.clear();
		
		Scene loginScene = App.getScene("login");
		this.mainStage.setScene(loginScene);
		mainStage.sizeToScene();
		mainStage.centerOnScreen();
	}
	
	public void setUser(String username, String userId) {
		this.usernameLabel.setText(username);
		this.userIdLabel.setText("ID: " + userId);
	}
	
	private void showPopUp(String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.initOwner(mainStage);
		alert.setHeaderText(null);
		alert.setGraphic(null);
		alert.setTitle("Failed");
		alert.setContentText(message);
		
		alert.showAndWait();
	}
}
