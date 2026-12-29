package com.mm.todo.service;

import com.mm.todo.model.Todo;

/**
 * What the API returns for a todo.
 */
public record TodoResponse(Long id, String task, boolean completed) {

    static TodoResponse from(Todo todo) {
        return new TodoResponse(todo.getId(), todo.getTask(), todo.isCompleted());
    }
}
