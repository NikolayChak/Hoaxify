package com.example.project.controller;

import com.example.project.dto.HoaxVM;
import com.example.project.model.Hoax;
import com.example.project.model.User;
import com.example.project.service.HoaxService;
import com.example.project.shared.CurrentUser;
import com.example.project.shared.GenericResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/1.0")
@Slf4j
public class HoaxController {

    private final HoaxService hoaxService;

    @PostMapping("/hoaxes")
    HoaxVM createHoax(@Valid @RequestBody Hoax hoax, @CurrentUser User user) {
        Hoax saved = hoaxService.save(user, hoax);
        log.info("Создано новое сообщение пользователем '{}', ID сообщения: {}", user.getUsername(), saved.getId());
        return new HoaxVM(saved);
    }

    @GetMapping("/hoaxes")
    Page<HoaxVM> getAllHoaxes(Pageable pageable) {
        log.debug("Запрос всех сообщений (страница {}, размер {})", pageable.getPageNumber(), pageable.getPageSize());
        return hoaxService.getAllHoaxes(pageable).map(HoaxVM::new);
    }

    @GetMapping("/users/{username}/hoaxes")
    Page<HoaxVM> getHoaxesOfUser(@PathVariable String username, Pageable pageable) {
        log.debug("Запрос сообщений пользователя '{}'", username);
        return hoaxService.getHoaxesOfUser(username, pageable).map(HoaxVM::new);
    }

    @GetMapping({"/hoaxes/{id:[0-9]+}", "/users/{username}/hoaxes/{id:[0-9]+}"})
    ResponseEntity<?> getHoaxesRelative(
            @PathVariable long id,
            @PathVariable(required = false) String username,
            Pageable pageable,
            @RequestParam(name = "direction", defaultValue = "after") String direction,
            @RequestParam(name = "count", defaultValue = "false", required = false) boolean count
    ) {
        log.debug("Получение сообщений относительно ID={}, направление={}, пользователь={}, только количество={}",
                id, direction, username, count);

        if (!direction.equalsIgnoreCase("after")) {
            log.info("Получение старых сообщений до ID={} для пользователя '{}'", id, username);
            return ResponseEntity.ok(hoaxService.getOldHoaxes(id, username, pageable).map(HoaxVM::new));
        }

        if (count) {
            long newHoaxCount = hoaxService.getNewHoaxesCount(id, username);
            log.info("Количество новых сообщений после ID={} для пользователя '{}': {}", id, username, newHoaxCount);
            return ResponseEntity.ok(Collections.singletonMap("count", newHoaxCount));
        }

        List<HoaxVM> newHoaxes = hoaxService.getNewHoaxes(id, username, pageable).stream()
                .map(HoaxVM::new)
                .collect(Collectors.toList());
        log.info("Получено {} новых сообщений после ID={} для пользователя '{}'", newHoaxes.size(), id, username);
        return ResponseEntity.ok(newHoaxes);
    }

    @DeleteMapping("/hoaxes/{id:[0-9]+}")
    @PreAuthorize("@hoaxSecurityService.isAllowedToDelete(#id, principal)")
    GenericResponse deleteHoax(@PathVariable long id) {
        hoaxService.deleteHoax(id);
        log.info("Сообщение удалено: ID={}", id);
        return new GenericResponse("Сообщение удалено");
    }
}
