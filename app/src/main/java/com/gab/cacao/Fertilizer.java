package com.gab.cacao;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class Fertilizer extends AppCompatActivity {

    private ImageView back, logout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fertilizer);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(Fertilizer.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(Fertilizer.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });

        back = findViewById(R.id.back);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(Fertilizer.this, MainActivity.class);
            startActivity(intent);
        });
    }
}