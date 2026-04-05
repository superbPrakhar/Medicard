package com.example.medicard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button btnStart;
    ImageView imgFounder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 🔹 Initialize Views
        btnStart = findViewById(R.id.btnStart);
        imgFounder = findViewById(R.id.imgFounder);

        // 🔹 Button Click → Open Medical Profile
        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MedicalProfileActivity.class
            );
            startActivity(intent);
        });
    }
}