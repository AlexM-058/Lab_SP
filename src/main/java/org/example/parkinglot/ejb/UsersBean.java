package org.example.parkinglot.ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.parkinglot.common.UserDto;
import org.example.parkinglot.common.UserGroups;
import org.example.parkinglot.entities.User;
import org.example.parkinglot.entities.UserGroup;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashSet;

@Stateless
public class UsersBean {
    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;

    @Inject
    private PasswordBean passwordBean;

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void createUser(String username, String email, String password, List<String> groups)
            throws UserValidationException {
        if (username == null || username.isBlank() || username.length() > 255
                || email == null || email.isBlank() || email.length() > 255
                || password == null || password.isBlank()) {
            throw new UserValidationException("Username, email and password are required (username/email: maximum 255 characters).");
        }
        List<String> selectedGroups = groups == null ? List.of() : new ArrayList<>(groups);
        if (!selectedGroups.stream().allMatch(UserGroups.ALL::contains)) {
            throw new UserValidationException("Select only the available user groups.");
        }
        String normalizedUsername = username.strip();
        Long existing = entityManager.createQuery(
                        "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class)
                .setParameter("username", normalizedUsername).getSingleResult();
        if (existing > 0) {
            throw new UserValidationException("This username is already in use.");
        }
        User user = new User();
        user.setUsername(normalizedUsername);
        user.setEmail(email.strip());
        user.setPassword(passwordBean.hashPassword(password));
        entityManager.persist(user);
        for (String group : new LinkedHashSet<>(selectedGroups)) {
            UserGroup membership = new UserGroup();
            membership.setUsername(normalizedUsername);
            membership.setUserGroup(group);
            entityManager.persist(membership);
        }
        // Surface database errors before the transaction returns to the servlet.
        entityManager.flush();
    }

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
