package com.example.medicard;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EmergencyCardActivity extends AppCompatActivity {

    TextView tvName, tvBloodGroup, tvAllergy, tvEmergencyContact;
    Button btnCall, btnTips, btnHistory;

    String emergencyNumber = "N/A";

    // Content Provider URI
    private static final Uri PROFILE_URI =
            Uri.parse("content://com.example.medicard.provider/profile");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_card);

        // Linking views
        tvName = findViewById(R.id.tvName);
        tvBloodGroup = findViewById(R.id.tvBloodGroup);
        tvAllergy = findViewById(R.id.tvAllergy);
        tvEmergencyContact = findViewById(R.id.tvEmergencyContact);

        btnCall = findViewById(R.id.btnCall);
        btnTips = findViewById(R.id.btnTips);
        btnHistory = findViewById(R.id.btnHistory);

        // 🔹 FETCH DATA USING CONTENT PROVIDER
        Cursor cursor = getContentResolver().query(
                PROFILE_URI,
                null,
                null,
                null,
                null
        );

        if (cursor != null && cursor.moveToLast()) {

            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String blood = cursor.getString(cursor.getColumnIndexOrThrow("blood"));
            String allergy = cursor.getString(cursor.getColumnIndexOrThrow("allergy"));
            emergencyNumber = cursor.getString(cursor.getColumnIndexOrThrow("contact"));

            tvName.setText("Name: " + name);
            tvBloodGroup.setText("Blood Group: " + blood);
            tvAllergy.setText("Allergies: " + allergy);
            tvEmergencyContact.setText("Emergency Contact: " + emergencyNumber);

            cursor.close();

        } else {
            tvName.setText("No medical data found");
            tvBloodGroup.setText("");
            tvAllergy.setText("");
            tvEmergencyContact.setText("");
        }

        // 🔹 Emergency Call Button
        btnCall.setOnClickListener(view -> {

            if (emergencyNumber == null || emergencyNumber.equals("N/A") || emergencyNumber.isEmpty())
                return;

            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + emergencyNumber));
            startActivity(dialIntent);
        });

        // 🔹 Emergency Tips Screen
        btnTips.setOnClickListener(view -> {
            Intent tipsIntent =
                    new Intent(EmergencyCardActivity.this, EmergencyTipsActivity.class);
            startActivity(tipsIntent);
        });

        // 🔹 VIEW ALL SAVED CARDS (NEW FEATURE)
        btnHistory.setOnClickListener(view -> {
            Intent historyIntent =
                    new Intent(EmergencyCardActivity.this, HistoryActivity.class);
            startActivity(historyIntent);
        });
    }
}
