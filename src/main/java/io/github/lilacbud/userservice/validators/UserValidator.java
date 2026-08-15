package io.github.lilacbud.userservice.validators;

import io.github.lilacbud.userservice.model.User;
import java.util.HashSet;
import java.util.Set;

public class UserValidator {
    public Set<String> validate(User user) {
        Set<String> violations = new HashSet<>();
        if (user == null) {
            return violations;
        }
        String name = user.getName();
        if (name == null) {
            violations.add("User name must not be null");
        } else if (name.length() < 1 || name.length() > 50) {
            violations.add("User name length must be between 1 and 50 characters");
        }
        String email = user.getEmail();
        if (email == null) {
            violations.add("User email must not be null");
        } else if (!email.matches(".+@.+\\..+")) {
            violations.add("User email must have a legal format");
        }
        if (user.getAge() <= 0) {
            violations.add("User age must be greater than zero");
        }
        return violations;
    }
}
