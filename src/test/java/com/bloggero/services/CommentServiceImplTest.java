package com.bloggero.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import com.bloggero.entities.Comment;
import com.bloggero.entities.Post;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.CommentDto;
import com.bloggero.repositories.CommentRepository;
import com.bloggero.repositories.PostRepository;
import com.bloggero.services.impl.CommentServiceImpl;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

	@Mock
	private PostRepository postRepository;
	@Mock
	private CommentRepository commentRepository;

	@Test
	void createComment_attachesCommentToPost() {
		CommentServiceImpl service = new CommentServiceImpl(postRepository, commentRepository, new ModelMapper());
		Post post = new Post();
		post.setPostId(4);
		when(postRepository.findById(4)).thenReturn(Optional.of(post));
		when(commentRepository.save(any(Comment.class))).thenAnswer(inv -> {
			Comment c = inv.getArgument(0);
			c.setId(10);
			return c;
		});

		CommentDto result = service.createComment(new CommentDto(null, "Nice post"), 4);

		assertThat(result.getId()).isEqualTo(10);
		assertThat(result.getContent()).isEqualTo("Nice post");
		verify(commentRepository).save(org.mockito.ArgumentMatchers.argThat(c -> c.getPost() == post));
	}

	@Test
	void deleteComment_missing_throwsNotFound() {
		CommentServiceImpl service = new CommentServiceImpl(postRepository, commentRepository, new ModelMapper());
		when(commentRepository.findById(1)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> service.deleteComment(1)).isInstanceOf(ResourceNotFoundException.class);
	}
}
