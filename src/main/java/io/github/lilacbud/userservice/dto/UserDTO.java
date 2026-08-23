package io.github.lilacbud.userservice.dto;

public class UserDTO {
    private long id;
    private String name;
    private String email;
    private int age;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }
    
    @Override
    public String toString() {
        return String.format("User ID: %d Name: %s Email: %s Age: %d", id, name, email, age);
    }
}
