package com.educash.service;

import com.educash.model.UserAccount;
import com.educash.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    // CRUD básico
    public List<UserAccount> findAll() {
        return repo.findAll();
    }

    public UserAccount findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserAccount save(UserAccount u) {
        if (u.getCreatedAt() == null) {
            u.setCreatedAt(Instant.now());
        }
        return repo.save(u);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    // Registro
    public UserAccount register(String username, String email, String password) {
        repo.findByUsername(username).ifPresent(u -> {
            throw new RuntimeException("El nombre de usuario ya está en uso");
        });

        UserAccount user = new UserAccount();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(username);
        user.setPassword(password);
        user.setCreatedAt(Instant.now());

        return repo.save(user);
    }

    // Login
    public UserAccount login(String username, String password) {
        UserAccount user = repo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Contraseña incorrecta");
        }

        return user;
    }
}
