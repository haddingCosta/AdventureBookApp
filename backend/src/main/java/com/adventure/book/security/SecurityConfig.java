package com.adventure.book.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Security configuration class supporting OAuth2 Resource Server with JWT validation.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	/**
	 * Configures the security filter chain to validate OAuth2 JWT tokens.
	 *
	 * @param http the HttpSecurity object to configure
	 * @return the configured SecurityFilterChain
	 * @throws Exception if an error occurs during configuration
	 */
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			// Disable CSRF for stateless REST API
			.csrf(csrf -> csrf.disable())

			// Stateless session management
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

			// Endpoint authorization rules
			.authorizeHttpRequests(auth -> auth
				// Allow public access to Swagger UI and OpenAPI documentation
				.requestMatchers(
					"/swagger-ui/**",
					"/v3/api-docs/**",
					"/swagger-ui.html"
				).permitAll()
				.requestMatchers("/api/books/**").permitAll()
				.requestMatchers("/api/adventure/**").authenticated()
				.anyRequest().authenticated()
			)

			// Configure application as an OAuth2 Resource Server to validate JWT tokens
			.oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));

		return http.build();
	}
}