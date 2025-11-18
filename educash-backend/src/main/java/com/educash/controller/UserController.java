package com.educash.controller;

import com.educash.model.UserAccount;
import com.educash.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    // Obtener todos los usuarios
    @GetMapping
    public List<UserAccount> all() {
        return service.findAll();
    }

    // Obtener un usuario por id
    @GetMapping("/{id}")
    public UserAccount get(@PathVariable Long id) {
        return service.findById(id);
    }

    // Actualizar usuario por id (para settings)
    @PutMapping("/{id}")
    public UserAccount update(@PathVariable Long id, @RequestBody UserAccount incoming) {
        UserAccount existing = service.findById(id);

        // Perfil
        existing.setFullName(incoming.getFullName());
        existing.setEmail(incoming.getEmail());
        // existing.setUsername(incoming.getUsername()); // solo si permites cambiarlo

        // Notificaciones
        existing.setNotifTransactions(incoming.getNotifTransactions());
        existing.setNotifBudgetAlerts(incoming.getNotifBudgetAlerts());
        existing.setNotifSavingsGoals(incoming.getNotifSavingsGoals());
        existing.setNotifAiTips(incoming.getNotifAiTips());
        existing.setNotifEmail(incoming.getNotifEmail());

        // Apariencia
        existing.setTheme(incoming.getTheme());
        existing.setAnimations(incoming.getAnimations());
        existing.setLanguage(incoming.getLanguage());

        return service.save(existing);
    }

    // Crear usuario (CRUD general)
    @PostMapping
    public UserAccount create(@RequestBody UserAccount u) {
        return service.save(u);
    }

    // Eliminar un usuario por id
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
