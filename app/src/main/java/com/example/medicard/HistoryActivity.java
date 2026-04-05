package com.example.medicard;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    LinearLayout container;

    private static final Uri PROFILE_URI =
            Uri.parse("content://com.example.medicard.provider/profile");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        container = findViewById(R.id.container);

        Cursor cursor = getContentResolver().query(PROFILE_URI,
                null,null,null,null);

        if(cursor != null && cursor.moveToFirst()){

            do {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String blood = cursor.getString(cursor.getColumnIndexOrThrow("blood"));
                String allergy = cursor.getString(cursor.getColumnIndexOrThrow("allergy"));
                String contact = cursor.getString(cursor.getColumnIndexOrThrow("contact"));

                TextView tv = new TextView(this);
                tv.setText(
                        "Name: " + name +
                                "\nBlood: " + blood +
                                "\nAllergy: " + allergy +
                                "\nContact: " + contact +
                                "\n---------------------"
                );
                tv.setTextSize(18f);
                tv.setPadding(0,0,0,40);

                container.addView(tv);

            } while(cursor.moveToNext());

            cursor.close();
        }
    }
}
