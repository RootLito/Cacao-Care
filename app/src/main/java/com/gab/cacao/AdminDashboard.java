package com.gab.cacao;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class AdminDashboard extends AppCompatActivity {

    private ImageView back, logout;

    private LinearLayout farmers, farmInfo;
    private TextView tvFullName, tvAddress, tvTotalFarmers, tvTotalTrees, tvAccepted, tvPending;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(AdminDashboard.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(AdminDashboard.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvFullName = findViewById(R.id.tvFullName);
        tvAddress = findViewById(R.id.tvAddress);
        tvTotalFarmers = findViewById(R.id.tvTotalFarmers);
        tvTotalTrees = findViewById(R.id.tvTotalTrees);
        tvAccepted = findViewById(R.id.tvAccepted);
        tvPending = findViewById(R.id.tvPending);

        fetchAdminInfo();
        fetchStats();


        farmers = findViewById(R.id.farmers);
        farmInfo = findViewById(R.id.farminfo);


        farmers.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboard.this, Farmers.class);
            startActivity(intent);
        });

        farmInfo.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboard.this, FarmInfo.class);
            startActivity(intent);
        });
    }

    private void fetchAdminInfo() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String role = documentSnapshot.getString("role");

                            if ("admin".equalsIgnoreCase(role)) {
                                String fullName = documentSnapshot.getString("name");

                                tvFullName.setText(fullName != null ? fullName : "N/A");
                            } else {
                                Toast.makeText(this, "Access denied: Not an admin", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "User not found", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to load admin info", Toast.LENGTH_SHORT).show();
                    });
        }
    }


    private void fetchStats() {
        // Fetch total users and count based on status
        db.collection("users")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int totalUsers = 0;
                    int approved = 0;
                    int pending = 0;

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        totalUsers++;

                        String status = doc.getString("status");
                        if ("approved".equalsIgnoreCase(status)) {
                            approved++;
                        } else if ("pending".equalsIgnoreCase(status)) {
                            pending++;
                        }
                    }

                    // Set stats safely, default is zero
                    tvTotalFarmers.setText(String.valueOf(totalUsers));
                    tvAccepted.setText(String.valueOf(approved));
                    tvPending.setText(String.valueOf(pending));
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch user stats: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    Log.e("fetchStats", "Error fetching user stats", e);
                });


        // Fetch total trees from farm collection
        db.collection("farm")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int totalTrees = 0;

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        // This handles both string and integer types for totalTrees
                        Object trees = doc.get("totalTrees");

                        if (trees instanceof Number) {
                            totalTrees += ((Number) trees).intValue();
                        } else if (trees instanceof String) {
                            try {
                                totalTrees += Integer.parseInt((String) trees);
                            } catch (NumberFormatException e) {
                                // Optional: log ignored parsing errors
                            }
                        }
                    }

                    tvTotalTrees.setText(String.valueOf(totalTrees));
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to fetch tree data", Toast.LENGTH_SHORT).show();
                });
    }



}
