package com.bloggero.services.impl;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bloggero.entities.Category;
import com.bloggero.entities.Post;
import com.bloggero.entities.User;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.PostDto;
import com.bloggero.payloads.PostResponse;
import com.bloggero.repositories.CategoryRepository;
import com.bloggero.repositories.PostRepository;
import com.bloggero.repositories.UserRepository;
import com.bloggero.services.PostService;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

	static final String DEFAULT_IMAGE = "default.png";

	private final PostRepository postRepository;
	private final UserRepository userRepository;
	private final CategoryRepository categoryRepository;
	private final ModelMapper modelMapper;

	@Override
	public PostDto createPost(PostDto postDto, String authorEmail, Integer categoryId) {
		User author = userRepository.findByEmail(authorEmail)
				.orElseThrow(() -> new ResourceNotFoundException("User", "email", authorEmail));
		Category category = findCategory(categoryId);

		Post post = new Post();
		post.setTitle(postDto.getTitle());
		post.setContent(postDto.getContent());
		post.setImageName(postDto.getImageName() != null ? postDto.getImageName() : DEFAULT_IMAGE);
		post.setAddedDate(new Date());
		post.setUser(author);
		post.setCategory(category);

		return toDto(postRepository.save(post));
	}

	@Override
	public PostDto getPost(Integer postId) {
		return toDto(findPost(postId));
	}

	@Override
	public PostResponse getAllPosts(int pageNumber, int pageSize, String sortBy, String sortDir) {
		Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
		return toResponse(postRepository.findAll(PageRequest.of(pageNumber, pageSize, sort)));
	}

	@Override
	public PostResponse getPostsByCategory(Integer categoryId, int pageNumber, int pageSize) {
		Category category = findCategory(categoryId);
		return toResponse(postRepository.findByCategory(category, PageRequest.of(pageNumber, pageSize)));
	}

	@Override
	public PostResponse getPostsByUser(Integer userId, int pageNumber, int pageSize) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
		return toResponse(postRepository.findByUser(user, PageRequest.of(pageNumber, pageSize)));
	}

	@Override
	public List<PostDto> searchPosts(String keyword) {
		return postRepository.findByTitleContainingIgnoreCase(keyword).stream()
				.map(this::toDto)
				.collect(Collectors.toList());
	}

	@Override
	public PostDto updatePost(PostDto postDto, Integer postId) {
		Post post = findPost(postId);
		post.setTitle(postDto.getTitle());
		post.setContent(postDto.getContent());
		if (postDto.getImageName() != null) {
			post.setImageName(postDto.getImageName());
		}
		return toDto(postRepository.save(post));
	}

	@Override
	public void deletePost(Integer postId) {
		postRepository.delete(findPost(postId));
	}

	private Post findPost(Integer postId) {
		return postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException("Post", "id", postId));
	}

	private Category findCategory(Integer categoryId) {
		return categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));
	}

	private PostDto toDto(Post post) {
		return modelMapper.map(post, PostDto.class);
	}

	private PostResponse toResponse(Page<Post> page) {
		List<PostDto> content = page.getContent().stream().map(this::toDto).collect(Collectors.toList());
		return new PostResponse(content, page.getNumber(), page.getSize(), page.getTotalElements(),
				page.getTotalPages(), page.isLast());
	}
}
