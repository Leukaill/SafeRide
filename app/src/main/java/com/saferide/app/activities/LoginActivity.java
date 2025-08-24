package com.saferide.app.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AnimationUtils;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.saferide.app.MainActivity;
import com.saferide.app.R;
import com.saferide.app.databinding.ActivityLoginBinding;
import com.saferide.app.models.User;
import com.saferide.app.models.UserRole;
import com.saferide.app.utils.AuthManager;

/**
 * LoginActivity handles user authentication for the SafeRide system
 * Supports Firebase Auth with email/password and role-based routing
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupClickListeners();
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is already signed in, redirect to appropriate dashboard
            redirectToDashboard(currentUser.getUid());
        }
    }

    private void setupClickListeners() {
        binding.loginButton.setOnClickListener(v -> attemptLogin());
        binding.registerTextView.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void attemptLogin() {
        String email = binding.emailEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();

        // Reset errors
        binding.emailInputLayout.setError(null);
        binding.passwordInputLayout.setError(null);

        // Validate input
        if (TextUtils.isEmpty(email)) {
            binding.emailInputLayout.setError("Email is required");
            binding.emailEditText.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInputLayout.setError("Please enter a valid email");
            binding.emailEditText.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            binding.passwordInputLayout.setError("Password is required");
            binding.passwordEditText.requestFocus();
            return;
        }

        if (password.length() < 6) {
            binding.passwordInputLayout.setError("Password must be at least 6 characters");
            binding.passwordEditText.requestFocus();
            return;
        }

        // Show loading
        setLoading(true);

        // Sign in with Firebase Auth
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        setLoading(false);
                        if (task.isSuccessful()) {
                            // Sign in success
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();
                            if (user != null) {
                                // Update last login time and redirect
                                updateLastLoginTime(user.getUid());
                                redirectToDashboard(user.getUid());
                            }
                        } else {
                            // Sign in failed
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            String errorMessage = "Authentication failed";
                            if (task.getException() != null) {
                                String exceptionMessage = task.getException().getMessage();
                                if (exceptionMessage != null) {
                                    if (exceptionMessage.contains("password is invalid")) {
                                        errorMessage = "Invalid password";
                                        binding.passwordInputLayout.setError(errorMessage);
                                    } else if (exceptionMessage.contains("no user record")) {
                                        errorMessage = "No account found with this email";
                                        binding.emailInputLayout.setError(errorMessage);
                                    } else {
                                        Toast.makeText(LoginActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        }
                    }
                });
    }

    private void updateLastLoginTime(String uid) {
        db.collection("users").document(uid)
                .update("lastLoginAt", com.google.firebase.Timestamp.now())
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Last login time updated"))
                .addOnFailureListener(e -> Log.w(TAG, "Error updating last login time", e));
    }

    private void redirectToDashboard(String uid) {
        // Get user data from Firestore to determine role
        db.collection("users").document(uid)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            User user = User.fromMap(document.getData());
                            AuthManager.setCurrentUser(user);
                            
                            // Redirect based on user role
                            Class<?> dashboardClass = getDashboardClass(user.getRole());
                            Intent intent = new Intent(LoginActivity.this, dashboardClass);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Log.d(TAG, "No such document");
                            Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
                            mAuth.signOut();
                        }
                    } else {
                        Log.d(TAG, "get failed with ", task.getException());
                        Toast.makeText(this, "Failed to load user data", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private Class<?> getDashboardClass(UserRole role) {
        if (role == null) return MainActivity.class;
        
        switch (role) {
            case PARENT:
                return ParentDashboardActivity.class;
            case DRIVER:
                // TODO: Replace with DriverDashboardActivity when created
                return MainActivity.class;
            case ADMIN:
                // TODO: Replace with AdminDashboardActivity when created
                return MainActivity.class;
            case TRANSPORT_MANAGER:
                // TODO: Replace with TransportManagerDashboardActivity when created
                return MainActivity.class;
            default:
                return MainActivity.class;
        }
    }

    private void setLoading(boolean loading) {
        if (loading) {
            // Hide login button with fade out
            ObjectAnimator buttonFadeOut = ObjectAnimator.ofFloat(binding.loginButton, "alpha", 1f, 0f);
            buttonFadeOut.setDuration(200);
            buttonFadeOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    binding.loginButton.setVisibility(View.GONE);
                    // Show loading container with fade in
                    binding.loadingContainer.setAlpha(0f);
                    binding.loadingContainer.setVisibility(View.VISIBLE);
                    ObjectAnimator loadingFadeIn = ObjectAnimator.ofFloat(binding.loadingContainer, "alpha", 0f, 1f);
                    loadingFadeIn.setDuration(300);
                    loadingFadeIn.start();
                    
                    // Start rotating animation for loading icon
                    ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(binding.loadingIcon, "rotation", 0f, 360f);
                    rotationAnimator.setDuration(1000);
                    rotationAnimator.setRepeatCount(ValueAnimator.INFINITE);
                    rotationAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
                    rotationAnimator.start();
                    binding.loadingIcon.setTag(rotationAnimator); // Store for later cancellation
                }
            });
            buttonFadeOut.start();
        } else {
            // Stop loading animation
            ObjectAnimator rotationAnimator = (ObjectAnimator) binding.loadingIcon.getTag();
            if (rotationAnimator != null) {
                rotationAnimator.cancel();
            }
            
            // Hide loading container with fade out
            ObjectAnimator loadingFadeOut = ObjectAnimator.ofFloat(binding.loadingContainer, "alpha", 1f, 0f);
            loadingFadeOut.setDuration(200);
            loadingFadeOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    binding.loadingContainer.setVisibility(View.GONE);
                    // Show login button with fade in
                    binding.loginButton.setAlpha(0f);
                    binding.loginButton.setVisibility(View.VISIBLE);
                    ObjectAnimator buttonFadeIn = ObjectAnimator.ofFloat(binding.loginButton, "alpha", 0f, 1f);
                    buttonFadeIn.setDuration(300);
                    buttonFadeIn.start();
                }
            });
            loadingFadeOut.start();
        }
        
        // Enable/disable form inputs
        binding.loginButton.setEnabled(!loading);
        binding.emailEditText.setEnabled(!loading);
        binding.passwordEditText.setEnabled(!loading);
        binding.registerTextView.setEnabled(!loading);
        
        // Add subtle alpha change to disabled inputs
        float alpha = loading ? 0.6f : 1f;
        binding.emailInputLayout.setAlpha(alpha);
        binding.passwordInputLayout.setAlpha(alpha);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
