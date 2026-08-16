package io.github.lilacbud.userservice.service;

import io.github.lilacbud.userservice.dao.UserDAO;
import io.github.lilacbud.userservice.dto.UserDTO;
import io.github.lilacbud.userservice.mappers.UserMapper;
import io.github.lilacbud.userservice.model.User;
import io.github.lilacbud.userservice.validators.UserValidator;
import java.util.List;
import static java.util.Objects.requireNonNull;
import java.util.Set;
import java.util.stream.Collectors;

public class UserServiceImpl implements UserService {
    private final UserDAO dao;
    private final UserMapper mapper;
    private final UserValidator validator;
    
    public UserServiceImpl(UserDAO dao, UserMapper mapper, UserValidator validator) {
        this.dao = requireNonNull(dao, "DAO must not be null");
        this.mapper = requireNonNull(mapper, "Mapper must not be null");
        this.validator = requireNonNull(validator, "Validator must not be null");
    }
    
    @Override
    public UserDTO findUserById(long id) {
        return mapper.mapToUserDTO(dao.findById(id));
    }

    @Override
    public Set<String> saveUser(UserDTO dto) {
        User user = mapper.mapToUserEntity(dto);
        Set<String> violations = validator.validate(user);
        if (violations.isEmpty()) {
            dao.save(user);
        }
        return violations;
    }

    @Override
    public Set<String> updateUser(UserDTO dto) {
        User user = mapper.mapToUserEntity(dto);
        Set<String> violations = validator.validate(user);
        if (violations.isEmpty()) {
            dao.update(user);
        }
        return violations;
    }

    @Override
    public void deleteUser(UserDTO dto) {
        dao.delete(mapper.mapToUserEntity(dto));
    }

    @Override
    public void deleteUserById(long id) {
        dao.delete(dao.findById(id));
    }

    @Override
    public List<UserDTO> findAllUsers() {
        return dao.findAll().stream().map(mapper::mapToUserDTO).collect(Collectors.toList());
    }
}
