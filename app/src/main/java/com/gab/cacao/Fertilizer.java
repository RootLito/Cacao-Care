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
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class Fertilizer extends AppCompatActivity {

    private ImageView back, logout;
    private Button ureaBtn, rockBtn, potashBtn;
    private TextView bloom;
    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fertilizer);

        // Status bar color setup
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        // Back and logout buttons
        logout = findViewById(R.id.lougout);
        back = findViewById(R.id.back);

        logout.setOnClickListener(v -> showLogoutDialog());
        back.setOnClickListener(v -> startActivity(new Intent(Fertilizer.this, MainActivity.class)));

        // Fertilizer buttons
        ureaBtn = findViewById(R.id.urea);
        rockBtn = findViewById(R.id.rock);
        potashBtn = findViewById(R.id.potash);

        Button testNotifBtn = findViewById(R.id.notif);
        testNotifBtn.setOnClickListener(v -> {
            Context context = Fertilizer.this;
            sendFertilizerNotification(context, "Fertilizer Reminder", "It's time to apply fertilizer!");
        });

        ureaBtn.setOnClickListener(v -> showFertilizerDialog(
                "Urea (CO(NH₂)₂)",
                R.drawable.urea,
                "Urea (CO(NH₂)₂) is a widely used nitrogen fertilizer that provides plants with an accessible source of nitrogen, essential for healthy growth and high yields. Known for its effectiveness, versatility, and affordability, it plays a key role in global agriculture."
        ));

        rockBtn.setOnClickListener(v -> showFertilizerDialog(
                "Rock Phosphate",
                R.drawable.rock,
                "Rock phosphate is a natural mineral rich in phosphorus, essential for plant growth and commonly used in agriculture to boost soil fertility. In cocoa cultivation, it provides a steady phosphorus supply that supports strong root development, flowering, and fruiting, leading to healthier trees, higher yields, and improved bean quality, enhancing the sustainability and profitability of cocoa farming."
        ));

        potashBtn.setOnClickListener(v -> showFertilizerDialog(
                "Muriate of Potash",
                R.drawable.potash, // Replace with your image file
                "Muriate of Potash, or potassium chloride, is a widely used potassium fertilizer that supports plant growth, root development, and overall health. In cocoa cultivation, it supplies essential potassium needed for processes like photosynthesis and water regulation, improving plant vigor, yield, and resistance to diseases and environmental stress."
        ));



        if (user != null) {
            String uid = user.getUid();

            db.collection("farm").document(uid)
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            String firstBloom = document.getString("firstBloom");
                            if (firstBloom != null) {
                                LinearLayout container = findViewById(R.id.fertilizerContainer);
                                displayFertilizerSchedule(firstBloom, container);
                            }
                        }
                    });
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    "fertilizer_channel",
                    "Fertilizer Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription("Reminders for fertilizer application");
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }


    }

    public void displayFertilizerSchedule(String firstBloomDate, LinearLayout container) {
        SimpleDateFormat inputFormat = new SimpleDateFormat("M/d/yyyy", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());

        int[] monthOffsets = {0, 2, 4, 6, 12};
        String[] tasks = {
                "Apply Urea + MOP",
                "2nd fertilizer dose",
                "3rd fertilizer dose",
                "Optional dose (post-harvest)",
                "Apply Rock Phosphate"
        };

        String[] notes = {
                "Boost for flowering & pod set",
                "Support for pod development",
                "Helps pod maturing",
                "Post-harvest recovery feeding",
                "Annual dose for root strength"
        };

        try {
            Date bloomDate = inputFormat.parse(firstBloomDate);
            Calendar calendar = Calendar.getInstance();

            for (int i = 0; i < monthOffsets.length; i++) {
                calendar.setTime(bloomDate);
                calendar.add(Calendar.MONTH, monthOffsets[i]);

                String monthYear = outputFormat.format(calendar.getTime());
                String displayText = monthYear + " - " + tasks[i] + "\n" + notes[i];

                // 🔸 Make the date (monthYear) bold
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

                Calendar now = Calendar.getInstance();
                if (now.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
                        now.get(Calendar.MONTH) == calendar.get(Calendar.MONTH)) {

                    int day = now.get(Calendar.DAY_OF_MONTH);
                    if (day >= 1 && day <= 3) {
                        String msg = "Time to " + tasks[i] + " – " + notes[i];
                        sendFertilizerNotification(container.getContext(), "Cacao Care", msg);
                    }
                }
            }


        } catch (ParseException e) {
            e.printStackTrace();
            Log.e("FERTILIZER_SCHEDULE", "Date parse error: " + e.getMessage());
        }
    }

    private void sendFertilizerNotification(Context context, String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "fertilizer_channel")
                .setSmallIcon(R.drawable.cacao) // ✅ Your icon here
                .setContentTitle(title) // ✅ App name or "Cacao Care"
                .setContentText(message) // ✅ Message about the task
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        int notificationId = (int) System.currentTimeMillis(); // unique ID
        notificationManager.notify(notificationId, builder.build());
    }





    private void showLogoutDialog() {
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
    }

    private void showFertilizerDialog(String title, int imageResId, String message) {
        Dialog dialog = new Dialog(Fertilizer.this);
        dialog.setContentView(R.layout.fertlizer_dialog);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView dialogTitle = dialog.findViewById(R.id.dialogTitle);
        TextView dialogMessage = dialog.findViewById(R.id.dialogMessage);
        ImageView fertImage = dialog.findViewById(R.id.fertImage);
        Button btnDismiss = dialog.findViewById(R.id.btnDismiss);

        dialogTitle.setText(title);
        dialogMessage.setText(message);
        fertImage.setImageResource(imageResId);

        btnDismiss.setOnClickListener(view -> dialog.dismiss());

        dialog.show();
    }




}
