package com.rewardportal.dao;

import com.rewardportal.model.User;

public interface UserDAO {
    User findById(Long id);
    User findByUsername(String username);
    void save(User user);
    void update(User user);
}
