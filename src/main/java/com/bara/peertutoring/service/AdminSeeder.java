package com.bara.peertutoring.service;

import com.bara.peertutoring.entity.Role;
import com.bara.peertutoring.entity.User;
import com.bara.peertutoring.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;

import java.util.logging.Logger;

@Singleton
@Startup
public class AdminSeeder {

    private static final Logger LOG = Logger.getLogger(AdminSeeder.class.getName());

    @Inject
    private UserRepository userRepository;

    @PostConstruct
    void createAdmin() {
        String email = setting("admin.email", "ADMIN_EMAIL");
        String password = setting("admin.password", "ADMIN_PASSWORD");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            LOG.warning("ADMIN_EMAIL / ADMIN_PASSWORD not set: no admin account created.");
            return;
        }

        email = email.trim().toLowerCase();
        if (userRepository.findByEmail(email) != null) {
            return;
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        userRepository.save(new User(email, hash, "Administrator", Role.ADMIN));
        LOG.info("Admin account created: " + email);
    }

    private String setting(String property, String envVar) {
        String value = System.getProperty(property);
        return value != null ? value : System.getenv(envVar);
    }
}