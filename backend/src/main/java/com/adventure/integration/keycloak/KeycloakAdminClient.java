package com.adventure.integration.keycloak;

import java.net.URI;
import java.util.List;
import java.util.Map;

import com.adventure.integration.keycloak.config.KeycloakAdminProperties;
import com.adventure.integration.keycloak.dto.KeycloakCredentialRepresentation;
import com.adventure.integration.keycloak.dto.KeycloakUserRepresentation;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Component
public class KeycloakAdminClient {

	private final RestClient restClient;
	private final KeycloakAdminProperties props;

	public KeycloakAdminClient(RestClient.Builder builder, KeycloakAdminProperties props) {
		this.restClient = builder.baseUrl(props.serverUrl()).build();
		this.props = props;
	}

	public String createUser(String username, String email, String firstName, String lastName, String rawPassword, String roleName) {
		String adminToken = fetchAdminToken();

		KeycloakCredentialRepresentation credential = new KeycloakCredentialRepresentation(
			"password",
			rawPassword,
			false
		);



		KeycloakUserRepresentation userPayload = new KeycloakUserRepresentation(
			null,
			username,
			email,
			firstName,
			lastName,
			true,
			true,
			List.of(credential)
		);

		ResponseEntity<Void> response = restClient.post()
			.uri("/admin/realms/{realm}/users", props.realm())
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
			.contentType(MediaType.APPLICATION_JSON)
			.body(userPayload)
			.retrieve()
			.toBodilessEntity();

		String userId = extractUserId(response.getHeaders().getLocation(), username, adminToken);
		assignRealmRole(userId, roleName != null ? roleName : props.defaultRole(), adminToken);
		return userId;
	}

	public void deleteUser(String userId) {
		String adminToken = fetchAdminToken();
		restClient.delete()
			.uri("/admin/realms/{realm}/users/{userId}", props.realm(), userId)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
			.retrieve()
			.toBodilessEntity();
	}

	private String fetchAdminToken() {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", "password");
		form.add("client_id", props.clientId());
		form.add("username", props.username());
		form.add("password", props.password());

		@SuppressWarnings("unchecked")
		Map<String,Object> body = restClient.post()
			.uri("/realms/{realm}/protocol/openid-connect/token", props.adminRealm())
			.contentType(MediaType.APPLICATION_FORM_URLENCODED)
			.body(form)
			.retrieve()
			.body(Map.class);

		if (body == null || body.get("access_token") == null || ((String)body.get("access_token")).isBlank()) {
			throw new IllegalStateException("Failed to obtain Keycloak admin token");
		}
		return (String)body.get("access_token");
	}

	private String extractUserId(URI location, String username, String adminToken) {
		if (location != null) {
			String path = location.getPath();
			int lastSlash = path.lastIndexOf('/');
			if (lastSlash >= 0 && lastSlash < path.length() - 1) {
				return path.substring(lastSlash + 1);
			}
		}

		KeycloakUserRepresentation[] users = restClient.get()
			.uri(uriBuilder -> uriBuilder
				.path("/admin/realms/{realm}/users")
				.queryParam("username", username)
				.queryParam("exact", true)
				.build(props.realm()))
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
			.retrieve()
			.body(KeycloakUserRepresentation[].class);

		if (users == null || users.length == 0 || users[0].id() == null || users[0].id().isBlank()) {
			throw new IllegalStateException("Created user ID not found in Keycloak for username: " + username);
		}
		return users[0].id();
	}

	private void assignRealmRole(String userId, String roleName, String adminToken) {
		@SuppressWarnings("unchecked")
		Map<String,Object> role = restClient.get()
			.uri("/admin/realms/{realm}/roles/{roleName}", props.realm(), roleName)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
			.retrieve()
			.body(Map.class);

		if (role == null || role.get("id") == null) {
			throw new IllegalStateException("Role not found in Keycloak realm: " + roleName);
		}

		restClient.post()
			.uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm", props.realm(), userId)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + adminToken)
			.contentType(MediaType.APPLICATION_JSON)
			.body(List.of(role))
			.retrieve()
			.toBodilessEntity();
	}
}