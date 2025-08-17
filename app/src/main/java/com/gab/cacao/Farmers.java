package com.gab.cacao;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class Farmers extends AppCompatActivity {
    private ImageView back, logout;
    private LinearLayout container;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farmers);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        db = FirebaseFirestore.getInstance();
        container = findViewById(R.id.farmers_container);

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(Farmers.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(Farmers.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });

        back = findViewById(R.id.back);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(Farmers.this, AdminDashboard.class);
            startActivity(intent);
        });

        fetchFarmers();
    }

    private void fetchFarmers() {
        db.collection("users")
                .whereEqualTo("role", "farmer")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    container.removeAllViews();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String name = doc.getString("fullName");
                        String email = doc.getString("email");
                        String address = doc.getString("address");
                        String status = doc.getString("status");
                        String userId = doc.getId();

                        View cardView = getLayoutInflater().inflate(R.layout.item_farmer_card, container, false);

                        TextView nameView = cardView.findViewById(R.id.tvFullname);
                        TextView statusView = cardView.findViewById(R.id.tvStatus);
                        TextView emailView = cardView.findViewById(R.id.tvEmail);
                        TextView addressView = cardView.findViewById(R.id.tvAddress);
                        Button approveBtn = cardView.findViewById(R.id.btnApprove);
                        Button rejectBtn = cardView.findViewById(R.id.btnReject);

                        nameView.setText(name != null ? name : "N/A");
                        statusView.setText(name != null ? status : "");
                        emailView.setText(email != null ? email : "");
                        addressView.setText(address != null ? address : "");

                        approveBtn.setOnClickListener(v -> updateStatus(userId, "approved"));
                        rejectBtn.setOnClickListener(v -> updateStatus(userId, "rejected"));

                        container.addView(cardView);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load farmers: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }


    private void updateStatus(String userId, String status) {
        DocumentReference ref = db.collection("users").document(userId);
        Log.d("Firestore", "Trying to update status for userId: " + userId + " to " + status);

        ref.update("status", status)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Status updated to " + status, Toast.LENGTH_SHORT).show();
                    fetchFarmers();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update status: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    e.printStackTrace();
                });
    }

}
