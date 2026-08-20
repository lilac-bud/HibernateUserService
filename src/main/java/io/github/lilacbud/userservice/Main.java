package io.github.lilacbud.userservice;

import io.github.lilacbud.userservice.console.Console;
import io.github.lilacbud.userservice.console.InputRequester;
import io.github.lilacbud.userservice.dao.UserDAOImpl;
import io.github.lilacbud.userservice.mappers.UserMapper;
import io.github.lilacbud.userservice.model.User;
import io.github.lilacbud.userservice.service.UserService;
import io.github.lilacbud.userservice.service.UserServiceImpl;
import io.github.lilacbud.userservice.validators.UserValidator;
import java.util.Scanner;
import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

public class Main {
    public static void main(String[] args) {
        SessionFactory sessionFactory;
        Console console;
        
        try {
            Configuration configuration = new Configuration().configure();
            configuration.addAnnotatedClass(User.class);
            StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder()
                    .applySettings(configuration.getProperties());
            sessionFactory = configuration.buildSessionFactory(builder.build());
        } catch (HibernateException e) {
            System.out.println("Failed to instantiate session factory: " + e.getMessage());
            return;
        }
        System.out.println("Session factory successfully created");
        
        UserService serivice = new UserServiceImpl(new UserDAOImpl(sessionFactory), 
                new UserMapper(), new UserValidator());
        InputRequester requester = new InputRequester(new Scanner(System.in));
        console = new Console(serivice, requester);
        System.out.println("Console successfully created");
        
        console.run();
        System.out.println("Console successfully stopped running");
        
        sessionFactory.close(); 
        System.out.println("Session factory successfully closed");
    }
}
