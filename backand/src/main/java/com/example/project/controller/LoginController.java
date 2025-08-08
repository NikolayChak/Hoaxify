package com.example.project.controller;

import com.example.project.dto.UserVM;
import com.example.project.model.User;
import com.example.project.shared.CurrentUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Slf4j
public class LoginController {

    @PostMapping("/api/1.0/login")
    public UserVM handleLogin(@CurrentUser User loggedInUser) {
        log.info("Пользователь '{}' успешно вошёл в систему", loggedInUser.getUsername());
        return new UserVM(loggedInUser);
    }

}
