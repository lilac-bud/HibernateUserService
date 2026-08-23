package io.github.lilacbud.userservice.console;

import java.util.ArrayList;
import java.util.List;
import static java.util.Objects.requireNonNull;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public class Menu<T> {
    private final InputRequester requester;
    private final Optional<String> title;
    private final String prompt;
    private final List<MenuOption<T>> options;
    
    private Menu(StepBuilder<T> builder) {
        this.requester = builder.requester;
        this.title = Optional.ofNullable(builder.title);
        this.prompt = builder.prompt;
        this.options = builder.options;
    }
    
    public MenuOption<T> chooseOption() {
        if (options.size() == 1) {
            return options.get(0);
        }
        Integer option;
        while (true) {
            title.ifPresent(System.out::println);
            IntStream.range(0, options.size())
                    .filter(i -> options.get(i).title.isPresent())
                    .mapToObj(i -> String.format("%d. %s", i + 1, options.get(i).title.get()))
                    .forEach(System.out::println);
            option = requester.askUnsignedInteger(prompt);
            try {
                return options.get(option - 1);
            } catch (IndexOutOfBoundsException e) {
                System.out.println("No such option");
            }
        }
    }
    
    public void chooseOptionAndExecute(T client) {
        chooseOption().execute(client);
    }
    
    public static class MenuOption<T> {
        private final Optional<String> title;
        private final Consumer<T> command;
        
        public MenuOption(String title, Consumer<T> command) {
            this.title = Optional.ofNullable(title);
            this.command = requireNonNull(command, "Command must not be null");
        }
        
        public MenuOption(Consumer<T> command) {
            this(null, command);
        }
        
        public void execute(T client) {
            command.accept(client);
        }
    }
    
    public static interface RequesterBuilder<T> {
        public RequesterBuilder<T> withTitle(String title);
        public RequesterBuilder<T> withPrompt(String prompt);
        public OptionBuilder<T> withRequester(InputRequester requester);
    }
    
    public static interface OptionBuilder<T> {  
        public StepBuilder<T> withOption(MenuOption<T> option);
    }
    
    public static class StepBuilder<T> implements OptionBuilder<T>, RequesterBuilder<T> {
        private InputRequester requester;
        private String title;
        private String prompt;
        private final List<MenuOption<T>> options = new ArrayList<>();
        
        private StepBuilder() {}
        
        public static <T> RequesterBuilder<T> newBuilder() {
            return new StepBuilder<>();
        }
        
        @Override
        public RequesterBuilder<T> withTitle(String title) {
            this.title = title;
            return this;
        }

        @Override
        public RequesterBuilder<T> withPrompt(String prompt) {
            this.prompt = prompt;
            return this;
        }
        
        @Override
        public OptionBuilder<T> withRequester(InputRequester requester) {
            this.requester = requireNonNull(requester, "Input requester must not be null");
            return this;
        }
    
        @Override
        public StepBuilder<T> withOption(MenuOption<T> option) {
            options.add(requireNonNull(option, "Option must not be null"));
            return this;
        }
        
        public Menu<T> build() {
            return new Menu<>(this);
        }
    }
}
