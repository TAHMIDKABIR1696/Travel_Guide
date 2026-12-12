package com.example.traveler;

/** A registered traveler (or, later, an admin). */
public class User {

    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    public final int id;
    public final String displayName;
    public final String email;
    public final String role;

    public User(int id, String displayName, String email, String role) {
        this.id = id;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}