package org.example.parkinglot.ejb;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.parkinglot.common.UserDto;
import org.example.parkinglot.entities.User;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class UsersBean {
    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;

    public List<UserDto> findAllUsers() {
        List<User> users = entityManager.createQuery(
                "SELECT u FROM User u ORDER BY u.id", User.class).getResultList();
        List<UserDto> result = new ArrayList<>();
        for (User user : users) {
            result.add(new UserDto(user.getId(), user.getUsername(), user.getEmail()));
        }
        return result;
    }
}
