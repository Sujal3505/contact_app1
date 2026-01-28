package com.example.contactapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.provider.CallLog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class CallHistoryActivity extends AppCompatActivity {

    RecyclerView recyclerHistory;
    TextView txtEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_call_history);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        recyclerHistory = findViewById(R.id.recyclerCallHistory);
        txtEmpty = findViewById(R.id.txtEmpty);
        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_CALL_LOG) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[] { Manifest.permission.READ_CALL_LOG }, 100);
        } else {
            loadCallLog();
        }
    }

    private void loadCallLog() {
        ArrayList<CallLogModel> logs = new ArrayList<>();
        Cursor cursor = getContentResolver().query(CallLog.Calls.CONTENT_URI, null, null, null,
                CallLog.Calls.DATE + " DESC");

        if (cursor != null) {
            int numberIdx = cursor.getColumnIndex(CallLog.Calls.NUMBER);
            int typeIdx = cursor.getColumnIndex(CallLog.Calls.TYPE);
            int dateIdx = cursor.getColumnIndex(CallLog.Calls.DATE);
            int durationIdx = cursor.getColumnIndex(CallLog.Calls.DURATION);

            while (cursor.moveToNext()) {
                String number = cursor.getString(numberIdx);
                String type = cursor.getString(typeIdx);
                String date = cursor.getString(dateIdx);
                String duration = cursor.getString(durationIdx);

                logs.add(new CallLogModel(number, type, date, duration));
            }
            cursor.close();
        }

        if (logs.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerHistory.setAdapter(new CallLogAdapter(logs));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); // Call super
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            loadCallLog();
        } else {
            Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    // Inner Model
    static class CallLogModel {
        String number, type, date, duration;

        public CallLogModel(String number, String type, String date, String duration) {
            this.number = number;
            this.type = type;
            this.date = date;
            this.duration = duration;
        }
    }


    class CallLogAdapter extends RecyclerView.Adapter<CallLogAdapter.ViewHolder> {
        ArrayList<CallLogModel> list;
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        public CallLogAdapter(ArrayList<CallLogModel> list) {
            this.list = list;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView number, date, duration;
            ImageView icon;

            public ViewHolder(View v) {
                super(v);
                number = v.findViewById(R.id.txtNumber);
                date = v.findViewById(R.id.txtDate);
                duration = v.findViewById(R.id.txtDuration);
                icon = v.findViewById(R.id.imgType);
            }
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_call_log, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder h, int position) {
            CallLogModel model = list.get(position);
            h.number.setText(model.number);
            h.duration.setText(model.duration + "s");
            h.date.setText(sdf.format(new Date(Long.parseLong(model.date))));

            // Set icon/color query based on type (simplified)
            // Ideally check CallLog.Calls.INCOMING_TYPE etc.
        }

        @Override
        public int getItemCount() {
            return list.size();
        }
    }
}
