package com.yourname.pinit.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.yourname.pinit.R;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    Button btnRegister;
    TextView tvGoLogin;
    ProgressBar progressBar;
    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db    = FirebaseFirestore.getInstance();

        etName            = findViewById(R.id.etName);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister       = findViewById(R.id.btnRegister);
        tvGoLogin         = findViewById(R.id.tvGoLogin);
        progressBar       = findViewById(R.id.progressBar);

        btnRegister.setOnClickListener(v -> registerUser());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name     = etName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm  = etConfirmPassword.getText().toString().trim();

        if (name.isEmpty())    { etName.setError("Enter your name"); etName.requestFocus(); return; }
        if (email.isEmpty())   { etEmail.setError("Enter email"); etEmail.requestFocus(); return; }
        if (password.isEmpty()){ etPassword.setError("Enter password"); etPassword.requestFocus(); return; }
        if (password.length() < 6) { etPassword.setError("Min 6 characters"); etPassword.requestFocus(); return; }
        if (!password.equals(confirm)) { etConfirmPassword.setError("Passwords do not match"); return; }

        progressBar.setVisibility(View.VISIBLE);
        btnRegister.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(authResult -> {
                String uid = mAuth.getCurrentUser().getUid();
                Map<String, Object> user = new HashMap<>();
                user.put("name", name);
                user.put("email", email);
                user.put("profileImage", "");
                user.put("bio", "");
                user.put("followers", 0);
                user.put("following", 0);
                user.put("createdAt", com.google.firebase.Timestamp.now());

                db.collection("users").document(uid).set(user)
                    .addOnSuccessListener(unused -> {
                        progressBar.setVisibility(View.GONE);
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    });
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnRegister.setEnabled(true);
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }
}
