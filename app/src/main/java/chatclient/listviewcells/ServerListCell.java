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

import java.util.function.Consumer;

public class ServerListCell extends ListCell<ChatRoomModel> {
	private final Label roomLabel = new Label();
	private final Label ownerId = new Label();
	private final Label roomId = new Label();
	private final VBox vBox = new VBox(5);
	private final HBox hBox = new HBox(5);
	
	private final ListView<ChatRoomModel> serverList;
	
	//region - Owner specific properties
	private final Region spacer = new Region();
	
	// Edit and rename buttons
	private final Image deleteImg = new Image("/icons/delete48.png");
	private final Image editImg = new Image("/icons/edit48.png");
	private final ImageView deleteImgView = new ImageView(deleteImg);
	private final ImageView editImgView = new ImageView(editImg);
	private final Button deleteButton = new Button();
	private final Button renameButton = new Button();
	private final TextField renameField = new TextField();
	
	private Consumer<ChatRoomModel> onDeleteRoomCallback;
	private Consumer<ChatRoomModel> onRenameRoomCallback;
	//endregion - End Owner specific properties
	
	public ServerListCell(ListView<ChatRoomModel> lv) {
		this.serverList = lv;
		prefWidthProperty().bind(this.serverList.widthProperty().subtract(14));
		
		HBox infoBox = new HBox();
		infoBox.getChildren().addAll(roomId, ownerId);
		infoBox.setSpacing(10);
		
		this.roomLabel.getStyleClass().add("title-4");
		this.renameField.getStyleClass().add("title-4");
		
		this.vBox.getChildren().addAll(this.roomLabel, infoBox);
		
		this.vBox.setPadding(new Insets(10, 10, 10, 10));
		this.vBox.setSpacing(4);
		HBox.setHgrow(vBox, Priority.ALWAYS);
		
		// HBox is used for adding owner buttons
		this.hBox.getChildren().add(vBox);
		this.hBox.setAlignment(Pos.CENTER_LEFT);
		setGraphic(this.hBox);
		
		editImgView.setFitHeight(20);
		editImgView.setFitWidth(20);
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
						getItem().getRoomId()
				));
			}
		});
		renameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
			if (!newVal && isEditing()) {
				cancelEdit();
				
//				commitEdit(new ChatRoomModel(
//						renameField.getText(),
//						getItem().getOwnerId(),
//						getItem().getRoomId()
//				));
			} else {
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
			this.roomId.setText("#" + item.getRoomId());
			this.ownerId.setText("Author ID: " + item.getOwnerId());
			
			this.hBox.getChildren().remove(spacer);
			this.hBox.getChildren().remove(deleteButton);
			this.hBox.getChildren().remove(renameButton);
			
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
		
		if (isEditing()) {
			vBox.getChildren().set(0, renameField);
			
			renameField.setText(getItem().getRoomName());
			renameField.requestFocus();
			renameField.selectAll();
		}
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
