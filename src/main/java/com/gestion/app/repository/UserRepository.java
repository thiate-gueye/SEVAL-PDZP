package com.gestion.app.repository;

import com.gestion.app.model.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    User findUserByUsername(String username);
    boolean existsByUsername(String username);

    @Query("SELECT u FROM User u WHERE u.id>0 AND u.id != ?1 AND NOT u.admin")
    List<User> findAllUsers(Long id);
    @Query("SELECT count(u.username) FROM User u")
    int countUsers();
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.actif = ?1 WHERE u.id = ?2")
    void changeStatus(boolean actif, Long id);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.password = ?1 WHERE u.id = ?2")
    void resetUserById(String password, Long id);
}