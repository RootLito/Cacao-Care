package com.gab.cacao;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class Login extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private TextView btnGoToRegister;
    private Spinner spinnerRole;
    private CheckBox checkboxShowPassword;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoToRegister = findViewById(R.id.btnGoToRegister);
        spinnerRole = findViewById(R.id.spinnerRole);
        checkboxShowPassword = findViewById(R.id.checkboxShowPassword);

        String[] roles = {"Farmer", "Admin"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, roles);
        spinnerRole.setAdapter(adapter);

        checkboxShowPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                etPassword.setInputType(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            } else {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }
            etPassword.setSelection(etPassword.length());
        });

        btnLogin.setOnClickListener(v -> loginUser());

        btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(Login.this, Register.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String selectedRole = spinnerRole.getSelectedItem().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    FirebaseUser user = mAuth.getCurrentUser();
                    if (user != null) {
                        String uid = user.getUid();

                        db.collection("users").document(uid)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        String fullName = documentSnapshot.getString("fullName");
                                        String name = documentSnapshot.getString("name");
                                        String displayName = (fullName != null) ? fullName : name;

                                        String address = documentSnapshot.getString("address");
                                        String status = documentSnapshot.getString("status");
                                        String role = documentSnapshot.getString("role");

                                        if (role == null || !role.equalsIgnoreCase(selectedRole)) {
                                            Toast.makeText(Login.this, "Invalid role selected", Toast.LENGTH_LONG).show();
                                            return;
                                        }

                                        if (role.equalsIgnoreCase("farmer")) {
                                            if (status == null || !status.equalsIgnoreCase("approved")) {
                                                Toast.makeText(Login.this, "Your account is not approved yet", Toast.LENGTH_LONG).show();
                                                return;
                                            }
                                        }

                                        Toast.makeText(Login.this, "Welcome " + selectedRole + " " + displayName, Toast.LENGTH_SHORT).show();

                                        Intent intent;
                                        if (role.equalsIgnoreCase("farmer")) {
                                            intent = new Intent(Login.this, MainActivity.class);
                                        } else if (role.equalsIgnoreCase("admin")) {
                                            intent = new Intent(Login.this, AdminDashboard.class);
                                        } else {
                                            Toast.makeText(Login.this, "Unknown role", Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        intent.putExtra("fullName", displayName);
                                        intent.putExtra("address", address);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Toast.makeText(Login.this, "User data not found in Database", Toast.LENGTH_LONG).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(Login.this, "Failed to fetch user data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(Login.this, "Login failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}
