package com.gab.cacao;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;


public class MainActivity extends AppCompatActivity {

    private LinearLayout home, farm, fertilizer, pruning;
    private  ImageView logout;
    private TextView tvFullName, tvAddress, tvTotalTrees, tvFirstBloom;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvFullName = findViewById(R.id.tvFullName);
        tvAddress = findViewById(R.id.tvAddress);

        tvTotalTrees = findViewById(R.id.tvTotalTrees);
        tvFirstBloom = findViewById(R.id.tvFirstBloom);

        loadUserData();
        loadFarmData();

        home = findViewById(R.id.home);
        farm = findViewById(R.id.farm);
        fertilizer = findViewById(R.id.fertilizer);
        pruning = findViewById(R.id.pruning);

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(MainActivity.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(MainActivity.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });


        home.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MainActivity.class);
            startActivity(intent);
        });

        farm.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Farm.class);
            startActivity(intent);
        });

        fertilizer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Fertilizer.class);
            startActivity(intent);
        });

        pruning.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Pruning.class);
            startActivity(intent);
        });


    }

    private void loadUserData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();

            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String fullName = documentSnapshot.getString("fullName");
                            String address = documentSnapshot.getString("address");

                            tvFullName.setText(fullName != null ? fullName : "No name found");
                            tvAddress.setText(address != null ? address : "No address found");
                        } else {
                            tvFullName.setText("");
                            tvAddress.setText("");
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Failed to load user data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }

    private void loadFarmData() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String uid = user.getUid();

            db.collection("farm").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            String totalTrees = documentSnapshot.getString("totalTrees");
                            String firstBloom = documentSnapshot.getString("firstBloom");

                            tvTotalTrees.setText(totalTrees != null ? totalTrees : "No data");
                            tvFirstBloom.setText(firstBloom != null ? firstBloom : "No data");
                        } else {
                            tvTotalTrees.setText("No Data");
                            tvFirstBloom.setText("No Data");
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Failed to load farm data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        }
    }
}