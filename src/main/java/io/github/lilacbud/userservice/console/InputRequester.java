package io.github.lilacbud.userservice.console;

import static java.util.Objects.requireNonNull;
import java.util.Optional;
import java.util.Scanner;

public final class InputRequester {
    final Scanner scanner;
    
    public InputRequester(Scanner scanner) {
        this.scanner = requireNonNull(scanner, "Scanner must not be null");
    }
    
    public String askString(String prompt) {
        Optional<String> validatedString;
        do {
            if (prompt != null) {
                System.out.print(prompt);
            }
            validatedString = validateInput(scanner.nextLine());
        } while (validatedString.isEmpty());
        return validatedString.get();
    }
    
    public String askString() {
        return askString(null);
    }
    
    public Integer askUnsignedInteger(String prompt) {
        Optional<Integer> validatedInteger;
        do {
            if (prompt != null) {
                System.out.print(prompt);
            }
            validatedInteger = validateUnsignedIntegerInput(scanner.nextLine());
        } while (validatedInteger.isEmpty());
        return validatedInteger.get();
    }
    
    public Integer askUnsignedInteger() {
        return askUnsignedInteger(null);
    }
    
    private Optional<String> validateInput(String input) {
        if (input == null) {
            System.out.println("Input must not be null");
            return Optional.empty();
        }
        if (input.isBlank()) {
            System.out.println("Input must not be empty");
            return Optional.empty();
        }
        return Optional.of(input.trim());
    }
    
    private Optional<Integer> validateIntegerInput(String input) {
        final Optional<String> validatedInput = validateInput(input);
        if (validatedInput.isPresent()) {
            try {
                return Optional.of(Integer.valueOf(validatedInput.get()));
            } catch (NumberFormatException e) {
                System.out.println("Input must be a whole number");
            }
        }
        return Optional.empty();
    }
    
    private Optional<Integer> validateUnsignedIntegerInput(String input) {
        Optional<Integer> validatedInteger = validateIntegerInput(input);
        if (validatedInteger.isPresent() && validatedInteger.get() < 0) {
            System.out.println("Input must not be negative");
            validatedInteger = Optional.empty();
        }
        return validatedInteger;
    }
}
