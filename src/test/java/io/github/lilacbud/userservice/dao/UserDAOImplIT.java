package io.github.lilacbud.userservice.dao;

import io.github.lilacbud.userservice.model.User;
import jakarta.persistence.EntityExistsException;
import java.util.List;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
public class UserDAOImplIT {
    @Container
    private final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:latest")
            .withInitScript("dbinit.sql");
    private SessionFactory sessionFactory;
    private UserDAOImpl dao;
    
    @BeforeEach
    public void setUp() {
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", postgres.getDriverClassName());
        configuration.setJdbcUrl(postgres.getJdbcUrl());
        configuration.setCredentials(postgres.getUsername(), postgres.getPassword());
        configuration.addAnnotatedClass(User.class);
        StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());
        sessionFactory = configuration.buildSessionFactory(builder.build());
        dao = new UserDAOImpl(sessionFactory);
    }
    
    @AfterEach
    public void tearDown() {
        dao = null;
        sessionFactory.close();
        sessionFactory = null;
    }

    @Test
    public void givenThatEntryExists_whenFindingById_thenReturnUser() {
        String expectedName = "Alex";
        String expectedEmail = "alex@alex.com";
        int expectedAge = 20;
        User userResult = dao.findById(1L);
        assertEquals(expectedName, userResult.getName());
        assertEquals(expectedEmail, userResult.getEmail());
        assertEquals(expectedAge, userResult.getAge());
    }
    
    @Test
    public void givenThatEntryDoesNotExist_whenFindingById_thenReturnNull() {
        User userResult = dao.findById(3L);
        assertNull(userResult);
    }

    @Test
    public void givenThatEntryDoesNotExist_whenSavingUser_thenCreateEntry() {
        String expectedName = "Mary";
        String expectedEmail = "mary@mary.com";
        int expectedAge = 18;
        User user = new User();
        user.setName("Mary");
        user.setEmail("mary@mary.com");
        user.setAge(18);
        
        dao.save(user);
        
        User userResult = dao.findById(user.getId());
        assertEquals(expectedName, userResult.getName());
        assertEquals(expectedEmail, userResult.getEmail());
        assertEquals(expectedAge, userResult.getAge());
    }
    
    @Test
    @SuppressWarnings("ThrowableResultIgnored")
    public void givenThatEntryExists_whenSavingUser_thenThrow() {
        User user = new User();
        user.setId(1L);
        
        assertThrowsExactly(EntityExistsException.class, () -> dao.save(user));
    }
    
    @Test
    @SuppressWarnings("ThrowableResultIgnored")
    public void givenNullAsUser_whenSavingUser_thenThrow() {
        assertThrowsExactly(IllegalArgumentException.class, () -> dao.save(null));
    }
    
    @Test
    public void givenThatEntryExists_whenUpdatingUser_thenUpdateEntry() {
        String expectedName = "Alex";
        String expectedEmail = "alex@alex.com";
        int expectedAge = 18;
        User user = dao.findById(1L);
        user.setAge(18);
        
        dao.update(user);
        
        User userResult = dao.findById(user.getId());
        assertEquals(expectedName, userResult.getName());
        assertEquals(expectedEmail, userResult.getEmail());
        assertEquals(expectedAge, userResult.getAge());
    }
    
    @Test
    @SuppressWarnings("ThrowableResultIgnored")
    public void givenNullAsUser_whenUpdatingUser_thenThrow() {
        assertThrowsExactly(IllegalArgumentException.class, () -> dao.update(null));
    }
    
    @Test
    public void givenThatEntryExists_whenDeletingUser_thenDeleteEntry() {
        User user = new User();
        user.setId(1);
        
        dao.delete(user);
        
        User userResult = dao.findById(user.getId());
        assertNull(userResult);
    }
    
    @Test
    @SuppressWarnings("ThrowableResultIgnored")
    public void givenNullAsUser_whenDeletingUser_thenThrow() {
        assertThrowsExactly(IllegalArgumentException.class, () -> dao.delete(null));
    }
    
    @Test
    public void givenThatTableIsNotEmpty_whenFindingAllUsers_thenReturnNonEmptyList() {
        Long[] expectedIds = {1L, 2L};
        String[] expectedNames = {"Alex", "Rose"};
        String[] expectedEmails = {"alex@alex.com", "rose@rose.com"};
        Integer[] expectedAges = {20, 35};
        
        List<User> resultList = dao.findAll();
        
        assertArrayEquals(expectedIds, resultList.stream().map(User::getId).toArray());
        assertArrayEquals(expectedNames, resultList.stream().map(User::getName).toArray());
        assertArrayEquals(expectedEmails, resultList.stream().map(User::getEmail).toArray());
        assertArrayEquals(expectedAges, resultList.stream().map(User::getAge).toArray());
    }
}
