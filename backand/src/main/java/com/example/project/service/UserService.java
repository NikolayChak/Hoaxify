package com.example.project.service;

import com.example.project.dto.UserUpdateVM;
import com.example.project.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {

    User save(User user);

    Page<User> getUsers(User loggedInUser, Pageable pageable);

    User getByUsername(String username);

    User update(long id, UserUpdateVM userUpdate);
}