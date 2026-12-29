package com.mm.todo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.mm.todo.exception.ResourceNotFoundException;
import com.mm.todo.service.TodoRequest;
import com.mm.todo.service.TodoResponse;
import com.mm.todo.service.TodoService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
public class TodoController {

    private static final Logger logger = LoggerFactory.getLogger(TodoController.class);

    private final TodoService todoService;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('api-viewer', 'api-editor')")
    public ResponseEntity<List<TodoResponse>> getAllTodos() {
        return ResponseEntity.ok(todoService.findAll());
    }

    @PostMapping
    @PreAuthorize("hasRole('api-editor')")
    public TodoResponse createTodo(@RequestBody TodoRequest request) {
        return todoService.create(request);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('api-viewer', 'api-editor')")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id) {
        TodoResponse todo = todoService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo not found with id " + id));
        return ResponseEntity.ok(todo);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('api-editor')")
    public ResponseEntity<TodoResponse> updateTodo(@PathVariable Long id, @RequestBody TodoRequest request) {
        return ResponseEntity.of(todoService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('api-editor')")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        if (todoService.delete(id)) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
