package chatclient.listviewcells;

import chatclient.network.UserSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Objects;
import java.util.function.Consumer;

public class ServerListCell extends ListCell<ChatRoomModel> {
	private final Label roomLabel = new Label();
	private final Label ownerId = new Label();
	private final Label roomId = new Label();
	private final VBox vBox = new VBox(5);
	private final HBox hBox = new HBox(5);
	
	private final ListView<ChatRoomModel> serverList;
	
	// Owner specific properties
	private final Region spacer = new Region();
	
	private final Image deleteImg = new Image("/icons/delete48.png");
	private final Image editImg = new Image("/icons/edit48.png");
	private final ImageView deleteImgView = new ImageView(deleteImg);
	private final ImageView editImgView = new ImageView(editImg);
	private final Button deleteButton = new Button();
	private final Button renameButton = new Button();
	
	private Consumer<ChatRoomModel> onDeleteRoomCallback;
	private Consumer<ChatRoomModel> onRenameRoomCallback;
	
	public ServerListCell(ListView<ChatRoomModel> lv) {
		this.serverList = lv;
		prefWidthProperty().bind(this.serverList.widthProperty().subtract(14));
		
		HBox hb = new HBox(this.roomId, this.ownerId);
		hb.setSpacing(10);
		
		this.roomLabel.getStyleClass().add("title-4");
		
		this.vBox.getChildren().addAll(this.roomLabel, hb);
		
		this.vBox.setPadding(new Insets(10, 10, 10, 10));
		this.vBox.setSpacing(4);
		
		// HBox is used for adding owner buttons
		this.hBox.getChildren().add(vBox);
		this.hBox.setAlignment(Pos.CENTER_LEFT);
		setGraphic(this.hBox);
		
		editImgView.setFitHeight(20);
		editImgView.setFitWidth(20);
		deleteImgView.setFitHeight(20);
		deleteImgView.setFitWidth(20);
		
		deleteButton.setOnAction(event -> onDeleteRoomCallback.accept(getItem()));
		renameButton.setOnAction(event -> onRenameRoomCallback.accept(getItem()));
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
	
	public void setOnDeleteRoom(Consumer<ChatRoomModel> callback) {
		this.onDeleteRoomCallback = callback;
	}
	
	public void setOnRenameRoom(Consumer<ChatRoomModel> callback) {
		this.onRenameRoomCallback = callback;
	}
}
