package io.github.lilacbud.userservice.console;

import io.github.lilacbud.userservice.dto.UserDTO;
import io.github.lilacbud.userservice.service.UserService;
import static java.util.Objects.requireNonNull;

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
            mainMenu.chooseOptionAndExecute(service);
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
        return new Menu.MenuOption<>("Find user", client -> System.out.println(client.findUserById(askUserId())));
    }
    
    private Menu.MenuOption<UserService> newFindAllUsersOption() {
        return new Menu.MenuOption<>("Find all users", client -> client.findAllUsers().forEach(System.out::println));
    }
    
    private Menu.MenuOption<UserService> newCreateUserOption() {
        return new Menu.MenuOption<>("Create new user", client -> {
            UserDTO dto = new UserDTO();
            dto.setName(askUserName());
            dto.setEmail(askUserEmail());
            dto.setAge(askUserAge());
            client.saveUser(dto);
        });
    }
    
    private Menu.MenuOption<UserService> newUpdateUserOption() {
        return new Menu.MenuOption<>("Update user", client -> {
            UserDTO dto = client.findUserById(askUserId());
            updateMenuRunning = true;
            while (updateMenuRunning) {
                updateMenu.chooseOptionAndExecute(dto);
            }
            client.updateUser(dto);
        });
    }
    
    private Menu.MenuOption<UserService> newDeleteUserOption() {
        return new Menu.MenuOption<>("Delete user", client -> client.deleteUserById(askUserId()));
    }
    
    private Menu<UserDTO> newUpdateMenu() {
        return Menu.StepBuilder.<UserDTO>newBuilder()
                .withTitle("Update user:")
                .withPrompt("Choose option: ")
                .withRequester(requester)
                .withOption(new Menu.MenuOption<>("Change name", client -> client.setName(askUserName())))
                .withOption(new Menu.MenuOption<>("Change email", client -> client.setEmail(askUserEmail())))
                .withOption(new Menu.MenuOption<>("Change age", client -> client.setAge(askUserAge())))
                .withOption(new Menu.MenuOption<>("Update user", client -> updateMenuRunning = false))
                .build();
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
