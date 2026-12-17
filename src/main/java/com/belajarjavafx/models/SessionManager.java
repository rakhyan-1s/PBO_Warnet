package com.belajarjavafx.models;

/**
 * Menyimpan data sesi pengguna yang sedang login.
 * Sifatnya static sehingga bisa diakses dari semua controller.
 */
public class SessionManager {

    private static int currentUserId = -1;
    private static String currentUsername;
    private static String currentRole;

    public static int getCurrentUserId() {
        return currentUserId;
    }

    public static void setCurrentUserId(int userId) {
        currentUserId = userId;
    }

    public static String getCurrentUsername() {
        return currentUsername;
    }

    public static void setCurrentUsername(String username) {
        currentUsername = username;
    }

    public static String getCurrentRole() {
        return currentRole;
    }

    public static void setCurrentRole(String role) {
        currentRole = role;
    }

    public static boolean isUserLoggedIn() {
        return currentUserId != -1;
    }

    /** Apakah yang login seorang admin. */
    public static boolean isAdmin() {
        return "admin".equalsIgnoreCase(currentRole);
    }

    public static void logout() {
        currentUserId = -1;
        currentUsername = null;
        currentRole = null;
    }
}
