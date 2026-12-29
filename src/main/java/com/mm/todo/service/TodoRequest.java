package com.mm.todo.service;

/**
 * What a client sends to create or change a todo. There is no id: the database sets it on a
 * create, and the path names it on an update. An id in the body is ignored.
 */
public record TodoRequest(String task, boolean completed) {
}
