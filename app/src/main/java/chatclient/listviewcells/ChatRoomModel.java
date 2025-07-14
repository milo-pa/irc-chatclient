package chatclient.listviewcells;

import javafx.beans.property.*;

import java.time.LocalDateTime;

public class ChatRoomModel {
	private final StringProperty roomName = new SimpleStringProperty();
	private final IntegerProperty ownerId = new SimpleIntegerProperty();
	private final IntegerProperty roomId = new SimpleIntegerProperty();
	private final IntegerProperty numUsers = new SimpleIntegerProperty();
	private final ObjectProperty<LocalDateTime> timeCreated = new SimpleObjectProperty<>();
	
	public ChatRoomModel(String roomName, int ownerId, int roomId, int numUsers, LocalDateTime timeCreated) {
		this.roomName.set(roomName);
		this.ownerId.set(ownerId);
		this.roomId.set(roomId);
		this.numUsers.set(numUsers);
		this.timeCreated.set(timeCreated);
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
	
	public int getNumUsers() {
		return numUsers.get();
	}
	
	public IntegerProperty numUsersProperty() {
		return numUsers;
	}
	
	public LocalDateTime getTimeCreated() {
		return this.timeCreated.get();
	}
	
	public ObjectProperty<LocalDateTime> timeCreatedProperty() {
		return this.timeCreated;
	}
}
