package org.example.systemhotel.repository;

import org.example.systemhotel.model.User;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import jakarta.enterprise.context.Dependent;

@Dependent
public class UserRepository {

    @PersistenceContext
    private EntityManager em;

    public void save(User user) {
        if (user.getId() == null) {
            throw new IllegalArgumentException("User.id must not be null");
        }
        if (em.find(User.class, user.getId()) == null) {
            em.persist(user);
        } else {
            em.merge(user);
        }
    }

    public List<User> findAll() {
        return em.createQuery("SELECT u FROM User u", User.class).getResultList();
    }

    public Optional<User> find(UUID id) {
        return Optional.ofNullable(em.find(User.class, id));
    }

    public Optional<User> findByLogin(String login) {
        List<User> result = em.createQuery(
                        "SELECT u FROM User u WHERE u.login = :login", User.class)
                .setParameter("login", login)
                .getResultList();
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(result.get(0));
    }
}
