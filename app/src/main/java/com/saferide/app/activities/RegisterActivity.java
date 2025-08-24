package com.saferide.app.activities;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.saferide.app.MainActivity;
import com.saferide.app.R;
import com.saferide.app.databinding.ActivityRegisterBinding;
import com.saferide.app.models.User;
import com.saferide.app.models.UserRole;
import com.saferide.app.utils.AuthManager;

/**
 * RegisterActivity handles user registration for the SafeRide system
 * Allows users to create accounts with role selection
 */
public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize Firebase Auth and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupUI();
        setupClickListeners();
    }

    private void setupUI() {
        // Setup role selector dropdown
        UserRole[] roles = UserRole.values();
        String[] roleDisplayNames = new String[roles.length];
        for (int i = 0; i < roles.length; i++) {
            roleDisplayNames[i] = roles[i].getDisplayName();
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_dropdown_item_1line, 
            roleDisplayNames
        );
        binding.roleAutoCompleteTextView.setAdapter(adapter);
        
        // Set default selection to Parent
        binding.roleAutoCompleteTextView.setText(roleDisplayNames[0], false);
    }

    private void setupClickListeners() {
        binding.registerButton.setOnClickListener(v -> attemptRegistration());
        binding.loginTextView.setOnClickListener(v -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void attemptRegistration() {
        String fullName = binding.fullNameEditText.getText().toString().trim();
        String email = binding.emailEditText.getText().toString().trim();
        String phoneNumber = binding.phoneEditText.getText().toString().trim();
        String password = binding.passwordEditText.getText().toString().trim();
        String confirmPassword = binding.confirmPasswordEditText.getText().toString().trim();
        
        // Get selected role
        String selectedRoleText = binding.roleAutoCompleteTextView.getText().toString().trim();
        UserRole selectedRole = getSelectedRole(selectedRoleText);

        // Reset errors
        clearErrors();

        // Validate input
        if (!validateInput(fullName, email, phoneNumber, password, confirmPassword)) {
            return;
        }

        // Show loading
        setLoading(true);

        // Create user with Firebase Auth
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Registration successful
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser firebaseUser = mAuth.getCurrentUser();
                            if (firebaseUser != null) {
                                // Create user document in Firestore
                                createUserDocument(firebaseUser.getUid(), fullName, email, 
                                                 phoneNumber, selectedRole);
                            }
                        } else {
                            // Registration failed
                            setLoading(false);
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            
                            String errorMessage = "Registration failed";
                            if (task.getException() != null) {
                                String exceptionMessage = task.getException().getMessage();
                                if (exceptionMessage != null) {
                                    if (exceptionMessage.contains("email address is already in use")) {
                                        errorMessage = "An account with this email already exists";
                                        binding.emailInputLayout.setError(errorMessage);
                                    } else if (exceptionMessage.contains("weak password")) {
                                        errorMessage = "Password is too weak";
                                        binding.passwordInputLayout.setError(errorMessage);
                                    } else {
                                        Toast.makeText(RegisterActivity.this, errorMessage, 
                                                     Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        }
                    }
                });
    }

    private void createUserDocument(String uid, String fullName, String email, 
                                   String phoneNumber, UserRole role) {
        User user = new User(uid, email, fullName, phoneNumber, role);
        
        db.collection("users").document(uid)
                .set(user.toMap())
                .addOnSuccessListener(aVoid -> {
                    Log.d(TAG, "User document created successfully");
                    setLoading(false);
                    
                    // Set current user and redirect
                    AuthManager.setCurrentUser(user);
                    Toast.makeText(RegisterActivity.this, 
                                 "Registration successful!", Toast.LENGTH_SHORT).show();
                    
                    // Redirect to appropriate dashboard
                    Class<?> dashboardClass = getDashboardClass(role);
                    Intent intent = new Intent(RegisterActivity.this, dashboardClass);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "Error creating user document", e);
                    setLoading(false);
                    
                    // Delete the auth user since document creation failed
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser != null) {
                        firebaseUser.delete();
                    }
                    
                    Toast.makeText(RegisterActivity.this, 
                                 "Registration failed. Please try again.", 
                                 Toast.LENGTH_SHORT).show();
                });
    }

    private boolean validateInput(String fullName, String email, String phoneNumber, 
                                 String password, String confirmPassword) {
        boolean isValid = true;

        // Validate full name
        if (TextUtils.isEmpty(fullName)) {
            binding.fullNameInputLayout.setError("Full name is required");
            if (isValid) binding.fullNameEditText.requestFocus();
            isValid = false;
        } else if (fullName.length() < 2) {
            binding.fullNameInputLayout.setError("Full name must be at least 2 characters");
            if (isValid) binding.fullNameEditText.requestFocus();
            isValid = false;
        }

        // Validate email
        if (TextUtils.isEmpty(email)) {
            binding.emailInputLayout.setError("Email is required");
            if (isValid) binding.emailEditText.requestFocus();
            isValid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailInputLayout.setError("Please enter a valid email");
            if (isValid) binding.emailEditText.requestFocus();
            isValid = false;
        }

        // Validate phone number
        if (TextUtils.isEmpty(phoneNumber)) {
            binding.phoneInputLayout.setError("Phone number is required");
            if (isValid) binding.phoneEditText.requestFocus();
            isValid = false;
        } else if (phoneNumber.length() < 10) {
            binding.phoneInputLayout.setError("Please enter a valid phone number");
            if (isValid) binding.phoneEditText.requestFocus();
            isValid = false;
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            binding.passwordInputLayout.setError("Password is required");
            if (isValid) binding.passwordEditText.requestFocus();
            isValid = false;
        } else if (password.length() < 6) {
            binding.passwordInputLayout.setError("Password must be at least 6 characters");
            if (isValid) binding.passwordEditText.requestFocus();
            isValid = false;
        }

        // Validate confirm password
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.confirmPasswordInputLayout.setError("Please confirm your password");
            if (isValid) binding.confirmPasswordEditText.requestFocus();
            isValid = false;
        } else if (!password.equals(confirmPassword)) {
            binding.confirmPasswordInputLayout.setError("Passwords do not match");
            if (isValid) binding.confirmPasswordEditText.requestFocus();
            isValid = false;
        }

        return isValid;
    }

    private void clearErrors() {
        binding.fullNameInputLayout.setError(null);
        binding.emailInputLayout.setError(null);
        binding.phoneInputLayout.setError(null);
        binding.roleInputLayout.setError(null);
        binding.passwordInputLayout.setError(null);
        binding.confirmPasswordInputLayout.setError(null);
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

    private UserRole getSelectedRole(String selectedRoleText) {
        // Find the role that matches the display name
        for (UserRole role : UserRole.values()) {
            if (role.getDisplayName().equals(selectedRoleText)) {
                return role;
            }
        }
        
        // Default to PARENT if no match found
        return UserRole.PARENT;
    }

    private void setLoading(boolean loading) {
        if (loading) {
            // Hide register button with fade out
            ObjectAnimator buttonFadeOut = ObjectAnimator.ofFloat(binding.registerButton, "alpha", 1f, 0f);
            buttonFadeOut.setDuration(200);
            buttonFadeOut.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    binding.registerButton.setVisibility(View.GONE);
                    // Show loading container with fade in
                    binding.loadingContainer.setAlpha(0f);
                    binding.loadingContainer.setVisibility(View.VISIBLE);
                    ObjectAnimator loadingFadeIn = ObjectAnimator.ofFloat(binding.loadingContainer, "alpha", 0f, 1f);
                    loadingFadeIn.setDuration(300);
                    loadingFadeIn.start();
                    
                    // Start rotating animation for loading icon
                    ObjectAnimator rotationAnimator = ObjectAnimator.ofFloat(binding.loadingIcon, "rotation", 0f, 360f);
                    rotationAnimator.setDuration(1200);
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
                    // Show register button with fade in
                    binding.registerButton.setAlpha(0f);
                    binding.registerButton.setVisibility(View.VISIBLE);
                    ObjectAnimator buttonFadeIn = ObjectAnimator.ofFloat(binding.registerButton, "alpha", 0f, 1f);
                    buttonFadeIn.setDuration(300);
                    buttonFadeIn.start();
                }
            });
            loadingFadeOut.start();
        }
        
        // Enable/disable form inputs
        binding.registerButton.setEnabled(!loading);
        binding.fullNameEditText.setEnabled(!loading);
        binding.emailEditText.setEnabled(!loading);
        binding.phoneEditText.setEnabled(!loading);
        binding.passwordEditText.setEnabled(!loading);
        binding.confirmPasswordEditText.setEnabled(!loading);
        binding.roleAutoCompleteTextView.setEnabled(!loading);
        binding.loginTextView.setEnabled(!loading);
        
        // Add subtle alpha change to disabled inputs
        float alpha = loading ? 0.7f : 1f;
        binding.fullNameInputLayout.setAlpha(alpha);
        binding.emailInputLayout.setAlpha(alpha);
        binding.phoneInputLayout.setAlpha(alpha);
        binding.roleInputLayout.setAlpha(alpha);
        binding.passwordInputLayout.setAlpha(alpha);
        binding.confirmPasswordInputLayout.setAlpha(alpha);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
