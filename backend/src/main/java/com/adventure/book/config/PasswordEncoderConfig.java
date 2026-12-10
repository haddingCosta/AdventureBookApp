package com.adventure.book.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Provides password hashing configuration for user credential storage.
 */
@Configuration
public class PasswordEncoderConfig {

	/**
	 * Exposes a BCryptPasswordEncoder bean for encoding user passwords.
	 */
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
