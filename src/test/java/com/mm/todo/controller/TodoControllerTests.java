package com.mm.todo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.mm.todo.config.TestSecurityConfig;
import com.mm.todo.model.Todo;
import com.mm.todo.repository.TodoRepository;

/**
 * The HTTP behaviour of the API, down to the database. The requests skip the security filters and
 * run as an editor, so the result does not depend on which profile is open.
 */
@SpringBootTest
@Import(TestSecurityConfig.class)
class TodoControllerTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private TodoRepository repository;

	private MockMvc mvc;

	private Long existingId;

	@BeforeEach
	void setUp() {
		mvc = MockMvcBuilders.webAppContextSetup(context).build();
		SecurityContextHolder.getContext()
				.setAuthentication(new TestingAuthenticationToken("editor", "n/a", "ROLE_api-editor"));

		repository.deleteAll();
		Todo existing = new Todo();
		existing.setTask("Water the plants");
		existing.setCompleted(false);
		existingId = repository.save(existing).getId();
	}

	@AfterEach
	void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void createWithTheIdOfAnExistingTodoDoesNotOverwriteIt() throws Exception {
		mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"id\": " + existingId + ", \"task\": \"Something else\", \"completed\": true}"))
				.andExpect(status().isOk());

		assertThat(repository.findById(existingId).orElseThrow().getTask()).isEqualTo("Water the plants");
		assertThat(repository.findAll()).extracting(Todo::getTask)
				.containsExactlyInAnyOrder("Water the plants", "Something else");
	}

	@Test
	void createReturnsTheNewTodo() throws Exception {
		mvc.perform(post("/api/todos").contentType(MediaType.APPLICATION_JSON)
				.content("{\"task\": \"Pay bills\", \"completed\": true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", aMapWithSize(3)))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.task").value("Pay bills"))
				.andExpect(jsonPath("$.completed").value(true));
	}

	@Test
	void listReturnsIdTaskAndCompleted() throws Exception {
		mvc.perform(get("/api/todos"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0]", aMapWithSize(3)))
				.andExpect(jsonPath("$[0].id").value(existingId))
				.andExpect(jsonPath("$[0].task").value("Water the plants"))
				.andExpect(jsonPath("$[0].completed").value(false));
	}

	@Test
	void updateChangesTheTodoInThePath() throws Exception {
		mvc.perform(put("/api/todos/{id}", existingId).contentType(MediaType.APPLICATION_JSON)
				.content("{\"id\": 999, \"task\": \"Water the garden\", \"completed\": true}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(existingId))
				.andExpect(jsonPath("$.task").value("Water the garden"));

		assertThat(repository.findById(existingId).orElseThrow().isCompleted()).isTrue();
	}

	@Test
	void deleteRemovesTheTodo() throws Exception {
		mvc.perform(delete("/api/todos/{id}", existingId)).andExpect(status().isOk());

		assertThat(repository.existsById(existingId)).isFalse();
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		long unknown = existingId + 1000;

		mvc.perform(get("/api/todos/{id}", unknown)).andExpect(status().isNotFound());
		mvc.perform(put("/api/todos/{id}", unknown).contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isNotFound());
		mvc.perform(delete("/api/todos/{id}", unknown)).andExpect(status().isNotFound());
	}

}
