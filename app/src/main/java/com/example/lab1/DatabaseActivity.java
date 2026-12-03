package com.example.lab1;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class DatabaseActivity extends AppCompatActivity {

    private EditText editId, editName, editPhone;
    private Button btnAdd, btnView, btnUpdate, btnDelete;
    private TextView tvResults;
    private DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_database);

        db = new DatabaseHandler(this);

        editId = findViewById(R.id.edit_contact_id);
        editName = findViewById(R.id.edit_contact_name);
        editPhone = findViewById(R.id.edit_contact_phone);

        btnAdd = findViewById(R.id.btn_add_contact);
        btnView = findViewById(R.id.btn_view_contacts);
        btnUpdate = findViewById(R.id.btn_update_contact);
        btnDelete = findViewById(R.id.btn_delete_contact);
        tvResults = findViewById(R.id.tv_database_results);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = editName.getText().toString().trim();
                String phone = editPhone.getText().toString().trim();

                if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
                    Toast.makeText(DatabaseActivity.this, "Please enter both name and phone number", Toast.LENGTH_SHORT).show();
                    return;
                }

                db.addContact(new Contact(name, phone));
                Toast.makeText(DatabaseActivity.this, "Contact added successfully", Toast.LENGTH_SHORT).show();
                editName.setText("");
                editPhone.setText("");
                displayContacts();
            }
        });

        btnView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                displayContacts();
            }
        });

        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = editId.getText().toString().trim();
                String name = editName.getText().toString().trim();
                String phone = editPhone.getText().toString().trim();

                if (TextUtils.isEmpty(id) || TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
                    Toast.makeText(DatabaseActivity.this, "Please enter ID, name and phone to update", Toast.LENGTH_SHORT).show();
                    return;
                }

                int updated = db.updatedata(id, name, phone);
                if (updated > 0) {
                    Toast.makeText(DatabaseActivity.this, "Contact updated successfully", Toast.LENGTH_SHORT).show();
                    editId.setText("");
                    editName.setText("");
                    editPhone.setText("");
                    displayContacts();
                } else {
                    Toast.makeText(DatabaseActivity.this, "Failed to update. Check if ID exists", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String id = editId.getText().toString().trim();

                if (TextUtils.isEmpty(id)) {
                    Toast.makeText(DatabaseActivity.this, "Please enter ID to delete", Toast.LENGTH_SHORT).show();
                    return;
                }

                db.deletedata(id);
                Toast.makeText(DatabaseActivity.this, "Contact deleted", Toast.LENGTH_SHORT).show();
                editId.setText("");
                displayContacts();
            }
        });

        displayContacts();
    }

    private void displayContacts() {
        List<Contact> contacts = db.getAllContacts();
        if (contacts.isEmpty()) {
            tvResults.setText("No contacts in database.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Contact c : contacts) {
            sb.append("ID: ").append(c.getID())
                    .append("\nName: ").append(c.getName())
                    .append("\nPhone: ").append(c.getPhoneNumber())
                    .append("\n-------------------------\n");
        }
        tvResults.setText(sb.toString());
    }
}