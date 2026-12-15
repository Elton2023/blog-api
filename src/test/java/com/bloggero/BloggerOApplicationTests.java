package com.bloggero;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** End-to-end flow on an in-memory database: register, log in, create a category and a post, comment. */
@SpringBootTest
@AutoConfigureMockMvc
class BloggerOApplicationTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void registerLoginAndPublishPost() throws Exception {
		mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Jane Doe\",\"email\":\"jane@example.com\",\"password\":\"secret123\",\"about\":\"Writer\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.password").doesNotExist())
				.andExpect(jsonPath("$.roles[0].name").value("ROLE_NORMAL"));

		String loginBody = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"jane@example.com\",\"password\":\"secret123\"}"))
				.andExpect(status().isOk())
				.andReturn().getResponse().getContentAsString();
		String token = objectMapper.readTree(loginBody).get("token").asText();
		assertThat(token).isNotBlank();
		String bearer = "Bearer " + token;

		String categoryBody = mockMvc.perform(post("/api/categories").header("Authorization", bearer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"categoryTitle\":\"Java\",\"categoryDescription\":\"All about Java\"}"))
				.andExpect(status().isCreated())
				.andReturn().getResponse().getContentAsString();
		int categoryId = objectMapper.readTree(categoryBody).get("categoryId").asInt();

		String postBody = mockMvc.perform(post("/api/categories/" + categoryId + "/posts").header("Authorization", bearer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Hello Spring\",\"content\":\"My first post\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.user.email").value("jane@example.com"))
				.andReturn().getResponse().getContentAsString();
		JsonNode createdPost = objectMapper.readTree(postBody);
		int postId = createdPost.get("postId").asInt();

		mockMvc.perform(post("/api/posts/" + postId + "/comments").header("Authorization", bearer)
				.contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"Great read\"}"))
				.andExpect(status().isCreated());

		mockMvc.perform(get("/api/posts/" + postId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.comments[0].content").value("Great read"));

		mockMvc.perform(get("/api/posts/search").param("keyword", "spring"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].title").value("Hello Spring"));
	}

	@Test
	void loginWithWrongPassword_returns400() throws Exception {
		mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"nobody@example.com\",\"password\":\"wrong\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Invalid username or password"));
	}
}
