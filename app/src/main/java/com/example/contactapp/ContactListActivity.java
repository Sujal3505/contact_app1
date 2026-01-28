package com.example.contactapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class ContactListActivity extends AppCompatActivity {

    RecyclerView recyclerContacts;
    ArrayList<ContactModel> list;
    SuperContactAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_list);


        recyclerContacts = findViewById(R.id.recyclerContacts);

        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));


        list = new ArrayList<>();
        list.add(new ContactModel("Rahul", "9876543210"));
        list.add(new ContactModel("Aman", "9123456789"));
        list.add(new ContactModel("Neha", "9988776655"));


        adapter = new SuperContactAdapter(list, null);
        recyclerContacts.setAdapter(adapter);
    }
}
