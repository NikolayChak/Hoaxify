package com.example.project.controller;

import com.example.project.dto.UserUpdateVM;
import com.example.project.dto.UserVM;
import com.example.project.model.User;
import com.example.project.service.UserService;
import com.example.project.shared.CurrentUser;
import com.example.project.shared.GenericResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/1.0")
@Slf4j
public class UserController {

    private final UserService userService;

    @PostMapping("/users")
    GenericResponse createUser(@Valid @RequestBody User user) {
        userService.save(user);
        log.info("Создан новый пользователь: {}", user.getUsername());
        return new GenericResponse("Пользователь успешно сохранён");
    }

    @GetMapping("/users")
    Page<UserVM> getUsers(@CurrentUser User loggedInUser, Pageable page) {
        log.info("Получение списка пользователей. Запрос выполнен пользователем: {}",
                loggedInUser != null ? loggedInUser.getUsername() : "Анонимный пользователь");
        return userService.getUsers(loggedInUser, page).map(UserVM::new);
    }

    @GetMapping("/users/{username}")
    UserVM getUserByName(@PathVariable String username) {
        log.info("Запрошена информация о пользователе: {}", username);
        User user = userService.getByUsername(username);
        return new UserVM(user);
    }

    @PutMapping("/users/{id:[0-9]+}")
    @PreAuthorize("#id == principal.id")
    UserVM updateUser(@PathVariable long id, @Valid @RequestBody(required = false) UserUpdateVM userUpdate) {
        log.info("Обновление данных пользователя с ID: {}", id);
        User updated = userService.update(id, userUpdate);
        log.info("Пользователь с ID {} успешно обновлён", id);
        return new UserVM(updated);
    }
}
