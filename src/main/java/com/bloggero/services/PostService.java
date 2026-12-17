package com.bloggero.services;

import java.util.List;

import com.bloggero.payloads.PostDto;
import com.bloggero.payloads.PostResponse;

public interface PostService {
	PostDto createPost(PostDto postDto, String authorEmail, Integer categoryId);

	PostDto getPost(Integer postId);

	PostResponse getAllPosts(int pageNumber, int pageSize, String sortBy, String sortDir);

	PostResponse getPostsByCategory(Integer categoryId, int pageNumber, int pageSize);

	PostResponse getPostsByUser(Integer userId, int pageNumber, int pageSize);

	List<PostDto> searchPosts(String keyword);

	PostDto updatePost(PostDto postDto, Integer postId);

	void deletePost(Integer postId);
}
