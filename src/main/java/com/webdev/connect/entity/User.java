package com.webdev.connect.entity;

import com.webdev.connect.project.entity.Project;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "users")
@Schema(
        name = "User",
        description = "Represents a registered user in the system"
)
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // ✅ Use IDENTITY for auto-increment PK
    @Schema(
            description = "Unique identifier of the user",
            example = "101"
    )
    private Integer id;

    @Column(nullable = false)
    @Schema(
            description = "User's display name",
            example = "Rakesh Kumar"
    )
    private String username;

    @Column(nullable = false, unique = true)
    @Schema(
            description = "User's email address (used for login)",
            example = "rakesh@example.com"
    )
    private String email;

    @Column(nullable = false)
    @Schema(
            description = "Hashed password of the user",
            accessMode = Schema.AccessMode.WRITE_ONLY,
            example = "StrongPassword123!"
    )
    private String password;

    @Column(nullable = false)
    @Schema(
            description = "Role assigned to the user",
            example = "ROLE_USER"
    )
    private String role;

    @Column(nullable = false)
    @Schema(
            description = "Indicates whether the user account is active",
            example = "true"
    )
    private boolean enabled = true;

    @CreationTimestamp
    @Column(updatable = false, name = "created_at")
    @Schema(
            description = "Timestamp when the user account was created",
            example = "2025-01-15T10:15:30"
    )
    private LocalDateTime createdAt; // ✅ Use LocalDateTime instead of java.sql.Date

    @UpdateTimestamp
    @Column(name = "updated_at")
    @Schema(
            description = "Timestamp when the user account was last updated",
            example = "2025-02-10T14:45:00"
    )
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Project> projects = new ArrayList<>();

    // Authorities
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    // Spring Security uses this as the username field (we use email for login)
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return enabled; }

    // Getters and setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getRealUsername() { return username; }
    public void setRealUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<Project> getProjects() { return projects; }
    public void setProjects(List<Project> projects) { this.projects = projects; }
}