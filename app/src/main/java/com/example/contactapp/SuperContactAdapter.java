package com.example.contactapp;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SuperContactAdapter extends RecyclerView.Adapter<SuperContactAdapter.ViewHolder> {

    ArrayList<ContactModel> list;
    ContactActionListener listener;

    public SuperContactAdapter(ArrayList<ContactModel> list, ContactActionListener listener) {
        this.list = list;
        this.listener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, phone, initial;
        ImageView call, delete;
        View card;

        public ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.txtName);
            phone = v.findViewById(R.id.txtPhone);
            initial = v.findViewById(R.id.txtInitial);
            call = v.findViewById(R.id.imgCall);
            delete = v.findViewById(R.id.imgDelete);
            card = v.findViewById(R.id.cardContact);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int pos) {
        ContactModel model = list.get(pos);
        h.name.setText(model.getName());
        h.phone.setText(model.getPhone());

        // Set Initial
        if (model.getName() != null && !model.getName().isEmpty()) {
            h.initial.setText(model.getName().substring(0, 1).toUpperCase());
        } else {
            h.initial.setText("?");
        }

        // Call Action
        h.call.setOnClickListener(v -> {
            Context context = v.getContext();
            if (ContextCompat.checkSelfPermission(context,
                    Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                if (context instanceof Activity) {
                    ActivityCompat.requestPermissions((Activity) context,
                            new String[] { Manifest.permission.CALL_PHONE }, 1);
                }
            } else {
                Intent intent = new Intent(Intent.ACTION_CALL);
                intent.setData(Uri.parse("tel:" + model.getPhone()));
                context.startActivity(intent);
            }
        });

        // Edit Action
        h.card.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, AddContactActivity.class);
            intent.putExtra("position", pos);
            intent.putExtra("name", model.getName());
            intent.putExtra("phone", model.getPhone());
            context.startActivity(intent);
        });

        // Delete Action
        h.delete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
