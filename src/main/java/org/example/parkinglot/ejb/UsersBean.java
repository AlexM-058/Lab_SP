package org.example.parkinglot.ejb;

import jakarta.ejb.EJBException;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.example.parkinglot.common.UserDto;
import org.example.parkinglot.entities.User;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Stateless
public class UsersBean {
    private static final Logger LOG = Logger.getLogger(UsersBean.class.getName());

    @PersistenceContext(unitName = "default")
    private EntityManager entityManager;

    public List<UserDto> findAllUsers() {
        LOG.info("findAllUsers");
        try {
            List<User> users = entityManager.createQuery(
                    "SELECT u FROM User u ORDER BY u.id", User.class)
                    .getResultList();
            return copyUsersToDto(users);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Could not load users", ex);
            throw new EJBException(ex);
        }
    }

    private List<UserDto> copyUsersToDto(List<User> users) {
        List<UserDto> result = new ArrayList<>(users.size());
        for (User user : users) {
            result.add(new UserDto(user.getId(), user.getUsername(), user.getEmail()));
        }
        return result;
    }
}
