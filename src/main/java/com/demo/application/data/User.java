package com.demo.application.data;

import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * User entity representing a user of the application.
 * <p>
 * These are the users that can log in to the system and have different roles
 * (GUEST, USER, ADMIN).
 */
@Entity
@Table(name = "application_user")
public class User extends AbstractEntity {

    /**
     * Enum representing the roles a user can have in the system.
     * <p>
     * The roles available are:
     * <ul>
     * <li>{@link #GUEST} - Default user with standard permissions.</li>
     * <li>{@link #USER} - Regular user with standard permissions.</li>
     * <li>{@link #ADMIN} - Administrator with elevated permissions.</li>
     * </ul>
     */
    public enum Role {
        GUEST, USER, ADMIN;
    }

    @NotNull(message = "{user.username.required}")
    @Size(min = 5, max = 20, message = "{user.username.length}")
    @Column(name = "user_name", unique = true)
    private String username;

    @NotNull(message = "{passwd.required}")
    @Size(min = 5, max = 68, message = "{passwd.length}")
    @Column(name = "passwd", length = 68)
    private String passwd;

    @NotNull(message = "{role.required}")
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Role role;

    public User() {
    }

    /**
     * Constructs a new User with the specified id, username, password, and
     * role.
     *
     * @param id
     *            the user id
     * @param username
     *            the unique username for login
     * @param passwd
     *            the password (should be a BCrypt hash, not plaintext)
     * @param role
     *            the user role
     */
    public User(Long id, String username, String passwd, Role role) {
        setId(id);
        setUsername(username);
        setPasswd(passwd);
        setRole(role);
    }

    /**
     * Copy constructor for creating a new User instance by copying the fields
     * from an existing User instance.
     *
     * @param user
     *            the User instance to copy from
     */
    public User(User user) {
        Objects.requireNonNull(user, "User to copy must not be null");
        setId(user.getId());
        setUsername(user.getUsername());
        setPasswd(user.getPasswd());
        setRole(user.getRole());
        setVersion(user.getVersion());
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswd() {
        return passwd;
    }

    public void setPasswd(String passwd) {
        this.passwd = passwd;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
