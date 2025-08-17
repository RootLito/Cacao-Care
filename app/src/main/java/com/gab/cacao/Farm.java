package com.gab.cacao;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class Farm extends AppCompatActivity {

    private Dialog dialog;
    private EditText etArea, etTotalTrees, etFirstBloom, etMaturity;
    private Button btnAdd, btnSave, update, delete;
    private ImageView back, logout;

    private LinearLayout upDel;
    private TextView land, trees, bloom, maturity;
    private FirebaseFirestore db;
    private FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_farm);

        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.setStatusBarColor(getResources().getColor(R.color.status_bar_color));

        user = FirebaseAuth.getInstance().getCurrentUser();
        db = FirebaseFirestore.getInstance();

        land = findViewById(R.id.tvLand);
        trees = findViewById(R.id.tvTrees);
        bloom = findViewById(R.id.tvBloom);
        maturity = findViewById(R.id.tvMaturity);

        upDel = findViewById(R.id.upDel);
        btnAdd = findViewById(R.id.btnAdd);
        update = findViewById(R.id.update);
        delete = findViewById(R.id.delete);

        logout = findViewById(R.id.lougout);
        logout.setOnClickListener(v -> {
            Dialog logoutDialog = new Dialog(Farm.this);
            logoutDialog.setContentView(R.layout.logout);
            logoutDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnLogout = logoutDialog.findViewById(R.id.btnLogout);
            Button btnCancelLogout = logoutDialog.findViewById(R.id.btnCancelLogout);

            btnCancelLogout.setOnClickListener(view -> logoutDialog.dismiss());

            btnLogout.setOnClickListener(view -> {
                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(Farm.this, Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                logoutDialog.dismiss();
            });

            logoutDialog.show();
        });


        back = findViewById(R.id.back);
        back.setOnClickListener(v -> {
            Intent intent = new Intent(Farm.this, MainActivity.class);
            startActivity(intent);
        });

        if (user != null) {
            String uid = user.getUid();

            db.collection("farm").document(uid)
                    .get()
                    .addOnSuccessListener(document -> {
                        if (document.exists()) {
                            // Data exists — show Update/Delete
                            upDel.setVisibility(LinearLayout.VISIBLE);
                            btnAdd.setVisibility(Button.GONE);

                            land.setText(document.getString("landArea"));
                            trees.setText(document.getString("totalTrees"));
                            bloom.setText(document.getString("firstBloom"));
                            maturity.setText(document.getString("maturity"));
                        } else {
                            // No data — show Add button
                            upDel.setVisibility(LinearLayout.GONE);
                            btnAdd.setVisibility(Button.VISIBLE);

                            land.setText("No Data");
                            trees.setText("No Data");
                            bloom.setText("No Data");
                            maturity.setText("No Data");
                        }
                    })
                    .addOnFailureListener(e -> {
                        land.setText("No Data");
                        trees.setText("No Data");
                        bloom.setText("No Data");
                        maturity.setText("No Data");

                        btnAdd.setVisibility(Button.VISIBLE);
                        upDel.setVisibility(LinearLayout.GONE);
                    });
        } else {
            btnAdd.setVisibility(Button.GONE);
            upDel.setVisibility(LinearLayout.GONE);
        }

        dialog = new Dialog(Farm.this);


        //add--------------------------------------------------------
        btnAdd.setOnClickListener(v -> {
            dialog.setContentView(R.layout.add);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            btnSave = dialog.findViewById(R.id.btnSave);
            etArea = dialog.findViewById(R.id.etArea);
            etTotalTrees = dialog.findViewById(R.id.etTotalTrees);
            etFirstBloom = dialog.findViewById(R.id.etFirstBloom);
            etMaturity = dialog.findViewById(R.id.etMaturity);

            etFirstBloom.setInputType(InputType.TYPE_NULL); // disable keyboard popup
            etFirstBloom.setOnClickListener(v1 -> {
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(Farm.this,
                        (view, year1, month1, dayOfMonth) -> {
                            String selectedDate = (month1 + 1) + "/" + dayOfMonth + "/" + year1;
                            etFirstBloom.setText(selectedDate);
                        }, year, month, day);

                datePickerDialog.show();
            });

            Button btnDismiss = dialog.findViewById(R.id.btnDismiss);
            btnDismiss.setOnClickListener(view -> dialog.dismiss());

            btnSave.setOnClickListener(v2 -> {
                String area = etArea.getText().toString().trim();
                String totalTrees = etTotalTrees.getText().toString().trim();
                String firstBloom = etFirstBloom.getText().toString().trim();
                String maturityStr = etMaturity.getText().toString().trim();

                if (area.isEmpty() || totalTrees.isEmpty() || firstBloom.isEmpty() || maturityStr.isEmpty()) {
                    Toast.makeText(Farm.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

                Map<String, Object> farmData = new HashMap<>();
                farmData.put("landArea", area);
                farmData.put("totalTrees", totalTrees);
                farmData.put("firstBloom", firstBloom);
                farmData.put("maturity", maturityStr);

                FirebaseFirestore.getInstance().collection("farm")
                        .document(uid)
                        .set(farmData)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(Farm.this, "Farm data saved successfully", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();

                            // Refresh UI after saving
                            land.setText(area);
                            trees.setText(totalTrees);
                            bloom.setText(firstBloom);
                            maturity.setText(maturityStr);

                            upDel.setVisibility(LinearLayout.VISIBLE);
                            btnAdd.setVisibility(Button.GONE);
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(Farm.this, "Failed to save data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
            });

            dialog.show();
        });



        //update--------------------------------
        update.setOnClickListener(v -> {
            Dialog updateDialog = new Dialog(this);
            updateDialog.setContentView(R.layout.update);  // Your update dialog layout
            updateDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            EditText etAreaUpdate = updateDialog.findViewById(R.id.etArea);
            EditText etTotalTreesUpdate = updateDialog.findViewById(R.id.etTotalTrees);
            EditText etFirstBloomUpdate = updateDialog.findViewById(R.id.etFirstBloom);
            EditText etMaturityUpdate = updateDialog.findViewById(R.id.etMaturity);

            Button btnUpdate = updateDialog.findViewById(R.id.btnUpdate);
            Button btnCancelUpdate = updateDialog.findViewById(R.id.btnCancelUpdate);

            etAreaUpdate.setText(land.getText().toString());
            etTotalTreesUpdate.setText(trees.getText().toString());
            etFirstBloomUpdate.setText(bloom.getText().toString());
            etMaturityUpdate.setText(maturity.getText().toString());

            etFirstBloomUpdate.setInputType(InputType.TYPE_NULL);
            etFirstBloomUpdate.setOnClickListener(view -> {
                final Calendar calendar = Calendar.getInstance();
                int year = calendar.get(Calendar.YEAR);
                int month = calendar.get(Calendar.MONTH);
                int day = calendar.get(Calendar.DAY_OF_MONTH);

                DatePickerDialog datePickerDialog = new DatePickerDialog(this, (datePicker, y, m, d) -> {
                    String selectedDate = (m + 1) + "/" + d + "/" + y;
                    etFirstBloomUpdate.setText(selectedDate);
                }, year, month, day);

                datePickerDialog.show();
            });

            btnCancelUpdate.setOnClickListener(view -> updateDialog.dismiss());

            btnUpdate.setOnClickListener(view -> {
                String area = etAreaUpdate.getText().toString().trim();
                String totalTrees = etTotalTreesUpdate.getText().toString().trim();
                String firstBloom = etFirstBloomUpdate.getText().toString().trim();
                String maturityText = etMaturityUpdate.getText().toString().trim();

                if (area.isEmpty() || totalTrees.isEmpty() || firstBloom.isEmpty() || maturityText.isEmpty()) {
                    Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (user != null) {
                    String uid = user.getUid();

                    Map<String, Object> farmData = new HashMap<>();
                    farmData.put("landArea", area);
                    farmData.put("totalTrees", totalTrees);
                    farmData.put("firstBloom", firstBloom);
                    farmData.put("maturity", maturityText);

                    db.collection("farm").document(uid)
                            .update(farmData)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Farm data updated successfully", Toast.LENGTH_SHORT).show();

                                // Update UI
                                land.setText(area);
                                trees.setText(totalTrees);
                                bloom.setText(firstBloom);
                                maturity.setText(maturityText);

                                updateDialog.dismiss();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Failed to update data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                }
            });

            updateDialog.show();
        });




        //delete---------------------------------
        delete.setOnClickListener(v -> {
            Dialog deleteDialog = new Dialog(this);
            deleteDialog.setContentView(R.layout.delete);
            deleteDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

            Button btnCancel = deleteDialog.findViewById(R.id.btnCancel);
            Button btnDelete = deleteDialog.findViewById(R.id.btnDelete);

            btnCancel.setOnClickListener(view -> deleteDialog.dismiss());

            btnDelete.setOnClickListener(view -> {
                if (user != null) {
                    String uid = user.getUid();
                    db.collection("farm").document(uid)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(Farm.this, "Farm data deleted successfully", Toast.LENGTH_SHORT).show();

                                // Update UI after deletion
                                land.setText("No Data");
                                trees.setText("No Data");
                                bloom.setText("No Data");
                                maturity.setText("No Data");

                                btnAdd.setVisibility(View.VISIBLE);
                                upDel.setVisibility(View.GONE);

                                deleteDialog.dismiss();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(Farm.this, "Failed to delete data: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                }
            });

            deleteDialog.show();
        });


    }

}
