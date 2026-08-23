package io.github.lilacbud.userservice.dao;

import io.github.lilacbud.userservice.model.User;
import java.util.List;

public interface UserDAO {
    User findById(long id);
    void save(User user);
    void update(User user);
    void delete(User user);
    List<User> findAll();
}
