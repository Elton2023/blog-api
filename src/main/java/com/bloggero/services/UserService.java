package com.bloggero.services;

import java.util.List;

import com.bloggero.payloads.UserDto;

public interface UserService {
	UserDto registerUser(UserDto userDto);

	UserDto updateUser(UserDto userDto, Integer userId);

	UserDto getUserById(Integer userId);

	List<UserDto> getAllUsers();

	void deleteUser(Integer userId);
}
