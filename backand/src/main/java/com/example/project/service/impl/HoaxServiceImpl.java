package com.example.project.service.impl;

import com.example.project.model.FileAttachment;
import com.example.project.model.Hoax;
import com.example.project.model.User;
import com.example.project.repository.FileAttachmentRepository;
import com.example.project.repository.HoaxRepository;
import com.example.project.service.FileService;
import com.example.project.service.HoaxService;
import com.example.project.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoaxServiceImpl implements HoaxService {

    private final HoaxRepository hoaxRepository;
    private final UserService userService;
    private final FileAttachmentRepository fileAttachmentRepository;
    private final FileService fileService;

    @Override
    public Hoax save(User user, Hoax hoax) {
        hoax.setTimestamp(new Date());
        hoax.setUser(user);

        if (hoax.getAttachment() != null) {
            FileAttachment inDB = fileAttachmentRepository.findById(hoax.getAttachment().getId()).orElse(null);
            if (inDB != null) {
                inDB.setHoax(hoax);
                hoax.setAttachment(inDB);
                log.info("Прикреплён файл к сообщению: {}", inDB.getName());
            } else {
                log.warn("Вложение с ID={} не найдено", hoax.getAttachment().getId());
            }
        }

        Hoax saved = hoaxRepository.save(hoax);
        log.info("Сохранено новое сообщение от пользователя '{}', ID={}", user.getUsername(), saved.getId());
        return saved;
    }

    @Override
    public Page<Hoax> getAllHoaxes(Pageable pageable) {
        log.debug("Получение всех сообщений (страница: {}, размер: {})", pageable.getPageNumber(), pageable.getPageSize());
        return hoaxRepository.findAll(pageable);
    }

    @Override
    public Page<Hoax> getHoaxesOfUser(String username, Pageable pageable) {
        log.debug("Получение сообщений пользователя '{}'", username);
        User inDB = userService.getByUsername(username);
        return hoaxRepository.findByUser(inDB, pageable);
    }

    @Override
    public Page<Hoax> getOldHoaxes(long id, String username, Pageable pageable) {
        log.debug("Получение старых сообщений до ID={} (пользователь: {})", id, username);
        Specification<Hoax> spec = idLessThan(id);
        if (username != null) {
            User inDB = userService.getByUsername(username);
            spec = spec.and(userIs(inDB));
        }
        return hoaxRepository.findAll(spec, pageable);
    }

    @Override
    public List<Hoax> getNewHoaxes(long id, String username, Pageable pageable) {
        log.debug("Получение новых сообщений после ID={} (пользователь: {})", id, username);
        Specification<Hoax> spec = idGreaterThan(id);
        if (username != null) {
            User inDB = userService.getByUsername(username);
            spec = spec.and(userIs(inDB));
        }
        return hoaxRepository.findAll(spec, pageable.getSort());
    }

    @Override
    public long getNewHoaxesCount(long id, String username) {
        log.debug("Подсчёт новых сообщений после ID={} (пользователь: {})", id, username);
        Specification<Hoax> spec = idGreaterThan(id);
        if (username != null) {
            User inDB = userService.getByUsername(username);
            spec = spec.and(userIs(inDB));
        }
        long count = hoaxRepository.count(spec);
        log.info("Найдено {} новых сообщений", count);
        return count;
    }

    @Override
    public void deleteHoax(long id) {
        log.info("Удаление сообщения ID={}", id);
        Hoax hoax = hoaxRepository.getOne(id);
        if (hoax.getAttachment() != null) {
            fileService.deleteAttachmentImage(hoax.getAttachment().getName());
            log.info("Удалено вложение: {}", hoax.getAttachment().getName());
        }
        hoaxRepository.deleteById(id);
        log.info("Сообщение удалено: ID={}", id);
    }

    private Specification<Hoax> userIs(User user) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("user"), user);
    }

    private Specification<Hoax> idLessThan(long id) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThan(root.get("id"), id);
    }

    private Specification<Hoax> idGreaterThan(long id) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThan(root.get("id"), id);
    }
}
