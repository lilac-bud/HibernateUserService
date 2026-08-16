package io.github.lilacbud.userservice.service;

import io.github.lilacbud.userservice.dto.UserDTO;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UserService {
    Optional<UserDTO> findUserById(long id);
    Set<String> saveUser(UserDTO dto);
    Set<String> updateUser(UserDTO dto);
    void deleteUser(UserDTO dto);
    List<UserDTO> findAllUsers();
}
