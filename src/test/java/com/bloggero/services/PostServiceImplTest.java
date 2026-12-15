package com.bloggero.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.bloggero.entities.Category;
import com.bloggero.entities.Post;
import com.bloggero.entities.User;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.PostDto;
import com.bloggero.payloads.PostResponse;
import com.bloggero.repositories.CategoryRepository;
import com.bloggero.repositories.PostRepository;
import com.bloggero.repositories.UserRepository;
import com.bloggero.services.impl.PostServiceImpl;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

	@Mock
	private PostRepository postRepository;
	@Mock
	private UserRepository userRepository;
	@Mock
	private CategoryRepository categoryRepository;

	private PostServiceImpl postService;

	private User author;
	private Category category;

	@BeforeEach
	void setUp() {
		postService = new PostServiceImpl(postRepository, userRepository, categoryRepository, new ModelMapper());
		author = new User();
		author.setId(1);
		author.setEmail("jane@example.com");
		author.setName("Jane");
		category = new Category();
		category.setCategoryId(7);
		category.setCategoryTitle("Java");
	}

	@Test
	void createPost_setsAuthorCategoryDateAndDefaultImage() {
		PostDto input = new PostDto();
		input.setTitle("Hello");
		input.setContent("First post");
		when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(author));
		when(categoryRepository.findById(7)).thenReturn(Optional.of(category));
		when(postRepository.save(any(Post.class))).thenAnswer(inv -> {
			Post p = inv.getArgument(0);
			p.setPostId(42);
			return p;
		});

		PostDto created = postService.createPost(input, "jane@example.com", 7);

		ArgumentCaptor<Post> saved = ArgumentCaptor.forClass(Post.class);
		verify(postRepository).save(saved.capture());
		assertThat(saved.getValue().getUser()).isSameAs(author);
		assertThat(saved.getValue().getCategory()).isSameAs(category);
		assertThat(saved.getValue().getAddedDate()).isNotNull();
		assertThat(created.getPostId()).isEqualTo(42);
		assertThat(created.getImageName()).isEqualTo("default.png");
		assertThat(created.getUser().getEmail()).isEqualTo("jane@example.com");
	}

	@Test
	void createPost_unknownCategory_throwsNotFound() {
		when(userRepository.findByEmail("jane@example.com")).thenReturn(Optional.of(author));
		when(categoryRepository.findById(99)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> postService.createPost(new PostDto(), "jane@example.com", 99))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("Category");
		verify(postRepository, never()).save(any());
	}

	@Test
	void getPost_missing_throwsNotFound() {
		when(postRepository.findById(5)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> postService.getPost(5)).isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void getAllPosts_appliesPagingAndDescendingSort() {
		Post post = new Post();
		post.setPostId(1);
		post.setTitle("A");
		when(postRepository.findAll(any(Pageable.class)))
				.thenReturn(new PageImpl<>(List.of(post), PageRequest.of(2, 5), 11));

		PostResponse response = postService.getAllPosts(2, 5, "title", "desc");

		ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
		verify(postRepository).findAll(pageable.capture());
		assertThat(pageable.getValue().getPageNumber()).isEqualTo(2);
		assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by("title").descending());
		assertThat(response.getContent()).hasSize(1);
		assertThat(response.getTotalElements()).isEqualTo(11);
		assertThat(response.getTotalPages()).isEqualTo(3);
		assertThat(response.isLastPage()).isTrue();
	}

	@Test
	void getPostsByUser_usesRequestedPageNotUserId() {
		when(userRepository.findById(1)).thenReturn(Optional.of(author));
		when(postRepository.findByUser(eq(author), any(Pageable.class))).thenReturn(new PageImpl<>(List.of()));

		postService.getPostsByUser(1, 0, 10);

		verify(postRepository).findByUser(author, PageRequest.of(0, 10));
	}

	@Test
	void updatePost_keepsExistingImageWhenNoneGiven() {
		Post existing = new Post();
		existing.setPostId(3);
		existing.setImageName("cover.png");
		when(postRepository.findById(3)).thenReturn(Optional.of(existing));
		when(postRepository.save(existing)).thenReturn(existing);
		PostDto changes = new PostDto();
		changes.setTitle("New title");
		changes.setContent("New content");

		PostDto updated = postService.updatePost(changes, 3);

		assertThat(updated.getTitle()).isEqualTo("New title");
		assertThat(updated.getContent()).isEqualTo("New content");
		assertThat(updated.getImageName()).isEqualTo("cover.png");
	}
}
