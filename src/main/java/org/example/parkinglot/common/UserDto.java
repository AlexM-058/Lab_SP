package org.example.parkinglot.common;

public class UserDto {
    private final String username;
    private final String email;
    private final Long id;

    public UserDto(Long id, String username, String email) {
        this.username = username;
        this.email = email;
        this.id = id;
    }

    public Long getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }
}
