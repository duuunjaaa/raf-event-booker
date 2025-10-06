package org.example.events_backend.repositories;

import org.example.events_backend.entities.User;

import java.util.List;

public interface UserRepository {
    public int countUsers();
    public User findUser(String email);
    public User insertUser(User user);
    public List<User> getAll();
    public List<User> getAllUsersPaged(int page, int size);
    public void update(User user);
    public void setActive(int userId, boolean active);
}
