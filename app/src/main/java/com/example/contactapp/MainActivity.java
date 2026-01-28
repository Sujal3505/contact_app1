package com.example.contactapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerContacts;
    SuperContactAdapter adapter;


    public static ArrayList<ContactModel> contactList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ContactApp", "MainActivity onCreate started");
        setContentView(R.layout.activity_main);
        Log.d("ContactApp", "MainActivity setContentView finished");


        loadContacts();

        MaterialToolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        recyclerContacts = findViewById(R.id.recyclerContacts);

        // Seed data if empty
        if (contactList.isEmpty()) {
            contactList.add(new ContactModel("Rahul Kumar", "9876543210"));
            contactList.add(new ContactModel("Priya Sharma", "9123456789"));
            contactList.add(new ContactModel("Amit Singh", "9988776655"));
            contactList.add(new ContactModel("Sneha Gupta", "8899776655"));
            contactList.add(new ContactModel("Vikram Malhotra", "7766554433"));
        }

        // Setup RecyclerView
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SuperContactAdapter(contactList, position -> {
            if (position >= 0 && position < contactList.size()) {
                contactList.remove(position);
                saveContacts();
                adapter.notifyDataSetChanged();
                Toast.makeText(MainActivity.this, "Contact Removed", Toast.LENGTH_SHORT).show();
            }
        });
        recyclerContacts.setAdapter(adapter);

        // Bottom Navigation Implementation (New Prominent Buttons)
        findViewById(R.id.btnNavHistory).setOnClickListener(v -> {
            startActivity(new Intent(this, CallHistoryActivity.class));
        });

        findViewById(R.id.btnNavAdd).setOnClickListener(v -> {
            startActivity(new Intent(this, AddContactActivity.class));
        });

        findViewById(R.id.btnNavSettings).setOnClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list and save changes when returning from AddContactActivity
        if (adapter != null) {
            adapter.notifyDataSetChanged();
            saveContacts();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.top_app_bar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        return super.onOptionsItemSelected(item);
    }

    private void saveContacts() {
        android.content.SharedPreferences prefs = getSharedPreferences("ContactPrefs", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(contactList);
        editor.putString("contacts", json);
        editor.apply();
        Log.d("ContactApp", "Contacts saved: " + contactList.size());
    }

    private void loadContacts() {
        android.content.SharedPreferences prefs = getSharedPreferences("ContactPrefs", MODE_PRIVATE);
        Gson gson = new Gson();
        String json = prefs.getString("contacts", null);
        Type type = new TypeToken<ArrayList<ContactModel>>() {
        }.getType();
        ArrayList<ContactModel> savedList = gson.fromJson(json, type);

        if (savedList != null) {
            contactList.clear();
            contactList.addAll(savedList);
            Log.d("ContactApp", "Contacts loaded: " + contactList.size());
        } else {

            if (contactList.isEmpty()) {
                contactList.add(new ContactModel("Rahul Kumar", "9876543210"));
                contactList.add(new ContactModel("Priya Sharma", "9123456789"));
                contactList.add(new ContactModel("Amit Singh", "9988776655"));
                saveContacts();
            }
        }
    }
}