package com.adventure.book;

import com.adventure.integration.keycloak.config.KeycloakAdminProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = {"com.adventure.book", "com.adventure.integration"})
@EnableConfigurationProperties(KeycloakAdminProperties.class)
public class AdventureBookApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdventureBookApplication.class, args);
	}
}