package com.adventure.integration.keycloak.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.keycloak")
public record KeycloakAdminProperties(
	String serverUrl,
	String realm,
	String adminRealm,
	String clientId,
	String username,
	String password,
	String defaultRole
) {
}