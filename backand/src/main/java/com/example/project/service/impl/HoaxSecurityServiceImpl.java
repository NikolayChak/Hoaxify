package com.example.project.service.impl;

import com.example.project.model.Hoax;
import com.example.project.model.User;
import com.example.project.repository.HoaxRepository;
import com.example.project.service.HoaxSecurityService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoaxSecurityServiceImpl implements HoaxSecurityService {

    private final HoaxRepository hoaxRepository;

    @Override
    public boolean isAllowedToDelete(long hoaxId, User loggedInUser) {
        log.debug("Проверка прав на удаление для hoaxId={}, пользователь ID={}", hoaxId, loggedInUser.getId());

        Optional<Hoax> optionalHoax = hoaxRepository.findById(hoaxId);
        if (optionalHoax.isPresent()) {
            Hoax inDB = optionalHoax.get();
            boolean isOwner = inDB.getUser().getId() == loggedInUser.getId();
            if (isOwner) {
                log.info("Удаление разрешено: hoax принадлежит пользователю ID={}", loggedInUser.getId());
            } else {
                log.warn("Удаление запрещено: hoax принадлежит другому пользователю (ожидалось ID={}, фактически ID={})",
                        loggedInUser.getId(), inDB.getUser().getId());
            }
            return isOwner;
        } else {
            log.warn("Hoax с ID={} не найден в базе данных", hoaxId);
            return false;
        }
    }
}
