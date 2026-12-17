package com.bloggero.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bloggero.entities.Comment;

public interface CommentRepository extends JpaRepository<Comment, Integer> {
}
