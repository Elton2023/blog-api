package com.bloggero.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.bloggero.config.AppConstants;
import com.bloggero.entities.Role;
import com.bloggero.entities.User;
import com.bloggero.exceptions.ApiException;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.UserDto;
import com.bloggero.repositories.RoleRepository;
import com.bloggero.repositories.UserRepository;
import com.bloggero.services.impl.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

	@Mock
	private UserRepository userRepository;
	@Mock
	private RoleRepository roleRepository;

	private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	private UserServiceImpl userService;

	@BeforeEach
	void setUp() {
		userService = new UserServiceImpl(userRepository, roleRepository, new ModelMapper(), passwordEncoder);
	}

	private UserDto newUser() {
		UserDto dto = new UserDto();
		dto.setName("Jane Doe");
		dto.setEmail("jane@example.com");
		dto.setPassword("secret123");
		dto.setAbout("Writer");
		return dto;
	}

	@Test
	void registerUser_hashesPasswordAndAssignsNormalRole() {
		Role normal = new Role(AppConstants.NORMAL_ROLE_ID, AppConstants.NORMAL_ROLE);
		when(userRepository.existsByEmail("jane@example.com")).thenReturn(false);
		when(roleRepository.findById(AppConstants.NORMAL_ROLE_ID)).thenReturn(Optional.of(normal));
		when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

		UserDto result = userService.registerUser(newUser());

		verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(u ->
				!u.getPassword().equals("secret123") && passwordEncoder.matches("secret123", u.getPassword())));
		assertThat(result.getRoles()).extracting("name").containsExactly(AppConstants.NORMAL_ROLE);
	}

	@Test
	void registerUser_duplicateEmail_isRejected() {
		when(userRepository.existsByEmail("jane@example.com")).thenReturn(true);

		assertThatThrownBy(() -> userService.registerUser(newUser()))
				.isInstanceOf(ApiException.class)
				.hasMessageContaining("already exists");
		verify(userRepository, never()).save(any());
	}

	@Test
	void updateUser_reHashesNewPassword() {
		User existing = new User();
		existing.setId(1);
		existing.setPassword("old-hash");
		when(userRepository.findById(1)).thenReturn(Optional.of(existing));
		when(userRepository.save(existing)).thenReturn(existing);

		userService.updateUser(newUser(), 1);

		assertThat(passwordEncoder.matches("secret123", existing.getPassword())).isTrue();
		assertThat(existing.getEmail()).isEqualTo("jane@example.com");
	}

	@Test
	void deleteUser_missing_throwsNotFound() {
		when(userRepository.findById(9)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.deleteUser(9)).isInstanceOf(ResourceNotFoundException.class);
	}
}
