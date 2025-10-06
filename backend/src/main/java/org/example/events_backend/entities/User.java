package org.example.events_backend.entities;

import com.fasterxml.jackson.annotation.JsonProperty;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.ws.rs.DefaultValue;
import java.util.Date;

public class User {
    private Integer id;

    @NotNull(message = "Email field is required")
    @NotEmpty(message = "Email field is required")
    private String email;

    @NotNull(message = "First name field is required")
    @NotEmpty(message = "First name field is required")
    @JsonProperty("first_name")
    private String firstName;

    @NotNull(message = "Last name field is required")
    @NotEmpty(message = "Last name field is required")
    @JsonProperty("last_name")
    private String lastName;

    @NotNull(message = "Role field is required")
    @NotEmpty(message = "Role field is required")
    private String role;

    @NotNull(message = "Is active field is required")
    @NotEmpty(message = "Is active field is required")
    @DefaultValue("true")
    @JsonProperty("is_active")
    private Boolean isActive;

    @NotNull(message = "Hashed password field is required")
    @NotEmpty(message = "Hashed password field is required")
    @JsonProperty("hashed_password")
    private String hashedPassword;

    public Integer getId() {
        return id;
    }

    public String getRole() {
        return role;
    }

    public String getHashedPassword() {
        return hashedPassword;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public void setHashedPassword(String hashedPassword) {
        this.hashedPassword = hashedPassword;
    }
}
