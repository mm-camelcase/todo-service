package com.mm.todo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.RequestEntity;

/**
 * A plain install: no profile and no token issuer. The app must start, and refuse every API call.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class DefaultProfileAccessTests {

	@Autowired
	private TestRestTemplate http;

	@Test
	void apiCallWithoutATokenIsRefused() {
		assertThat(http.getForEntity("/api/todos", String.class).getStatusCode())
				.isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void apiCallWithATokenNobodyCanCheckIsRefused() {
		RequestEntity<Void> request = RequestEntity.get("/api/todos")
				.headers(headers -> headers.setBearerAuth("any-token")).build();

		assertThat(http.exchange(request, String.class).getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}

	@Test
	void homePageHealthAndSwaggerStillAnswer() {
		for (String path : List.of("/", "/actuator/health", "/swagger-ui/index.html", "/v3/api-docs")) {
			assertThat(http.getForEntity(path, String.class).getStatusCode()).as(path).isEqualTo(HttpStatus.OK);
		}
	}

}
