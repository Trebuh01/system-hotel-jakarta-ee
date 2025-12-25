package org.example.systemhotel.service;



import org.example.systemhotel.model.User;
import org.example.systemhotel.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import jakarta.transaction.Transactional;
import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import jakarta.security.enterprise.identitystore.Pbkdf2PasswordHash;

@LocalBean
@Stateless
public class UserService {

    @Inject
    private UserRepository userRepo;

    @Inject
    private Pbkdf2PasswordHash passwordHash;

    public List<User> fetchAll() {
        return userRepo.findAll();
    }

    public Optional<User> fetchById(UUID id) {
        return userRepo.find(id);
    }

    public Optional<User> fetchByLogin(String login) {
        return userRepo.findByLogin(login);
    }

    public User register(User user) {
        if (user.getId() == null) {
            user.setId(UUID.randomUUID());
        }
        if (user.getPassword() == null || user.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        String hashed = passwordHash.generate(user.getPassword().toCharArray());
        user.setPassword(hashed);

        userRepo.save(user);
        return user;
    }
}
