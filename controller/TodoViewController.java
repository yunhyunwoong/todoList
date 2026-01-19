package com.example.demo.controller;

import com.example.demo.dto.TodoCreateRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.dto.TodoUpdateRequest;
import com.example.demo.entity.User;
import com.example.demo.service.TodoService;
import com.example.demo.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/todos")
public class TodoViewController {

    private final TodoService todoService;
    private final UserService userService;

    public TodoViewController(TodoService todoService, UserService userService) {
        this.todoService = todoService;
        this.userService = userService;
    }

    // 로그인 확인 헬퍼 메서드 (인터셉터가 이미 체크하므로 userId는 항상 존재)
    private User getLoginUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        return userService.findById(userId);
    }

    // 목록 페이지
    @GetMapping
    public String list(HttpSession session, Model model) {
        User user = getLoginUser(session);
        List<TodoResponse> todos = todoService.getAllTodosByUser(user);
        model.addAttribute("todos", todos);
        model.addAttribute("userNickname", session.getAttribute("userNickname"));
        return "list";
    }

    // 상세 페이지
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        User user = getLoginUser(session);
        TodoResponse todo = todoService.getTodoByIdAndUser(id, user);
        model.addAttribute("todo", todo);
        model.addAttribute("userNickname", session.getAttribute("userNickname"));
        return "detail";
    }

    // 수정 폼 페이지
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        User user = getLoginUser(session);
        TodoResponse todo = todoService.getTodoByIdAndUser(id, user);
        model.addAttribute("todo", todo);
        model.addAttribute("userNickname", session.getAttribute("userNickname"));
        return "edit";
    }

    // 수정 처리
    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @ModelAttribute TodoUpdateRequest request, HttpSession session) {
        User user = getLoginUser(session);
        todoService.updateTodo(id, request, user);
        return "redirect:/todos/" + id;
    }

    // 등록 폼 페이지
    @GetMapping("/create")
    public String createForm(HttpSession session, Model model) {
        model.addAttribute("todo", new TodoCreateRequest());
        model.addAttribute("userNickname", session.getAttribute("userNickname"));
        return "create";
    }

    // 등록 처리
    @PostMapping("/create")
    public String create(@ModelAttribute TodoCreateRequest request, HttpSession session) {
        User user = getLoginUser(session);
        todoService.createTodo(request, user);
        return "redirect:/todos";
    }

    // 완료 처리 (isDone 토글)
    @PostMapping("/{id}/toggle")
    public String toggleDone(@PathVariable Long id, @RequestParam(required = false) String returnTo, HttpSession session) {
        User user = getLoginUser(session);
        TodoResponse todo = todoService.getTodoByIdAndUser(id, user);
        TodoUpdateRequest updateRequest = new TodoUpdateRequest();
        updateRequest.setIsDone(!todo.getIsDone());
        todoService.updateTodo(id, updateRequest, user);

        if ("detail".equals(returnTo)) {
            return "redirect:/todos/" + id;
        }
        return "redirect:/todos";
    }

    // 삭제 처리
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session) {
        User user = getLoginUser(session);
        todoService.deleteTodo(id, user);
        return "redirect:/todos";
    }
}
