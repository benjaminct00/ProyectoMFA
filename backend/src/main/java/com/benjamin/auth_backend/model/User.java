package com.benjamin.auth_backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String firstName;   // nombre

    @Column(nullable = false)
    private String lastName;    // apellidos

    @Column(unique = true, nullable = false)
    private String email;       // correo

    @Column(nullable = false)
    private String password;    // contraseña (encriptada)
}
