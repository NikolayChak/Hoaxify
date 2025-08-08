package com.example.project.service.impl;

import com.example.project.dto.UserUpdateVM;
import com.example.project.exception.NotFoundException;
import com.example.project.model.User;
import com.example.project.repository.UserRepository;
import com.example.project.service.FileService;
import com.example.project.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileService fileService;

    @Override
    public User save(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("Пользователь успешно зарегистрирован: {}", savedUser.getUsername());
        return savedUser;
    }

    @Override
    public Page<User> getUsers(User loggedInUser, Pageable pageable) {
        if (loggedInUser != null) {
            log.debug("Получение списка пользователей, исключая: {}", loggedInUser.getUsername());
            return userRepository.findByUsernameNot(loggedInUser.getUsername(), pageable);
        }
        log.debug("Получение списка всех пользователей");
        return userRepository.findAll(pageable);
    }

    @Override
    public User getByUsername(String username) {
        log.debug("Поиск пользователя по имени: {}", username);
        User inDB = userRepository.findByUsername(username);
        if (inDB == null) {
            log.warn("Пользователь не найден: {}", username);
            throw new NotFoundException(username + " не найден");
        }
        return inDB;
    }

    @Override
    @Transactional
    public User update(long id, UserUpdateVM userUpdate) {
        User inDB = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с ID " + id + " не найден"));

        inDB.setDisplayName(userUpdate.getDisplayName());
        log.info("Обновление пользователя ID={}, новое отображаемое имя: {}", id, userUpdate.getDisplayName());

        if (userUpdate.getImage() != null) {
            try {
                String savedImageName = fileService.saveProfileImage(userUpdate.getImage());
                fileService.deleteProfileImage(inDB.getImage());
                inDB.setImage(savedImageName);
                log.info("Профильное изображение обновлено для пользователя ID={}", id);
            } catch (IOException e) {
                log.error("Ошибка при сохранении нового изображения профиля для пользователя ID={}", id, e);
                throw new RuntimeException("Не удалось сохранить новое изображение профиля", e);
            }
        }

        return userRepository.save(inDB);
    }
}
