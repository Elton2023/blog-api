package com.bloggero.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bloggero.entities.Role;

public interface RoleRepository extends JpaRepository<Role, Integer> {
}
