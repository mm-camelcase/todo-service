package com.mm.todo.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.mm.todo.model.Todo;
import com.mm.todo.repository.TodoRepository;

class TodoServiceTests {

	private final TodoRepository repository = mock(TodoRepository.class);

	private final TodoService service = new TodoService(repository);

	@Test
	void createSavesANewRowAndReturnsItsId() {
		when(repository.save(any())).thenAnswer(call -> {
			Todo todo = call.getArgument(0);
			assertThat(todo.getId()).as("id before the save").isNull();
			todo.setId(7L);
			return todo;
		});

		assertThat(service.create(new TodoRequest("Pay bills", true)))
				.isEqualTo(new TodoResponse(7L, "Pay bills", true));
	}

	@Test
	void findReturnsEveryField() {
		when(repository.findAll()).thenReturn(List.of(plants()));
		when(repository.findById(1L)).thenReturn(Optional.of(plants()));

		TodoResponse expected = new TodoResponse(1L, "Water the plants", false);
		assertThat(service.findAll()).containsExactly(expected);
		assertThat(service.findById(1L)).contains(expected);
	}

	@Test
	void updateKeepsTheIdAndChangesTheRest() {
		when(repository.findById(1L)).thenReturn(Optional.of(plants()));
		when(repository.save(any())).thenAnswer(call -> call.getArgument(0));

		assertThat(service.update(1L, new TodoRequest("Water the garden", true)))
				.contains(new TodoResponse(1L, "Water the garden", true));
	}

	@Test
	void updateOfAnUnknownIdSavesNothing() {
		when(repository.findById(9L)).thenReturn(Optional.empty());

		assertThat(service.update(9L, new TodoRequest("Nothing", true))).isEmpty();
		verify(repository, never()).save(any());
	}

	@Test
	void deleteSaysWhetherTheTodoWasThere() {
		when(repository.existsById(1L)).thenReturn(true);

		assertThat(service.delete(1L)).isTrue();
		assertThat(service.delete(9L)).isFalse();
		verify(repository).deleteById(1L);
		verify(repository, never()).deleteById(9L);
	}

	private static Todo plants() {
		Todo todo = new Todo();
		todo.setId(1L);
		todo.setTask("Water the plants");
		todo.setCompleted(false);
		return todo;
	}

}
