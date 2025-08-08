package com.example.project.service;

import com.example.project.model.User;

public interface HoaxSecurityService {
    boolean isAllowedToDelete(long hoaxId, User loggedInUser);
}