package com.example.medicard;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.FileNotFoundException;

public class MedicalProvider extends ContentProvider {

    private DBHelper dbHelper;

    public static final String AUTHORITY = "com.example.medicard.provider";

    public static final Uri PROFILE_URI =
            Uri.parse("content://" + AUTHORITY + "/profile");

    public static final Uri IMAGE_URI =
            Uri.parse("content://" + AUTHORITY + "/founder");

    private static final int PROFILE = 1;
    private static final int FOUNDER_IMAGE = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "profile", PROFILE);
        uriMatcher.addURI(AUTHORITY, "founder", FOUNDER_IMAGE);
    }

    @Override
    public boolean onCreate() {
        dbHelper = new DBHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        if (uriMatcher.match(uri) == PROFILE) {
            return db.query("profile", null, null, null, null, null, null);
        }

        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert("profile", null, values);
        return Uri.withAppendedPath(PROFILE_URI, String.valueOf(id));
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.delete("profile", null, null);
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return db.update("profile", values, null, null);
    }

    @Override
    public String getType(Uri uri) {
        return "image/*";
    }

    // 🔥 IMAGE SHARING THROUGH CONTENT PROVIDER
    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode)
            throws FileNotFoundException {

        if (uriMatcher.match(uri) == FOUNDER_IMAGE) {

            try {
                File file = new File(getContext().getFilesDir(), "prakhar.jpg");

                if (!file.exists()) {

                    InputStream in =
                            getContext().getResources()
                                    .openRawResource(R.drawable.prakhar);

                    FileOutputStream out = new FileOutputStream(file);

                    byte[] buffer = new byte[1024];
                    int read;

                    while ((read = in.read(buffer)) != -1) {
                        out.write(buffer, 0, read);
                    }

                    in.close();
                    out.close();
                }

                return ParcelFileDescriptor.open(
                        file,
                        ParcelFileDescriptor.MODE_READ_ONLY);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        throw new FileNotFoundException("File not found");
    }
}