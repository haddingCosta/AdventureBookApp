package com.adventure.integration.keycloak.dto;

import java.util.List;

public record KeycloakCredentialRepresentation(
	String type,
	String value,
	boolean temporary
) {
}