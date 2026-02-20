package com.kce.UserMgmtService.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class TokenBlacklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 1000)
    private String token;

    private LocalDateTime blacklistedAt = LocalDateTime.now();

    public TokenBlacklist() {}

    public TokenBlacklist(String token) {
        this.token = token;
        this.blacklistedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public LocalDateTime getBlacklistedAt() { return blacklistedAt; }
}
