package com.example.individualassignment;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewHistory;
    private DatabaseHelper dbHelper;
    private ArrayList<BillRecord> recordList;
    private BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewHistory = findViewById(R.id.listViewHistory);
        dbHelper = new DatabaseHelper(this);
        recordList = new ArrayList<>();

        // Load current records from local SQLite data store
        loadDatabaseRecords();

        // Row item tap listener to pull forward details screen
        listViewHistory.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                BillRecord selectedRecord = recordList.get(position);

                // Pack full entry objects into Intent to display on next view architecture screen
                Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
                intent.putExtra("RECORD_ID", selectedRecord.getId());
                intent.putExtra("MONTH", selectedRecord.getMonth());
                intent.putExtra("UNITS", selectedRecord.getUnits());
                intent.putExtra("TOTAL_CHARGES", selectedRecord.getTotalCharges());
                intent.putExtra("REBATE", selectedRecord.getRebate());
                intent.putExtra("FINAL_COST", selectedRecord.getFinalCost());
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh the dataset automatically whenever user edits or drops values on other pages
        loadDatabaseRecords();
    }

    private void loadDatabaseRecords() {
        recordList.clear();
        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_MONTH));
                double units = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_UNITS));
                double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TOTAL_CHARGES));
                double rebate = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_REBATE));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FINAL_COST));

                recordList.add(new BillRecord(id, month, units, total, rebate, finalCost));
            } while (cursor.moveToNext());
            cursor.close();
        }

        adapter = new BillAdapter(this, recordList);
        listViewHistory.setAdapter(adapter);
    }

    // Local Object Model to pass individual rows securely
    private static class BillRecord {
        private final int id;
        private final String month;
        private final double units;
        private final double totalCharges;
        private final double rebate;
        private final double finalCost;

        public BillRecord(int id, String month, double units, double totalCharges, double rebate, double finalCost) {
            this.id = id;
            this.month = month;
            this.units = units;
            this.totalCharges = totalCharges;
            this.rebate = rebate;
            this.finalCost = finalCost;
        }

        public int getId() { return id; }
        public String getMonth() { return month; }
        public double getUnits() { return units; }
        public double getTotalCharges() { return totalCharges; }
        public double getRebate() { return rebate; }
        public double getFinalCost() { return finalCost; }
    }

    // Custom Adapter class to render Month and Final Cost inside row layouts
    private static class BillAdapter extends BaseAdapter {
        private final Context context;
        private final ArrayList<BillRecord> items;

        public BillAdapter(Context context, ArrayList<BillRecord> items) {
            this.context = context;
            this.items = items;
        }

        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return items.get(position).getId(); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.list_item_bill, parent, false);
            }

            TextView tvRowMonth = convertView.findViewById(R.id.tvRowMonth);
            TextView tvRowFinalCost = convertView.findViewById(R.id.tvRowFinalCost);

            BillRecord currentItem = items.get(position);

            // Mandatory requirement: Display ONLY Month and Final Cost inside rows
            tvRowMonth.setText(currentItem.getMonth());
            tvRowFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", currentItem.getFinalCost()));

            return convertView;
        }
    }
}