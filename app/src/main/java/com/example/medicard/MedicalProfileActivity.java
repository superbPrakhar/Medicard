package com.example.medicard;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

// 🔥 FIREBASE IMPORTS
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MedicalProfileActivity extends AppCompatActivity {

    EditText etName, etAllergy, etEmergencyContact;
    Spinner spBloodGroup;
    Button btnSave, btnDelete, btnCamera;
    ImageView imgProfile;

    DBHelper dbHelper;

    // 🔥 Firebase
    DatabaseReference databaseReference;

    String currentPhotoPath = "";
    static final int REQUEST_IMAGE_CAPTURE = 1;
    static final int REQUEST_CAMERA_PERMISSION = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medical_profile);

        etName = findViewById(R.id.etName);
        spBloodGroup = findViewById(R.id.spBloodGroup);
        etAllergy = findViewById(R.id.etAllergy);
        etEmergencyContact = findViewById(R.id.etEmergencyContact);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);
        btnCamera = findViewById(R.id.btnCamera);
        imgProfile = findViewById(R.id.imgProfile);

        dbHelper = new DBHelper(this);

        // 🔥 Firebase initialization
        databaseReference = FirebaseDatabase
                .getInstance()
                .getReference("profiles");

        // Spinner setup
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.blood_groups,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spBloodGroup.setAdapter(adapter);

        // Camera button
        btnCamera.setOnClickListener(v -> dispatchTakePictureIntent());

        // SAVE PROFILE
        btnSave.setOnClickListener(view -> {

            if (etName.getText().toString().isEmpty() ||
                    etEmergencyContact.getText().toString().isEmpty()) {

                Toast.makeText(this,
                        "Please enter required details",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String name = etName.getText().toString();
            String blood = spBloodGroup.getSelectedItem().toString();
            String allergy = etAllergy.getText().toString();
            String contact = etEmergencyContact.getText().toString();

            // 🔹 SQLite Save (OFFLINE)
            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("blood", blood);
            values.put("allergy", allergy);
            values.put("contact", contact);

            if (!currentPhotoPath.isEmpty()) {
                values.put("photo", currentPhotoPath);
            }

            db.insert("profile", null, values);
            db.close();

            // 🔥 Firebase Save (ONLINE)
            Map<String, Object> data = new HashMap<>();
            data.put("name", name);
            data.put("blood", blood);
            data.put("allergy", allergy);
            data.put("contact", contact);

            String id = databaseReference.push().getKey();
            databaseReference.child(id).setValue(data);

            // Success Dialog
            new AlertDialog.Builder(this)
                    .setTitle("Saved Successfully")
                    .setMessage("Medical profile stored (Offline + Online)")
                    .setPositiveButton("View Card", (dialog, which) -> {
                        startActivity(new Intent(
                                MedicalProfileActivity.this,
                                EmergencyCardActivity.class
                        ));
                    })
                    .show();
        });

        // DELETE
        btnDelete.setOnClickListener(view -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Records")
                    .setMessage("Are you sure you want to delete all data?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("profile", null, null);
                        db.close();

                        etName.setText("");
                        etAllergy.setText("");
                        etEmergencyContact.setText("");
                        spBloodGroup.setSelection(0);
                        imgProfile.setImageDrawable(null);
                        currentPhotoPath = "";

                        Toast.makeText(this,
                                "All records deleted",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    // CAMERA FUNCTION
    private void dispatchTakePictureIntent() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
            return;
        }

        Intent takePictureIntent =
                new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (takePictureIntent.resolveActivity(
                getPackageManager()) != null) {

            File photoFile;

            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                ex.printStackTrace();
                return;
            }

            Uri photoURI = FileProvider.getUriForFile(
                    this,
                    "com.example.medicard.fileprovider",
                    photoFile);

            takePictureIntent.putExtra(
                    MediaStore.EXTRA_OUTPUT,
                    photoURI);

            startActivityForResult(
                    takePictureIntent,
                    REQUEST_IMAGE_CAPTURE);
        }
    }

    private File createImageFile() throws IOException {

        String imageFileName =
                "JPEG_" + System.currentTimeMillis();

        File storageDir =
                getExternalFilesDir(
                        Environment.DIRECTORY_PICTURES);

        File image = File.createTempFile(
                imageFileName,
                ".jpg",
                storageDir
        );

        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults);

        if (requestCode == REQUEST_CAMERA_PERMISSION) {

            if (grantResults.length > 0 &&
                    grantResults[0] ==
                            PackageManager.PERMISSION_GRANTED) {

                dispatchTakePictureIntent();

            } else {
                Toast.makeText(this,
                        "Camera permission required",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(
                requestCode,
                resultCode,
                data);

        if (requestCode == REQUEST_IMAGE_CAPTURE &&
                resultCode == RESULT_OK) {

            imgProfile.setImageBitmap(
                    BitmapFactory.decodeFile(
                            currentPhotoPath));
        }
    }
}