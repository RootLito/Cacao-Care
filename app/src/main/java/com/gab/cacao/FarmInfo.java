package com.gab.cacao;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class FarmInfo extends AppCompatActivity {
    private ImageView back, logout;

    private LinearLayout container;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farm_info);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        db = FirebaseFirestore.getInstance();
        container = findViewById(R.id.farmers_container);

        fetchFarmsWithFarmers();

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(FarmInfo.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(FarmInfo.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });

        back = findViewById(R.id.back);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(FarmInfo.this, AdminDashboard.class);
            startActivity(intent);
        });
    }

    private void fetchFarmsWithFarmers() {
        db.collection("farm")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    container.removeAllViews();
                    LayoutInflater inflater = LayoutInflater.from(this);

                    for (QueryDocumentSnapshot farmDoc : querySnapshot) {
                        String firstBloom = farmDoc.getString("firstBloom");
                        String landArea = farmDoc.getString("landArea");
                        String maturity = farmDoc.getString("maturity");

                        // Safe handling for totalTrees field:
                        Object totalTreesObj = farmDoc.get("totalTrees");
                        int totalTrees = 0;
                        if (totalTreesObj instanceof Number) {
                            totalTrees = ((Number) totalTreesObj).intValue();
                        } else if (totalTreesObj instanceof String) {
                            try {
                                totalTrees = Integer.parseInt((String) totalTreesObj);
                            } catch (NumberFormatException e) {
                                totalTrees = 0; // default fallback
                            }
                        } // else keep 0

                        String farmerId = farmDoc.getId();  // or use farmDoc.getString("farmerId");
                        int totalTreesFinal = totalTrees;

                        db.collection("users").document(farmerId)
                                .get()
                                .addOnSuccessListener(userDoc -> {
                                    String farmerName = userDoc.exists() ? userDoc.getString("fullName") : "Unknown Farmer";

                                    // Inflate card layout
                                    View card = inflater.inflate(R.layout.farm_card, container, false);

                                    TextView tvFarmName = card.findViewById(R.id.tvFarmName);
                                    TextView tvFarmDetails = card.findViewById(R.id.tvFarmDetails);

                                    tvFarmName.setText(farmerName);

                                    String farmDetails = "First Bloom: " + (firstBloom != null ? firstBloom : "N/A") + "\n" +
                                            "Land Area: " + (landArea != null ? landArea : "N/A") + "\n" +
                                            "Maturity: " + (maturity != null ? maturity : "N/A") + "\n" +
                                            "Total Trees: " + totalTreesFinal;

                                    tvFarmDetails.setText(farmDetails);

                                    container.addView(card);
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load farms: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
