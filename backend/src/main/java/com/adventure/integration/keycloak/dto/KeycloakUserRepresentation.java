package com.adventure.integration.keycloak.dto;

import com.adventure.integration.keycloak.dto.KeycloakCredentialRepresentation;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record KeycloakUserRepresentation(
	String id,
	String username,
	String email,
	String firstName,
	String lastName,
	Boolean emailVerified,
	Boolean enabled,
	List<KeycloakCredentialRepresentation> credentials
) {
}