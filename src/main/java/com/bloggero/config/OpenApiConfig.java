package com.bloggero.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/** Swagger UI at /swagger-ui.html, with an "Authorize" button that takes a JWT. */
@Configuration
public class OpenApiConfig {

	private static final String BEARER = "bearerAuth";

	@Bean
	public OpenAPI bloggerOpenApi() {
		return new OpenAPI()
				.info(new Info()
						.title("BloggerO API")
						.description("REST API for a blogging platform: users, categories, posts and comments, secured with JWT.")
						.version("1.0.0")
						.contact(new Contact().name("Elton Fernandes").url("https://github.com/Elton2023")))
				.addSecurityItem(new SecurityRequirement().addList(BEARER))
				.components(new Components().addSecuritySchemes(BEARER,
						new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")));
	}
}
