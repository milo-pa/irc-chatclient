package chatclient.network;

import chatclient.App;
import chatclient.responses.*;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class ApiClient {
	private final HttpClient httpClient;
	
	/*
	TODO: lots of duplicate-ish code with the HttpRequest creation
	Would it be better to make a super function that takes in all the parameters?
	 */
	
	public ApiClient() {
		httpClient = HttpClient.newBuilder()
				.followRedirects(HttpClient.Redirect.NORMAL)
				.version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(Duration.ofSeconds(10))
				.build();
	}
	
	public LoginResponse login(String username, String password) {
		// Create payload
		JsonObject jo = new JsonObject();
		jo.addProperty("username", username);
		jo.addProperty("password", password);
		
		// Create login request w/ payload
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/users/login/app".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(jo.toString()))
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, LoginResponse.class);
	}
	
	public ListMessages fetchMessages(int roomId) {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d/messages".formatted(Constants.API_DOMAIN, roomId)))
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.GET()
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, ListMessages.class);
	}
	
	public CreateRoom makeRoom(String roomName) {
		// Create payload
		JsonObject payload = new JsonObject();
		payload.addProperty("room_name", roomName);
		
		// Create createRoom request w/ payload
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, CreateRoom.class);
	}
	
	public DeleteRoom removeRoom(int roomId) {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d".formatted(Constants.API_DOMAIN, roomId)))
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.DELETE()
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, DeleteRoom.class);
	}
	
	public RenameRoom renameRoom(int roomId, String newName) {
		// Create payload
		JsonObject payload = new JsonObject();
		payload.addProperty("room_name", newName);
		
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d".formatted(Constants.API_DOMAIN, roomId)))
				.header("Content-Type", "application/json")
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.PUT(HttpRequest.BodyPublishers.ofString(payload.toString()))
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, RenameRoom.class);
	}
	
	public ListRooms fetchRooms() {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms".formatted(Constants.API_DOMAIN)))
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.GET()
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, ListRooms.class);
	}
	
	public ListUsers fetchUsers(int roomId) {
		// Create get rooms request
		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create("%s/api/rooms/%d/users".formatted(Constants.API_DOMAIN, roomId)))
				.header("Authorization", "Bearer %s".formatted(UserSession.getInstance().getToken()))
				.GET()
				.build();
		
		// Send request and store response
		String response = sendHTTPRequest(request);
		return new Gson().fromJson(response, ListUsers.class);
	}
	
	private String sendHTTPRequest(HttpRequest request) {
		HttpResponse<String> response;
		try {
			response = this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException | InterruptedException e) {
			throw new RuntimeException(e.getMessage(), e);
		}
//		System.out.println(response.body());
		return response.body();
	}
}
