package com.example.project.service;

import com.example.project.model.Hoax;
import com.example.project.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface HoaxService {

    Hoax save(User user, Hoax hoax);

    Page<Hoax> getAllHoaxes(Pageable pageable);

    Page<Hoax> getHoaxesOfUser(String username, Pageable pageable);

    Page<Hoax> getOldHoaxes(long id, String username, Pageable pageable);

    List<Hoax> getNewHoaxes(long id, String username, Pageable pageable);

    long getNewHoaxesCount(long id, String username);

    void deleteHoax(long id);
}
