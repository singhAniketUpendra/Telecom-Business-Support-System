package com.aniket.TelecomBSSBackend.Config.Security;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true)
    private String username;  // email or unique login id

    @Column(nullable = false)
    private String password;  // hashed

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;
}