package chatclient.listviewcells;

import chatclient.network.UserSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class ServerListCell extends ListCell<ChatRoomModel> {
	private final ListView<ChatRoomModel> serverList;
	
	// Room info
	private final Label roomLabel = new Label();
	private final Label ownerId = new Label();
	private final Label roomId = new Label();
	private final VBox vBox = new VBox(5);
	private final HBox hBox = new HBox(10);
	
	// Online status
	private final Label usersLabel = new Label();
	private final Image offlineImg = new Image("/icons/offline48.png");
	private final Image onlineImg = new Image("/icons/online48.png");
	private final ImageView statusImgView = new ImageView();
	
	//Context Menu
	private final ContextMenu contextMenu = new ContextMenu();
	private final MenuItem nameItem = new MenuItem();
	private final MenuItem ownerIdItem = new MenuItem();
	private final MenuItem roomIdItem = new MenuItem();
	private final MenuItem numUsersItem = new MenuItem();
	private final MenuItem timeCreatedItem = new MenuItem();
	private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	
	//region - Owner specific members
	private final Region spacer = new Region();
	
	private final ImageView deleteImgView = new ImageView();
	private final ImageView editImgView = new ImageView();
	private final Button deleteButton = new Button();
	private final Button renameButton = new Button();
	private final TextField renameField = new TextField();
	
	private Consumer<ChatRoomModel> onDeleteRoomCallback;
	private Consumer<ChatRoomModel> onRenameRoomCallback;
	//endregion - Owner specific properties
	
	public ServerListCell(ListView<ChatRoomModel> lv) {
		this.serverList = lv;
		prefWidthProperty().bind(this.serverList.widthProperty().subtract(14));
		
		// Room ID
		roomId.setAlignment(Pos.CENTER_RIGHT);
		roomId.setMinWidth(25);
		roomId.setStyle("-fx-text-fill: grey");
		
		// Info Box
		statusImgView.setImage(offlineImg);
		statusImgView.setFitHeight(10);
		statusImgView.setFitWidth(10);
		usersLabel.setGraphic(statusImgView);
		HBox infoBox = new HBox();
		infoBox.getChildren().addAll(usersLabel, ownerId);
		infoBox.setSpacing(20);
		
		// Title
		this.roomLabel.getStyleClass().add("title-4");
		this.renameField.getStyleClass().add("title-4");
		this.vBox.setPadding(new Insets(5));
		this.vBox.getChildren().addAll(this.roomLabel, infoBox);
		this.vBox.setSpacing(4);
		HBox.setHgrow(vBox, Priority.ALWAYS);
		
		// Root
		this.hBox.setPadding(new Insets(3));
		this.hBox.getChildren().addAll(this.roomId, this.vBox);
		this.hBox.setAlignment(Pos.CENTER_LEFT);
		setGraphic(this.hBox);
		
		// Context Menu
		nameItem.setText("Name:");
		ownerIdItem.setText("Owner ID:");
		roomIdItem.setText("Room ID:");
		numUsersItem.setText("NumUsers:");
		timeCreatedItem.setText("TimeCreated:");
		contextMenu.getItems().addAll(nameItem, ownerIdItem, roomIdItem, numUsersItem, timeCreatedItem);
		this.setContextMenu(contextMenu);
		contextMenu.setOnShowing(event -> {
			ChatRoomModel room = getItem();
			if (room != null && !isEmpty()) {
				nameItem.setText("Name: " + room.getRoomName());
				ownerIdItem.setText("Owner ID: " + room.getOwnerId());
				roomIdItem.setText("Room ID: " + room.getRoomId());
				numUsersItem.setText("Users: " + room.getNumUsers());
				timeCreatedItem.setText("Created: " + room.getTimeCreated().format(formatter));
			} else {
				nameItem.setText("Name: N/A");
				ownerIdItem.setText("Owner ID: N/A");
				roomIdItem.setText("Room ID: N/A");
				numUsersItem.setText("Users: N/A");
				timeCreatedItem.setText("Created: N/A");
			}
		});
		
		// Owner controls
		Image editImg = new Image("/icons/edit48.png");
		editImgView.setImage(editImg);
		editImgView.setFitHeight(20);
		editImgView.setFitWidth(20);
		Image deleteImg = new Image("/icons/delete48.png");
		deleteImgView.setImage(deleteImg);
		deleteImgView.setFitHeight(20);
		deleteImgView.setFitWidth(20);
		
		deleteButton.setOnAction(event -> onDeleteRoomCallback.accept(getItem()));
		renameButton.setOnAction(event -> {
			if (getItem() != null && !isEmpty()) {
				startEdit();
			}
		});
		renameField.setOnAction(event -> {
			if (getItem() != null && !isEmpty()) {
				commitEdit(new ChatRoomModel(
						renameField.getText(),
						getItem().getOwnerId(),
						getItem().getRoomId(),
						getItem().getNumUsers(),
						getItem().getTimeCreated()
				));
			}
		});
		renameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
			if (!newVal) { //  && isEditing()
				cancelEdit();
				
//				commitEdit(new ChatRoomModel(
//						renameField.getText(),
//						getItem().getOwnerId(),
//						getItem().getRoomId()
//				));
			}
		});
	}
	
	@Override
	protected void updateItem(ChatRoomModel item, boolean empty) {
		super.updateItem(item, empty);
		if (empty || item == null) {
			setGraphic(null);
		} else {
			this.roomLabel.setText(item.getRoomName());
			this.roomId.setText(String.valueOf(item.getRoomId()));
			this.ownerId.setText("Owner ID: " + item.getOwnerId());
			
			this.hBox.getChildren().remove(spacer);
			this.hBox.getChildren().remove(deleteButton);
			this.hBox.getChildren().remove(renameButton);
			
			int numUsers = item.getNumUsers();
			if (numUsers <= 0) {
				this.usersLabel.setText("");
				this.statusImgView.setImage(offlineImg);
			} else {
				this.usersLabel.setText(String.valueOf(item.getNumUsers()));
				this.statusImgView.setImage(onlineImg);
			}
			
			if (item.getOwnerId() == UserSession.getInstance().getUserId()) {
				ownerId.setText("Your room");
				HBox.setHgrow(spacer, Priority.SOMETIMES);
				renameButton.setGraphic(editImgView);
				deleteButton.setGraphic(deleteImgView);
				hBox.getChildren().addAll(spacer, renameButton, deleteButton);
			}
			
			setGraphic(hBox);
		}
	}
	
	@Override
	public void startEdit() {
		super.startEdit();
		
		vBox.getChildren().set(0, renameField);
		
		renameField.setText(getItem().getRoomName());
		renameField.requestFocus();
		renameField.selectAll();
	}
	
	@Override
	public void commitEdit(ChatRoomModel newRoom) {
		super.commitEdit(newRoom);
		
		if (newRoom != null && getItem() != null) {
			getItem().setRoomName(newRoom.getRoomName());
			onRenameRoomCallback.accept(getItem());
		}
		vBox.getChildren().set(0, roomLabel);
	}
	
	@Override
	public void cancelEdit() {
		super.cancelEdit();
		vBox.getChildren().set(0, roomLabel);
	}
	
	public void setOnDeleteRoom(Consumer<ChatRoomModel> callback) {
		this.onDeleteRoomCallback = callback;
	}
	
	public void setOnRenameRoom(Consumer<ChatRoomModel> callback) {
		this.onRenameRoomCallback = callback;
	}
}
