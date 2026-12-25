package com.bara.peertutoring.service;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.Map;
import org.mindrot.jbcrypt.BCrypt;

@Stateless
public class AuthService {

    @Inject
    private UserRepository userRepository;

    public User register(String email, String password, String fullName, Role role) {
        if (email == null || email.isBlank() || fullName == null || fullName.isBlank()) {
            throw new ValidationException("Email and full name are required.");
        }
        if (password == null || password.length() < 8) {
            throw new ValidationException("Password must have at least 8 characters.");
        }
        if (role != Role.STUDENT && role != Role.TUTOR) {
            throw new ValidationException("Choose student or tutor.");
        }
        String cleanEmail = email.trim().toLowerCase();
        if (userRepository.findByEmail(cleanEmail) != null) {
            throw new FieldErrorsException(Map.of("email", "This email is already registered."));
        }
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        User user = new User(cleanEmail, hash, fullName.trim(), role);
        userRepository.save(user);
        return user;
    }

    public User login(String email, String password) {
        if (email == null || password == null) {
            return null;
        }
        User user = userRepository.findByEmail(email.trim().toLowerCase());
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            return null;
        }
        return user;
    }
}