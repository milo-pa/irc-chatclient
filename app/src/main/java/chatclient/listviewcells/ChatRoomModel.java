package chatclient.listviewcells;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ChatRoomModel {
	private final StringProperty roomName = new SimpleStringProperty();
	private final IntegerProperty ownerId = new SimpleIntegerProperty();
	private final IntegerProperty roomId = new SimpleIntegerProperty();
	
	public ChatRoomModel(String roomName, int ownerId, int roomId) {
		this.roomName.set(roomName);
		this.ownerId.set(ownerId);
		this.roomId.set(roomId);
	}
	
	public void setRoomName(String roomName) {
		this.roomName.set(roomName);
	}
	
	public String getRoomName() {
		return roomName.get();
	}
	
	public StringProperty roomNameProperty() {
		return roomName;
	}
	
	public int getOwnerId() {
		return ownerId.get();
	}
	
	public IntegerProperty ownerIdProperty() {
		return ownerId;
	}
	
	public int getRoomId() {
		return roomId.get();
	}
	
	public IntegerProperty roomIdProperty() {
		return roomId;
	}
}
