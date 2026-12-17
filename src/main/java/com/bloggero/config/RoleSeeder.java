package com.bloggero.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.bloggero.entities.Role;
import com.bloggero.repositories.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Makes sure the ADMIN and NORMAL roles exist, so new users can register on a fresh database. */
@Slf4j
@Component
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {

	private final RoleRepository roleRepository;

	@Override
	public void run(String... args) {
		roleRepository.saveAll(List.of(
				new Role(AppConstants.ADMIN_ROLE_ID, AppConstants.ADMIN_ROLE),
				new Role(AppConstants.NORMAL_ROLE_ID, AppConstants.NORMAL_ROLE)));
		log.info("Roles ready: {}, {}", AppConstants.ADMIN_ROLE, AppConstants.NORMAL_ROLE);
	}
}
