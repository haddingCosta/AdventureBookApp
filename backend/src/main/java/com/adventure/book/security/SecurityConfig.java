package com.adventure.book.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Security configuration class supporting optional OAuth2 Resource Server with JWT validation.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Value("${app.security.jwt-enabled:false}")
	private boolean jwtEnabled;

	/**
	 * Configures the security filter chain based on whether JWT validation is enabled.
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
			.authorizeHttpRequests(auth -> {
				auth.requestMatchers(
					"/swagger-ui/**",
					"/v3/api-docs/**",
					"/swagger-ui.html"
				).permitAll();

				if (jwtEnabled) {
					auth.requestMatchers("/api/books/**", "/api/import/**").permitAll()
						.requestMatchers("/api/adventure/**").authenticated()
						.anyRequest().authenticated();
				} else {
					auth.anyRequest().permitAll();
				}
			});

		if (jwtEnabled) {
			http.oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()));
		}

		return http.build();
	}
}