package com.example.traveler;

/** The one admin account, written into the code for the prototype. */
public class AdminAccount {

    private static final String EMAIL = "tahmidkabir5@gmail.com";
    private static final String PASSWORD = "2004Three@5";

    public static boolean isAdminEmail(String email) {
        return EMAIL.equalsIgnoreCase(email.trim());
    }

    /** Returns the admin user, or null if the password is wrong. */
    public static User login(String password) {
        if (!PASSWORD.equals(password)) return null;
        return new User(0, "Admin", EMAIL, User.ROLE_ADMIN);   // normal accounts start at id 1
    }
}