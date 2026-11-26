package com.gestion.app.service;

import com.gestion.app.model.PermissionCode;
import com.gestion.app.model.Roles;
import com.gestion.app.model.User;
import com.gestion.app.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EntityManager entityManager) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityManager = entityManager;
    }

    public User findUserByUsername(String username){
        return userRepository.findUserByUsername(username);
    }

    public User registerNewUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Nom d'utilisateur existe déjà");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public void updateLastLogin(User user) {
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_user(Long id, String firstName, String lastName, String username, String phone, Roles role, boolean resetPassword) {
        User user = userRepository.getReferenceById(id);
        user.setRole(role);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPhone(phone);
        if(resetPassword)
            user.setPassword(passwordEncoder.encode("Passer123"));
        userRepository.save(user);
        entityManager.flush();

    }

    public User updateStatus(boolean actif, Long id) {
        userRepository.changeStatus(actif, id);
        return userRepository.getReferenceById(id);
    }

    public List<User> users(Long id){
        return userRepository.findAllUsers(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete_user(Long id) {
        userRepository.deleteById(id);
        entityManager.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void reset_user(Long id) {
        userRepository.resetUserById(passwordEncoder.encode("Passer123"), id);
        entityManager.flush();
    }

    public User findUserById(Long id) {
        return userRepository.getReferenceById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void update_user(Long id, String username, String firstName, String lastName, String phone, String oldPass, String newPass) {
        User user = userRepository.findUserByUsername(username);

        if(passwordEncoder.matches(oldPass, user.getPassword())){
            user.setId(id);
            user.setPhone(phone);
            user.setUsername(username);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPassword(passwordEncoder.encode(newPass));
            userRepository.save(user);
        }else {
            throw new RuntimeException("Le mot de passe ne correspond pas au mot de passe actuel");
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Set<PermissionCode> getPermissions(Long userId) {
        User user = getUser(userId);
        return user.getPermissions() == null ? Set.of() : Set.copyOf(user.getPermissions());
    }

    @Transactional
    public Set<PermissionCode> remplacerPermissions(Long userId, Set<PermissionCode> permissions) {
        User user = getUser(userId);
        user.setPermissions(permissions == null ? new  HashSet<>() : new HashSet<>(permissions));
        userRepository.save(user);
        return getPermissions(userId);
    }

    @Transactional
    public Set<PermissionCode> ajouterPermission(Long userId, PermissionCode permission) {
        User user = getUser(userId);
        if (user.getPermissions() == null) {
            user.setPermissions(new HashSet<>());
        }
        user.getPermissions().add(permission);
        userRepository.save(user);
        return getPermissions(userId);
    }

    @Transactional
    public Set<PermissionCode> retirerPermission(Long userId, PermissionCode permission) {
        User user = getUser(userId);
        if (user.getPermissions() != null) {
            user.getPermissions().remove(permission);
        }
        userRepository.save(user);
        return getPermissions(userId);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId).orElseThrow(() -> new EntityNotFoundException( "Utilisateur introuvable : " + userId));
    }
}