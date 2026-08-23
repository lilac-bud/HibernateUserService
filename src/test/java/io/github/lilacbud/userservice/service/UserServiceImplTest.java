package io.github.lilacbud.userservice.service;

import io.github.lilacbud.userservice.dao.UserDAO;
import io.github.lilacbud.userservice.dto.UserDTO;
import io.github.lilacbud.userservice.mappers.UserMapper;
import io.github.lilacbud.userservice.model.User;
import io.github.lilacbud.userservice.validators.UserValidator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserDAO dao;
    @Mock
    private UserMapper mapper;
    @Mock
    private UserValidator validator;
    
    @InjectMocks
    private UserServiceImpl service;
    
    @Mock
    private UserDTO dto;
    @Mock
    private User user;
    
    @Test
    public void givenNullAsDao_whenCreatingService_thenThrow() {
        var thrown = assertThrowsExactly(NullPointerException.class, () -> 
                new UserServiceImpl(null, mapper, validator));
        assertEquals("DAO must not be null", thrown.getMessage());
    }
    
    @Test
    public void givenNullAsMapper_whenCreatingService_thenThrow() {
        var thrown = assertThrowsExactly(NullPointerException.class, () -> 
                new UserServiceImpl(dao, null, validator));
        assertEquals("Mapper must not be null", thrown.getMessage());
    }
    
    @Test
    public void givenNullAsValidator_whenCreatingService_thenThrow() {
        var thrown = assertThrowsExactly(NullPointerException.class, () -> 
                new UserServiceImpl(dao, mapper, null));
        assertEquals("Validator must not be null", thrown.getMessage());
    }

    @Test
    public void givenThatUserExists_whenFindingUserById_thenReturnOptionalOfUserDto() {
        when(dao.findById(1)).thenReturn(user);
        when(mapper.mapToUserDTO(user)).thenReturn(dto);
        Optional<UserDTO> resultDto = service.findUserById(1);
        assertTrue(resultDto.isPresent());
        assertEquals(dto, resultDto.get());
    }
    
    @Test
    public void givenThatUserDoesNotExist_whenFindingUserById_thenReturnEmptyOptional() {
        when(dao.findById(0)).thenReturn(null);
        when(mapper.mapToUserDTO(null)).thenReturn(null);
        Optional<UserDTO> resultDto = service.findUserById(0);
        assertTrue(resultDto.isEmpty());
    }

    @Test
    public void givenThatUserIsValid_whenSavingUser_thenReturnEmptyViolations() {
        when(mapper.mapToUserEntity(dto)).thenReturn(user);
        when(validator.validate(user)).thenReturn(Set.of());
        Set<String> violations = service.saveUser(dto);
        assertTrue(violations.isEmpty());
        verify(dao).save(user);
    }
    
    @Test
    public void givenThatUserIsInvalid_whenSavingUser_thenReturnViolations() {
        final Set<String> expectedViolations = Set.of("violation");
        when(mapper.mapToUserEntity(dto)).thenReturn(user);
        when(validator.validate(user)).thenReturn(Set.of("violation"));
        Set<String> violations = service.saveUser(dto);
        assertEquals(expectedViolations, violations);
        verify(dao, times(0)).save(user);
    }

    @Test
    public void givenThatUserIsValid_whenUpdatingUser_thenReturnEmptyViolations() {
        when(mapper.mapToUserEntity(dto)).thenReturn(user);
        when(validator.validate(user)).thenReturn(Set.of());
        Set<String> violations = service.updateUser(dto);
        assertTrue(violations.isEmpty());
        verify(dao).update(user);
    }
    
    @Test
    public void givenThatUserIsInvalid_whenUpdatingUser_thenReturnViolations() {
        final Set<String> expectedViolations = Set.of("violation");
        when(mapper.mapToUserEntity(dto)).thenReturn(user);
        when(validator.validate(user)).thenReturn(Set.of("violation"));
        Set<String> violations = service.updateUser(dto);
        assertEquals(expectedViolations, violations);
        verify(dao, times(0)).update(user);
    }

    @Test
    public void givenDto_whenDeletingUser_callDaoDeleteForUser() {
        when(mapper.mapToUserEntity(dto)).thenReturn(user);
        service.deleteUser(dto);
        verify(dao).delete(user);
    }

    @Test
    public void givenThatUsersExist_whenFindingAllUsers_thenReturnAllUsers() {
        when(dao.findAll()).thenReturn(List.of(user));
        when(mapper.mapToUserDTO(user)).thenReturn(dto);
        List<UserDTO> resultList = service.findAllUsers();
        assertFalse(resultList.isEmpty());
        assertEquals(List.of(dto), resultList);
    } 
    
    @Test
    public void givenThatNoUsersExist_whenFindingAllUsers_thenReturnEmptyList() {
        when(dao.findAll()).thenReturn(List.of());
        List<UserDTO> resultList = service.findAllUsers();
        assertTrue(resultList.isEmpty());
    }
}
