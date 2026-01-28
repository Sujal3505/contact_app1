package com.example.contactapp;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class AddContactActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_contact);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        EditText name = findViewById(R.id.edtName);
        EditText phone = findViewById(R.id.edtPhone);
        Button save = findViewById(R.id.bSave);

        int pos = getIntent().getIntExtra("position", -1);
        if (pos != -1) {
            save.setText("Update");
            name.setText(getIntent().getStringExtra("name"));
            phone.setText(getIntent().getStringExtra("phone"));
        }

        save.setOnClickListener(v -> {
            String nameInput = name.getText().toString().trim();
            String phoneInput = phone.getText().toString().trim();

            if (nameInput.isEmpty() || phoneInput.isEmpty()) {
                Toast.makeText(this, "Please enter name and phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            if (pos != -1) {
                MainActivity.contactList.set(pos, new ContactModel(nameInput, phoneInput));
                Toast.makeText(this, "Contact Updated", Toast.LENGTH_SHORT).show();
            } else {
                MainActivity.contactList.add(new ContactModel(nameInput, phoneInput));
                Toast.makeText(this, "Contact Saved", Toast.LENGTH_SHORT).show();
            }
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
