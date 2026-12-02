package org.example.parkinglot.common;

import java.util.List;

public final class UserGroups {
    public static final List<String> ALL = List.of("READ_CARS", "WRITE_CARS", "READ_USERS", "WRITE_USERS");

    private UserGroups() { }
}
