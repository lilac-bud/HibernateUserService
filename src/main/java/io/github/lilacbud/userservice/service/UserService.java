package io.github.lilacbud.userservice.service;

import io.github.lilacbud.userservice.dto.UserDTO;
import java.util.List;

public interface UserService {
    UserDTO findUserById(long id);
    void saveUser(UserDTO dto);
    void updateUser(UserDTO dto);
    void deleteUser(UserDTO dto);
    void deleteUserById(long id);
    List<UserDTO> findAllUsers();
}
