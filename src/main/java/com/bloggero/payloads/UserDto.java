package com.bloggero.payloads;

import java.util.HashSet;
import java.util.Set;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {

	private Integer id;

	@NotBlank
	@Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
	private String name;

	@NotBlank
	@Email(message = "Email address is not valid")
	private String email;

	/** Accepted on input, never returned in responses. */
	@NotBlank
	@Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	private String password;

	@NotBlank
	private String about;

	private Set<RoleDto> roles = new HashSet<>();
}
