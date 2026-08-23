package io.github.lilacbud.userservice.console;

import io.github.lilacbud.userservice.dto.UserDTO;
import io.github.lilacbud.userservice.service.UserService;
import jakarta.persistence.EntityExistsException;
import java.util.List;
import static java.util.Objects.requireNonNull;
import java.util.Set;
import org.hibernate.HibernateException;

public class Console {
    private final UserService service;
    private final InputRequester requester;
    private final Menu<UserDTO> updateMenu;
    private final Menu<UserService> mainMenu;
    private boolean updateMenuRunning;
    private boolean mainMenuRunning;
    
    public Console(UserService service, InputRequester requester) {
        this.service = requireNonNull(service, "User servive must not be null");
        this.requester = requireNonNull(requester, "Input requester must not be null");
        mainMenu = newMainMenu();
        updateMenu = newUpdateMenu();
        mainMenuRunning = true;
    }
    
    public void run() {
        while (mainMenuRunning) {
            try {
                mainMenu.chooseOptionAndExecute(service);
            } catch (HibernateException e) {
                System.out.println("Something went wrong in relation to database: " + e.getMessage());
            } catch (RuntimeException e) {
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }
    }
    
    private Menu<UserService> newMainMenu() {
        return Menu.StepBuilder.<UserService>newBuilder()
                .withTitle("Main manu:")
                .withPrompt("Choose option: ")
                .withRequester(requester)
                .withOption(newFindUserOption())
                .withOption(newCreateUserOption())
                .withOption(newUpdateUserOption())
                .withOption(newDeleteUserOption())
                .withOption(newFindAllUsersOption())
                .withOption(new Menu.MenuOption<>("Exit", client -> mainMenuRunning = false))
                .build();
    }
    
    private Menu.MenuOption<UserService> newFindUserOption() {
        return new Menu.MenuOption<>("Find user", client -> client.findUserById(askUserId())
                    .ifPresentOrElse(System.out::println, this::printUserNotFound));
    }
    
    private Menu.MenuOption<UserService> newFindAllUsersOption() {
        return new Menu.MenuOption<>("Find all users", client -> {
            List<UserDTO> list = client.findAllUsers();
            if (list.isEmpty()) {
                System.out.println("No users found");
            } else {
                list.forEach(System.out::println);
            }
        });
    }
    
    private Menu.MenuOption<UserService> newCreateUserOption() {
        return new Menu.MenuOption<>("Create new user", client -> {
            UserDTO dto = new UserDTO();
            dto.setName(askUserName());
            dto.setEmail(askUserEmail());
            dto.setAge(askUserAge());
            try {
                Set<String> violations = client.saveUser(dto);
                if (!violations.isEmpty()) {
                    System.out.println("Failed to save user:");
                    violations.forEach(System.out::println);
                }
            } catch (EntityExistsException | IllegalArgumentException e) {
                System.out.println("Failed to save user: " + e.getMessage());
            }
        });
    }
    
    private Menu.MenuOption<UserService> newUpdateUserOption() {
        return new Menu.MenuOption<>("Update user", client -> {
            client.findUserById(askUserId()).ifPresentOrElse(dto -> {
                runUpdateMenu(dto);
                try {
                    Set<String> violations = client.updateUser(dto);
                    if (!violations.isEmpty()) {
                        System.out.println("Failed to update user:");
                        violations.forEach(System.out::println);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Failed to update user: " + e.getMessage());
                }
            }, this::printUserNotFound);
        });
    }
    
    private Menu.MenuOption<UserService> newDeleteUserOption() {
        return new Menu.MenuOption<>("Delete user", client -> {
            client.findUserById(askUserId()).ifPresentOrElse(dto -> {
                try {
                    client.deleteUser(dto);
                } catch (IllegalArgumentException e) {
                    System.out.println("Failed to delete user: " + e.getMessage());
                }
            }, this::printUserNotFound);
        });
    }
    
    private Menu<UserDTO> newUpdateMenu() {
        return Menu.StepBuilder.<UserDTO>newBuilder()
                .withPrompt("Choose option: ")
                .withRequester(requester)
                .withOption(new Menu.MenuOption<>("Change name", client -> client.setName(askUserName())))
                .withOption(new Menu.MenuOption<>("Change email", client -> client.setEmail(askUserEmail())))
                .withOption(new Menu.MenuOption<>("Change age", client -> client.setAge(askUserAge())))
                .withOption(new Menu.MenuOption<>("Update user", client -> updateMenuRunning = false))
                .build();
    }
    
    private void runUpdateMenu(UserDTO dto) {
        updateMenuRunning = true;
        while (updateMenuRunning) {
            System.out.println(dto);
            updateMenu.chooseOptionAndExecute(dto);
        }
    }
    
    private void printUserNotFound() {
        System.out.println("Failed to find user");
    }
    
    private int askUserId() {
        return requester.askUnsignedInteger("Enter user ID: ");
    }
    
    private String askUserName() {
        return requester.askString("Enter user name: ");
    }
    
    private String askUserEmail() {
        return requester.askString("Enter user email: ");
    }
    
    private int askUserAge() {
        return requester.askUnsignedInteger("Enter user age: ");
    }
}
