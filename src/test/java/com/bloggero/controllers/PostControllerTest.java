package com.bloggero.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.bloggero.config.SecurityConfig;
import com.bloggero.exceptions.ResourceNotFoundException;
import com.bloggero.payloads.PostDto;
import com.bloggero.payloads.PostResponse;
import com.bloggero.security.CustomUserDetailsService;
import com.bloggero.security.JwtAuthenticationEntryPoint;
import com.bloggero.security.JwtAuthenticationFilter;
import com.bloggero.security.JwtTokenHelper;
import com.bloggero.services.PostService;

@WebMvcTest(PostController.class)
@Import({ SecurityConfig.class, JwtAuthenticationFilter.class, JwtAuthenticationEntryPoint.class })
class PostControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private PostService postService;
	@MockBean
	private JwtTokenHelper jwtTokenHelper;
	@MockBean
	private CustomUserDetailsService userDetailsService;

	private static PostDto postDto(int id, String title) {
		PostDto dto = new PostDto();
		dto.setPostId(id);
		dto.setTitle(title);
		dto.setContent("Body");
		return dto;
	}

	@Test
	void listPosts_isPublicAndReturnsPage() throws Exception {
		when(postService.getAllPosts(0, 10, "postId", "asc"))
				.thenReturn(new PostResponse(List.of(postDto(1, "Hello")), 0, 10, 1, 1, true));

		mockMvc.perform(get("/api/posts"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content[0].title").value("Hello"))
				.andExpect(jsonPath("$.totalElements").value(1));
	}

	@Test
	void getPost_missing_returns404() throws Exception {
		when(postService.getPost(9)).thenThrow(new ResourceNotFoundException("Post", "id", 9));

		mockMvc.perform(get("/api/posts/9"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.success").value(false));
	}

	@Test
	void createPost_withoutToken_returns401() throws Exception {
		mockMvc.perform(post("/api/categories/1/posts")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Hi\",\"content\":\"Body\"}"))
				.andExpect(status().isUnauthorized());
		verifyNoInteractions(postService);
	}

	@Test
	@WithMockUser(username = "jane@example.com")
	void createPost_authenticated_returns201AndUsesLoggedInUser() throws Exception {
		when(postService.createPost(any(PostDto.class), eq("jane@example.com"), eq(1))).thenReturn(postDto(5, "Hi"));

		mockMvc.perform(post("/api/categories/1/posts")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Hi\",\"content\":\"Body\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.postId").value(5));
	}

	@Test
	@WithMockUser
	void createPost_blankTitle_returns400() throws Exception {
		mockMvc.perform(post("/api/categories/1/posts")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"\",\"content\":\"Body\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").exists());
	}
}
