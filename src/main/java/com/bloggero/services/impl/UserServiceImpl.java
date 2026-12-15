package com.bloggero.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bloggero.config.AppConstants;
import com.bloggero.entities.Role;
import com.bloggero.entities.User;
import com.bloggero.exceptions.ApiException;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.UserDto;
import com.bloggero.repositories.RoleRepository;
import com.bloggero.repositories.UserRepository;
import com.bloggero.services.UserService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final ModelMapper modelMapper;
	private final PasswordEncoder passwordEncoder;

	@Override
	public UserDto registerUser(UserDto userDto) {
		if (userRepository.existsByEmail(userDto.getEmail())) {
			throw new ApiException("An account with this email already exists");
		}
		Role normalRole = roleRepository.findById(AppConstants.NORMAL_ROLE_ID)
				.orElseThrow(() -> new ResourceNotFoundException("Role", "id", AppConstants.NORMAL_ROLE_ID));

		User user = new User();
		user.setName(userDto.getName());
		user.setEmail(userDto.getEmail());
		user.setAbout(userDto.getAbout());
		user.setPassword(passwordEncoder.encode(userDto.getPassword()));
		user.getRoles().add(normalRole);

		return toDto(userRepository.save(user));
	}

	@Override
	public UserDto updateUser(UserDto userDto, Integer userId) {
		User user = findUser(userId);
		user.setName(userDto.getName());
		user.setEmail(userDto.getEmail());
		user.setAbout(userDto.getAbout());
		user.setPassword(passwordEncoder.encode(userDto.getPassword()));
		return toDto(userRepository.save(user));
	}

	@Override
	public UserDto getUserById(Integer userId) {
		return toDto(findUser(userId));
	}

	@Override
	public List<UserDto> getAllUsers() {
		return userRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
	}

	@Override
	public void deleteUser(Integer userId) {
		userRepository.delete(findUser(userId));
	}

	private User findUser(Integer userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
	}

	private UserDto toDto(User user) {
		return modelMapper.map(user, UserDto.class);
	}
}
