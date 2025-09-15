package com.gab.cacao;

import android.app.Dialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.StyleSpan;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Pruning extends AppCompatActivity {

    private ImageView back, logout;
    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pruning);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        Button testNotifBtn = findViewById(R.id.notif);
        testNotifBtn.setOnClickListener(v -> {
            Context context = Pruning.this;
            sendPruningNotification(context, "Pruning Reminder", "It's time for pruning!");
            sendWeedingNotification(context, "Weeding Reminder", "It's time to weed after pruning!");
        });

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(Pruning.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(Pruning.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });

        back = findViewById(R.id.back);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(Pruning.this, MainActivity.class);
            startActivity(intent);
        });



        if (user != null) {
            String uid = user.getUid();

            db.collection("farm").document(uid)
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            String firstBloom = document.getString("firstBloom");
                            if (firstBloom != null) {
                                LinearLayout pruningContainer = findViewById(R.id.pruningContainer);
                                LinearLayout weedingContainer = findViewById(R.id.weedingContainer);
                                displayPruningSchedule(firstBloom, pruningContainer);
                                displayWeedingSchedule(firstBloom, weedingContainer);
                            }
                        }
                    });
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = getSystemService(NotificationManager.class);

            NotificationChannel fertilizerChannel = new NotificationChannel(
                    "fertilizer_channel",
                    "Fertilizer Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(fertilizerChannel);

            NotificationChannel pruningChannel = new NotificationChannel(
                    "pruning_channel",
                    "Pruning Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(pruningChannel);

            NotificationChannel weedingChannel = new NotificationChannel(
                    "weeding_channel",
                    "Weeding Notifications",
                    NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(weedingChannel);
        }

    }

    public void displayPruningSchedule(String firstBloomDate, LinearLayout container) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("M/d/yyyy", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        int[] pruningMonths = {0, 6, 12};
        String[] tasks = {
                "Light Pruning (Flowering prep)",
                "Canopy Cleaning",
                "Structural Pruning (Annual)"
        };

        try {
            Date bloomDate = inputFormat.parse(firstBloomDate);
            Calendar calendar = Calendar.getInstance();

            for (int i = 0; i < pruningMonths.length; i++) {
                calendar.setTime(bloomDate);
                calendar.add(Calendar.MONTH, pruningMonths[i]);

                String monthYear = outputFormat.format(calendar.getTime());
                String displayText = monthYear + " - " + tasks[i];

                SpannableString spannable = new SpannableString(displayText);
                spannable.setSpan(new StyleSpan(Typeface.BOLD), 0, monthYear.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                TextView textView = new TextView(container.getContext());
                textView.setText(spannable);
                textView.setTextSize(16f);
                textView.setPadding(0, 10, 0, 10);

                container.addView(textView);
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }


    public void displayWeedingSchedule(String firstBloomDate, LinearLayout container) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("M/d/yyyy", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        // Weeding 1 month after each pruning
        int[] weedingMonths = {1, 7, 13};
        String task = "Weeding (post-pruning)";

        try {
            Date bloomDate = inputFormat.parse(firstBloomDate);
            Calendar calendar = Calendar.getInstance();

            for (int monthOffset : weedingMonths) {
                calendar.setTime(bloomDate);
                calendar.add(Calendar.MONTH, monthOffset);

                String monthYear = outputFormat.format(calendar.getTime());
                String displayText = monthYear + " - " + task;

                // Bold the monthYear part
                SpannableString spannable = new SpannableString(displayText);
                spannable.setSpan(
                        new StyleSpan(Typeface.BOLD),
                        0,
                        monthYear.length(),
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                );

                TextView textView = new TextView(container.getContext());
                textView.setText(spannable);
                textView.setTextSize(16f);
                textView.setPadding(0, 10, 0, 10);

                container.addView(textView);
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
    private void sendPruningNotification(Context context, String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "pruning_channel")
                .setSmallIcon(R.drawable.cacao) // Your icon here
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        int notificationId = (int) System.currentTimeMillis();
        notificationManager.notify(notificationId, builder.build());
    }

    private void sendWeedingNotification(Context context, String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "weeding_channel")
                .setSmallIcon(R.drawable.cacao) // Your icon here
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        int notificationId = (int) System.currentTimeMillis();
        notificationManager.notify(notificationId, builder.build());
    }


}