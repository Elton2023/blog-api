package com.bloggero.services.impl;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bloggero.entities.Comment;
import com.bloggero.entities.Post;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.CommentDto;
import com.bloggero.repositories.CommentRepository;
import com.bloggero.repositories.PostRepository;
import com.bloggero.services.CommentService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

	private final PostRepository postRepository;
	private final CommentRepository commentRepository;
	private final ModelMapper modelMapper;

	@Override
	public CommentDto createComment(CommentDto commentDto, Integer postId) {
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
		Comment comment = new Comment();
		comment.setContent(commentDto.getContent());
		comment.setPost(post);
		return modelMapper.map(commentRepository.save(comment), CommentDto.class);
	}

	@Override
	public void deleteComment(Integer commentId) {
		Comment comment = commentRepository.findById(commentId)
				.orElseThrow(() -> new ResourceNotFoundException("Comment", "id", commentId));
		commentRepository.delete(comment);
	}
}
