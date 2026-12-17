package com.bloggero.controllers;

import java.security.Principal;
import java.util.List;

import javax.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bloggero.config.AppConstants;
import com.bloggero.payloads.ApiResponse;
import com.bloggero.payloads.PostDto;
import com.bloggero.payloads.PostResponse;
import com.bloggero.services.PostService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Posts")
public class PostController {

	private final PostService postService;

	@Operation(summary = "Create a post in a category, authored by the logged-in user")
	@PostMapping("/categories/{categoryId}/posts")
	public ResponseEntity<PostDto> createPost(@Valid @RequestBody PostDto postDto, @PathVariable Integer categoryId,
			Principal principal) {
		return ResponseEntity.status(HttpStatus.CREATED)
				.body(postService.createPost(postDto, principal.getName(), categoryId));
	}

	@Operation(summary = "List posts, paged and sorted")
	@GetMapping("/posts")
	public ResponseEntity<PostResponse> getAllPosts(
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int pageNumber,
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int pageSize,
			@RequestParam(defaultValue = AppConstants.DEFAULT_SORT_BY) String sortBy,
			@RequestParam(defaultValue = AppConstants.DEFAULT_SORT_DIR) String sortDir) {
		return ResponseEntity.ok(postService.getAllPosts(pageNumber, pageSize, sortBy, sortDir));
	}

	@GetMapping("/posts/{postId}")
	public ResponseEntity<PostDto> getPost(@PathVariable Integer postId) {
		return ResponseEntity.ok(postService.getPost(postId));
	}

	@GetMapping("/users/{userId}/posts")
	public ResponseEntity<PostResponse> getPostsByUser(@PathVariable Integer userId,
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int pageNumber,
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int pageSize) {
		return ResponseEntity.ok(postService.getPostsByUser(userId, pageNumber, pageSize));
	}

	@GetMapping("/categories/{categoryId}/posts")
	public ResponseEntity<PostResponse> getPostsByCategory(@PathVariable Integer categoryId,
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int pageNumber,
			@RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int pageSize) {
		return ResponseEntity.ok(postService.getPostsByCategory(categoryId, pageNumber, pageSize));
	}

	@Operation(summary = "Search posts by title")
	@GetMapping("/posts/search")
	public ResponseEntity<List<PostDto>> searchPosts(@RequestParam String keyword) {
		return ResponseEntity.ok(postService.searchPosts(keyword));
	}

	@PutMapping("/posts/{postId}")
	public ResponseEntity<PostDto> updatePost(@Valid @RequestBody PostDto postDto, @PathVariable Integer postId) {
		return ResponseEntity.ok(postService.updatePost(postDto, postId));
	}

	@DeleteMapping("/posts/{postId}")
	public ResponseEntity<ApiResponse> deletePost(@PathVariable Integer postId) {
		postService.deletePost(postId);
		return ResponseEntity.ok(new ApiResponse("Post deleted", true));
	}
}
