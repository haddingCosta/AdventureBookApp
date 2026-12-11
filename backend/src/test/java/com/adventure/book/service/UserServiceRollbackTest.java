package com.adventure.book.service;

import com.adventure.book.dto.requests.CreateUserRequestDto;
import com.adventure.book.mapper.UserMapper;
import com.adventure.book.model.UserEntity;
import com.adventure.book.model.UserType;
import com.adventure.book.repository.UserRepository;
import com.adventure.integration.keycloak.KeycloakAdminClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceRollbackTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private UserMapper userMapper;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private KeycloakAdminClient keycloakAdminClient;

	@InjectMocks
	private UserService userService;

	@Test
	void shouldRollbackKeycloakUserWhenDatabaseSaveFails() {
		CreateUserRequestDto request = new CreateUserRequestDto(
			"Hadding Tester",
			"hadding_test",
			"hadding@test.local",
			"StrongPassword123!",
			UserType.GAMER
		);

		when(userRepository.existsByUsername("hadding_test")).thenReturn(false);
		when(userRepository.existsByEmail("hadding@test.local")).thenReturn(false);
		when(passwordEncoder.encode("StrongPassword123!")).thenReturn("encoded-pass");
		when(keycloakAdminClient.createUser(
			"hadding_test",
			"hadding@test.local",
			"Hadding",
			"Tester",
			"StrongPassword123!",
			"GAMER"
		)).thenReturn("kc-user-123");

		DataIntegrityViolationException dbError =
			new DataIntegrityViolationException("Unique constraint violation");
		when(userRepository.save(any(UserEntity.class))).thenThrow(dbError);

		DataIntegrityViolationException thrown = assertThrows(
			DataIntegrityViolationException.class,
			() -> userService.create(request)
		);

		assertEquals(dbError, thrown);
		verify(keycloakAdminClient, times(1)).deleteUser("kc-user-123");
		verifyNoMoreInteractions(userMapper);
	}
}