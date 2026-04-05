package com.example.medicard;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "MediCardDB";
    public static final int DB_VERSION = 2;   // 🔥 Increased version

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL("CREATE TABLE profile (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "blood TEXT, " +
                "allergy TEXT, " +
                "contact TEXT, " +
                "photo TEXT" +          // 🔥 New column added
                ")");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Drop old table
        db.execSQL("DROP TABLE IF EXISTS profile");

        // Recreate table
        onCreate(db);
    }
}