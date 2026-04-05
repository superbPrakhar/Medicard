package com.example.medicard;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutAppActivity extends AppCompatActivity {

    RatingBar ratingBar;
    Button btnSubmitRating;
    ImageView imgHospital;

    SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about_app);

        ratingBar = findViewById(R.id.ratingBar);
        btnSubmitRating = findViewById(R.id.btnSubmitRating);
        imgHospital = findViewById(R.id.imgHospital);

        // 🔹 Load image from Content Provider
        Uri imageUri = Uri.parse("content://com.example.medicard.provider/hospital");
        imgHospital.setImageURI(imageUri);

        // 🔹 Load saved rating
        prefs = getSharedPreferences("AppRating", MODE_PRIVATE);
        float savedRating = prefs.getFloat("rating", 0);
        ratingBar.setRating(savedRating);

        // 🔹 Submit rating
        btnSubmitRating.setOnClickListener(v -> {

            float rating = ratingBar.getRating();

            if (rating == 0) {
                Toast.makeText(this, "Please select rating", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save rating permanently
            prefs.edit().putFloat("rating", rating).apply();

            Toast.makeText(this,
                    "Thank you for rating " + rating + " stars ⭐",
                    Toast.LENGTH_LONG).show();
        });
    }
}
