package com.example.parking.dto.request;

import com.example.parking.entity.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserRequestDTO {

    @NotBlank(message = "Le nom complet est obligatoire")
    @Size(min = 2, max = 100, message = "Le nom complet doit comporter entre 2 et 100 caractères")
    private String fullName;

    @NotBlank(message = "L'adresse email est obligatoire")
    @Email(message = "Format d'adresse email invalide")
    private String email;

    @Size(max = 30, message = "Le téléphone ne doit pas dépasser 30 caractères")
    private String phone;

    private UserRole role = UserRole.USER;

    @Size(min = 6, message = "Le mot de passe doit comporter au moins 6 caractères")
    private String password;

    public UserRequestDTO() {
    }

    public UserRequestDTO(String fullName, String email, String phone, UserRole role, String password) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role != null ? role : UserRole.USER;
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
