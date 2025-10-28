package com.example.contactappp;

import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MainActivity extends AppCompatActivity {

    FloatingActionButton keadd;
    private SQLiteDatabase db;
    private ListView contactsListView;
    private ArrayAdapter<String> adapter;


    @Override
    protected void onResume() {
        super.onResume();
        loadContacts(); // Reload contacts when the activity is resumed
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        // Inflate the menu; this adds items to the action bar if present
        getMenuInflater().inflate(R.menu.drawer_menu, menu);
        return true;
    }






    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setOverflowIcon(getDrawable(R.drawable.menu_more)); // Menggunakan vector asset


        // Initialize views
        contactsListView = findViewById(R.id.contactsListView);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        // Initialize SQLite database
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        // Load data and set ListView adapter
        loadContacts();

        keadd = findViewById(R.id.keadd);
        keadd.setOnClickListener(v -> {
            Intent o = new Intent(this, AddActivity.class);
            startActivity(o);
        });

        // ListView item click listener for actions (Call, Edit, Delete)
        contactsListView.setOnItemClickListener((parent, view, position, id) -> {
            String selectedContact = (String) parent.getItemAtPosition(position);
            String[] contactDetails = selectedContact.split(": ");
            String name = contactDetails[0];
            String phone = contactDetails[1];

            // Show options for call, edit or delete
            new android.app.AlertDialog.Builder(this)
                    .setTitle("Choose action")
                    .setItems(new String[]{"Call", "Edit", "Delete"}, (dialog, which) -> {
                        switch (which) {
                            case 0: // Call
                                // Implementing call functionality using ACTION_DIAL
                                Intent callIntent = new Intent(Intent.ACTION_DIAL);
                                callIntent.setData(Uri.parse("tel:" + phone));
                                startActivity(callIntent);
                                break;
                            case 1: // Edit
                                Intent editIntent = new Intent(this, EditActivity.class);
                                editIntent.putExtra("name", name);  // Pass the contact name
                                editIntent.putExtra("phone", phone); // Pass the contact phone
                                startActivityForResult(editIntent, 1); // Start EditActivity for result
                                break;
                            case 2: // Delete
                                deleteContact(name);
                                break;
                        }
                    })
                    .show();
        });
    }

    private void loadContacts() {
        Cursor cursor = db.rawQuery("SELECT * FROM contacts", null);
        String[] contacts = new String[cursor.getCount()];
        int i = 0;

        if (cursor.moveToFirst()) {
            do {
                @SuppressLint("Range") String name = cursor.getString(cursor.getColumnIndex("name"));
                @SuppressLint("Range") String phone = cursor.getString(cursor.getColumnIndex("phone"));
                contacts[i] = name + ": " + phone;
                i++;
            } while (cursor.moveToNext());
        }

        cursor.close();

        // Create a custom adapter
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, contacts) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                // Get the current contact info
                String contactInfo = getItem(position);
                String[] contactDetails = contactInfo.split(": ");
                String name = contactDetails[0];
                String phone = contactDetails[1];

                // Inflate the layout for each item
                if (convertView == null) {
                    LayoutInflater inflater = (LayoutInflater) getSystemService(LAYOUT_INFLATER_SERVICE);
                    convertView = inflater.inflate(R.layout.list_item_contact, parent, false);
                }

                // Set name and phone number
                TextView contactNameTextView = convertView.findViewById(R.id.contactName);
                contactNameTextView.setText(name);
                TextView contactPhoneTextView = convertView.findViewById(R.id.contactPhone);
                contactPhoneTextView.setText(phone);

                // Get the first letter of the name
                String firstLetter = String.valueOf(name.charAt(0)).toUpperCase();

                // Create a bitmap with the first letter
                ImageView contactImageView = convertView.findViewById(R.id.contactImage);
                Bitmap bitmap = createContactImage(firstLetter);
                contactImageView.setImageBitmap(bitmap);

                return convertView;
            }
        };

        // Set the adapter for the ListView
        contactsListView.setAdapter(adapter);
    }

    private Bitmap createContactImage(String letter) {
        int size = 100; // Ukuran ImageView
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // Buat warna acak
        int randomColor = getRandomColor();

        // Set warna latar belakang dan gambar huruf
        Paint paint = new Paint();
        paint.setColor(randomColor); // Set warna acak
        paint.setTextSize(40);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setAntiAlias(true);

        // Gambar lingkaran latar belakang
        canvas.drawCircle(size / 2, size / 2, size / 2, paint);

        // Set warna teks dan gambar huruf
        paint.setColor(Color.WHITE);
        canvas.drawText(letter, size / 2, size / 2 + 15, paint);

        return bitmap;
    }

    // Fungsi untuk menghasilkan warna acak
    private int getRandomColor() {
        // Generate angka acak untuk warna RGB
        int red = (int) (Math.random() * 256);
        int green = (int) (Math.random() * 256);
        int blue = (int) (Math.random() * 256);

        // Gabungkan komponen RGB untuk menghasilkan warna
        return Color.rgb(red, green, blue);
    }


    private void addContact(String name, String phone) {
        ContentValues values = new ContentValues();
        values.put("name", name);
        values.put("phone", phone);
        db.insert("contacts", null, values);

        loadContacts(); // Reload contacts after adding
    }

    private void deleteContact(String name) {
        db.delete("contacts", "name = ?", new String[]{name});
        loadContacts(); // Reload contacts after deletion
    }

    private void updateContactInDatabase(String newName, String newPhone) {
        ContentValues values = new ContentValues();
        values.put("name", newName);
        values.put("phone", newPhone);
        db.update("contacts", values, "name = ?", new String[]{newName});

        loadContacts(); // Reload contacts after update
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            String updatedName = data.getStringExtra("updatedName");
            String updatedPhone = data.getStringExtra("updatedPhone");

            // Update the contact in the database
            updateContactInDatabase(updatedName, updatedPhone);
        }
    }

    private static class DatabaseHelper extends android.database.sqlite.SQLiteOpenHelper {

        public DatabaseHelper(MainActivity context) {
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
