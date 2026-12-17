package com.bloggero.controllers;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bloggero.exceptions.ApiException;
import com.bloggero.payloads.JwtRequest;
import com.bloggero.payloads.JwtResponse;
import com.bloggero.payloads.UserDto;
import com.bloggero.security.CustomUserDetails;
import com.bloggero.security.JwtTokenHelper;
import com.bloggero.services.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final JwtTokenHelper jwtTokenHelper;
	private final UserService userService;
	private final ModelMapper modelMapper;

	@Operation(summary = "Log in with email and password and receive a JWT")
	@PostMapping("/login")
	public ResponseEntity<JwtResponse> login(@Valid @RequestBody JwtRequest request) {
		Authentication authentication;
		try {
			authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
		} catch (AuthenticationException e) {
			throw new ApiException("Invalid username or password");
		}
		CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
		String token = jwtTokenHelper.generateToken(userDetails);
		UserDto user = modelMapper.map(userDetails.getUser(), UserDto.class);
		return ResponseEntity.ok(new JwtResponse(token, user));
	}

	@Operation(summary = "Register a new user account")
	@PostMapping("/register")
	public ResponseEntity<UserDto> register(@Valid @RequestBody UserDto userDto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerUser(userDto));
	}
}
