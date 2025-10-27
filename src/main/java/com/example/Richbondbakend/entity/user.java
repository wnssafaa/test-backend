package com.example.Richbondbakend.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
@Entity

@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
public class user {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    private String email;

    private String username;
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", columnDefinition = "VARCHAR(25)")
    private Role role;

    // Getters et setters existants (sans nom/prenom)
    public Long getId() { return id; }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    // Ancien champ imagePath - à supprimer progressivement
    @Column(columnDefinition = "LONGTEXT")
    private String imagePath;
    
    // Nouveau système d'images par URL - Une seule image par utilisateur
    @JsonManagedReference
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private UserImage image;

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    // Méthodes pour gérer l'image unique
    public UserImage getImage() {
        return image;
    }

    public void setImage(UserImage image) {
        this.image = image;
        if (image != null) {
            image.setUser(this);
        }
    }

    // Méthode pour obtenir l'URL de l'image (pour compatibilité)
    public String getImageUrl() {
        if (image != null) {
            return "/api/users/" + id + "/images/" + image.getId();
        }
        return null;
    }

    // Méthode pour obtenir l'URL de la thumbnail
    public String getThumbnailUrl() {
        if (image != null) {
            return "/api/users/" + id + "/images/" + image.getId() + "/thumbnail";
        }
        return null;
    }
}
