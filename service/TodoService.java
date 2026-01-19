package com.example.demo.service;

import com.example.demo.dto.TodoCreateRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.dto.TodoUpdateRequest;
import com.example.demo.entity.Todo;
import com.example.demo.entity.User;
import com.example.demo.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    // 투두 생성 (사용자별)
    @Transactional
    public TodoResponse createTodo(TodoCreateRequest request, User user) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title은 필수입니다.");
        }

        Todo todo = new Todo(
                request.getTitle(),
                request.getDescription(),
                false
        );
        todo.setUser(user);

        Todo savedTodo = todoRepository.save(todo);
        return TodoResponse.from(savedTodo);
    }

    // 사용자의 전체 투두 조회
    public List<TodoResponse> getAllTodosByUser(User user) {
        return todoRepository.findByUser(user).stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    // 사용자의 단건 투두 조회
    public TodoResponse getTodoByIdAndUser(Long id, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("ID " + id + "에 해당하는 Todo를 찾을 수 없습니다."));

        return TodoResponse.from(todo);
    }

    // 투두 수정 (사용자 확인)
    @Transactional
    public TodoResponse updateTodo(Long id, TodoUpdateRequest request, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("ID " + id + "에 해당하는 Todo를 찾을 수 없습니다."));

        if (request.getTitle() != null && !request.getTitle().trim().isEmpty()) {
            todo.setTitle(request.getTitle());
        }

        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
        }

        if (request.getIsDone() != null) {
            todo.setIsDone(request.getIsDone());
        }

        return TodoResponse.from(todo);
    }

    // 투두 삭제 (사용자 확인)
    @Transactional
    public void deleteTodo(Long id, User user) {
        Todo todo = todoRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("ID " + id + "에 해당하는 Todo를 찾을 수 없습니다."));

        todoRepository.delete(todo);
    }
}
