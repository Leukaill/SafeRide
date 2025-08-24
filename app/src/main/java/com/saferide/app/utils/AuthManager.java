package com.saferide.app.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.saferide.app.models.User;

/**
 * AuthManager provides utility methods for managing authentication state
 * and current user information throughout the SafeRide app
 */
public class AuthManager {
    
    private static User currentUser;
    private static final FirebaseAuth mAuth = FirebaseAuth.getInstance();

    /**
     * Get the current authenticated user
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * Set the current user (called after successful login/registration)
     */
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    /**
     * Check if user is currently authenticated
     */
    public static boolean isAuthenticated() {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        return firebaseUser != null && currentUser != null;
    }

    /**
     * Get Firebase Auth instance
     */
    public static FirebaseAuth getFirebaseAuth() {
        return mAuth;
    }

    /**
     * Get current Firebase user
     */
    public static FirebaseUser getFirebaseUser() {
        return mAuth.getCurrentUser();
    }

    /**
     * Clear current user data (called on logout)
     */
    public static void clearCurrentUser() {
        currentUser = null;
    }

    /**
     * Sign out the current user
     */
    public static void signOut() {
        mAuth.signOut();
        clearCurrentUser();
    }

    /**
     * Check if current user has specific role
     */
    public static boolean hasRole(com.saferide.app.models.UserRole role) {
        return currentUser != null && currentUser.getRole() == role;
    }

    /**
     * Get current user's UID
     */
    public static String getCurrentUserId() {
        FirebaseUser firebaseUser = getFirebaseUser();
        return firebaseUser != null ? firebaseUser.getUid() : null;
    }

    /**
     * Get current user's email
     */
    public static String getCurrentUserEmail() {
        FirebaseUser firebaseUser = getFirebaseUser();
        return firebaseUser != null ? firebaseUser.getEmail() : null;
    }
}
