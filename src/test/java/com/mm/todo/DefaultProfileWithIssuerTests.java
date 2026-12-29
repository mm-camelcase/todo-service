package com.mm.todo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.RequestEntity;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

/**
 * No profile, but tokens can be checked. A valid token is accepted and any other is refused.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class DefaultProfileWithIssuerTests {

	@Autowired
	private TestRestTemplate http;

	@Test
	void validTokenIsAccepted() {
		assertThat(getTodosWithToken("valid")).isEqualTo(HttpStatus.OK);
	}

	@Test
	void forgedTokenIsRefused() {
		assertThat(getTodosWithToken("forged")).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	private HttpStatusCode getTodosWithToken(String token) {
		RequestEntity<Void> request = RequestEntity.get("/api/todos")
				.headers(headers -> headers.setBearerAuth(token)).build();

		return http.exchange(request, String.class).getStatusCode();
	}

	@TestConfiguration
	static class Issuer {

		@Bean
		JwtDecoder jwtDecoder() {
			return token -> {
				if (!"valid".equals(token)) {
					throw new BadJwtException("Not a valid token");
				}
				return Jwt.withTokenValue(token).header("alg", "none").subject("viewer")
						.claim("resource_access", Map.of("static-app", Map.of("roles", List.of("api-viewer"))))
						.build();
			};
		}

	}

}
