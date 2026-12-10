package com.adventure.book.security;

import com.adventure.book.model.UserEntity;
import com.adventure.book.repository.UserRepository;
import java.util.NoSuchElementException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Resolves the currently authenticated domain user from the Spring Security context.
 */
@Component
@RequiredArgsConstructor
public class CurrentUserProvider {

	private static final String ANONYMOUS_USER = "anonymousUser";

	private final UserRepository userRepository;

	/**
	 * Returns the persisted UserEntity for the active authentication principal.
	 *
	 * @throws IllegalStateException if there is no authenticated non-anonymous user
	 * @throws NoSuchElementException if no matching user record exists in the repository
	 */
	public UserEntity getCurrentUser() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null
			|| !authentication.isAuthenticated()
			|| authentication instanceof AnonymousAuthenticationToken
			|| authentication.getName() == null
			|| authentication.getName().isBlank()
			|| ANONYMOUS_USER.equalsIgnoreCase(authentication.getName())) {
			throw new IllegalStateException("User is not authenticated.");
		}

		String principalName = authentication.getName().trim();
		return userRepository.findByUsername(principalName)
			.or(() -> userRepository.findByEmail(principalName))
			.orElseThrow(() -> new NoSuchElementException("User not found: " + principalName));
	}
}