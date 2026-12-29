package com.mm.todo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.mm.todo.model.Todo;
import com.mm.todo.repository.TodoRepository;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<TodoResponse> findAll() {
        return todoRepository.findAll().stream().map(TodoResponse::from).toList();
    }

    public Optional<TodoResponse> findById(Long id) {
        return todoRepository.findById(id).map(TodoResponse::from);
    }

    public TodoResponse create(TodoRequest request) {
        return save(new Todo(), request);
    }

    public Optional<TodoResponse> update(Long id, TodoRequest request) {
        return todoRepository.findById(id).map(todo -> save(todo, request));
    }

    /** Returns false when there is no todo with this id. */
    public boolean delete(Long id) {
        if (!todoRepository.existsById(id)) {
            return false;
        }
        todoRepository.deleteById(id);
        return true;
    }

    private TodoResponse save(Todo todo, TodoRequest request) {
        todo.setTask(request.task());
        todo.setCompleted(request.completed());
        return TodoResponse.from(todoRepository.save(todo));
    }
}
