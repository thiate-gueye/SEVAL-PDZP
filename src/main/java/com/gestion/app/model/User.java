package com.gestion.app.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "users",  schema = "usr")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Column(nullable = false, unique = true)
    private String username;
    private String phone;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)
    private boolean actif = false;
    @Column(nullable = false)
    private boolean admin = false;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    private Roles role = Roles.Visiteur;
    @Column(columnDefinition = "NVARCHAR(MAX)")
    @Convert(converter = PermissionCodeSetConverter.class)
    private Set<PermissionCode> permissions = new HashSet<>();
}