package com.bloggero.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bloggero.entities.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
}
