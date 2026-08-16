package io.github.lilacbud.userservice.service;

import io.github.lilacbud.userservice.dto.UserDTO;
import java.util.List;
import java.util.Set;

public interface UserService {
    UserDTO findUserById(long id);
    Set<String> saveUser(UserDTO dto);
    Set<String> updateUser(UserDTO dto);
    void deleteUser(UserDTO dto);
    void deleteUserById(long id);
    List<UserDTO> findAllUsers();
}
