package com.example.contactappp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class EditActivity extends AppCompatActivity {

    private EditText nameEditText, phoneEditText;
    private Button updateButton;
    private SQLiteDatabase db;
    private String originalName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);

        // Initialize views
        nameEditText = findViewById(R.id.nameEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        updateButton = findViewById(R.id.updateButton);

        // Initialize SQLite database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        // Get data passed from MainActivity
        Intent intent = getIntent();
        originalName = intent.getStringExtra("name");
        String phone = intent.getStringExtra("phone");

        // Populate EditTexts with existing data
        nameEditText.setText(originalName);
        phoneEditText.setText(phone);

        // Set onClick listener for the update button
        updateButton.setOnClickListener(v -> {
            String newName = nameEditText.getText().toString();
            String newPhone = phoneEditText.getText().toString();

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(EditActivity.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
            } else {
                updateContact(originalName, newName, newPhone);
                Toast.makeText(EditActivity.this, "Contact updated", Toast.LENGTH_SHORT).show();
                // Send updated data back to MainActivity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("updatedName", newName);
                resultIntent.putExtra("updatedPhone", newPhone);
                setResult(RESULT_OK, resultIntent);  // Set the result to OK
                finish();  // Close EditActivity
            }
        });
    }

    private void updateContact(String originalName, String newName, String newPhone) {
        ContentValues values = new ContentValues();
        values.put("name", newName);
        values.put("phone", newPhone);
        db.update("contacts", values, "name = ?", new String[]{originalName});
    }

    private static class DatabaseHelper extends android.database.sqlite.SQLiteOpenHelper {

        public DatabaseHelper(EditActivity context) {
            super(context, "contactsDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            String createTableQuery = "CREATE TABLE contacts (id INTEGER PRIMARY KEY, name TEXT, phone TEXT)";
            db.execSQL(createTableQuery);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS contacts");
            onCreate(db);
        }
    }
}
