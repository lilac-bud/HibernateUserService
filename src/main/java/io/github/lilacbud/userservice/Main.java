package io.github.lilacbud.userservice;

import io.github.lilacbud.userservice.console.Console;
import io.github.lilacbud.userservice.console.InputRequester;
import io.github.lilacbud.userservice.dao.UserDAOImpl;
import io.github.lilacbud.userservice.mappers.UserMapper;
import io.github.lilacbud.userservice.service.UserService;
import io.github.lilacbud.userservice.service.UserServiceImpl;
import io.github.lilacbud.userservice.validators.UserValidator;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        UserService serivice = new UserServiceImpl(new UserDAOImpl(), new UserMapper(), new UserValidator());
        InputRequester requester = new InputRequester(new Scanner(System.in));
        Console console = new Console(serivice, requester);
        console.run();
    }
}
