package com.example.individualassignment;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailMonth, tvDetailTotal, tvDetailFinal;
    private EditText etDetailUnits;
    private Spinner spinnerDetailRebate;
    private Button btnUpdate, btnDelete;

    private DatabaseHelper dbHelper;
    private int recordId;
    private String recordMonth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DatabaseHelper(this);

        // Link XML interface assets
        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        spinnerDetailRebate = findViewById(R.id.spinnerDetailRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        // Configure Option Dropdown array mapping for values matching original structure
        String[] rebates = {"0%", "1%", "2%", "3%", "4%", "5%"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, rebates);
        spinnerDetailRebate.setAdapter(adapter);

        // Fetch passed parameter objects inside matching bundle buckets
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            recordId = extras.getInt("RECORD_ID");
            recordMonth = extras.getString("MONTH");
            double units = extras.getDouble("UNITS");
            double totalCharges = extras.getDouble("TOTAL_CHARGES");
            double rebate = extras.getDouble("REBATE");
            double finalCost = extras.getDouble("FINAL_COST");

            // Populate form structures dynamically with loaded record elements
            tvDetailMonth.setText(recordMonth);
            etDetailUnits.setText(String.valueOf(units));
            tvDetailTotal.setText(String.format(Locale.getDefault(), "RM %.2f", totalCharges));
            tvDetailFinal.setText(String.format(Locale.getDefault(), "RM %.2f", finalCost));

            // Set the spinner to show the correct saved rebate option automatically
            int spinnerPosition = adapter.getPosition((int) rebate + "%");
            if (spinnerPosition >= 0) {
                spinnerDetailRebate.setSelection(spinnerPosition);
            }
        }

        // Trigger execution to save changes
        btnUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRecordUpdate();
            }
        });

        // Trigger execution to erase calculations completely from memory banks
        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRecordDeletion();
            }
        });
    }

    private void performRecordUpdate() {
        String unitsStr = etDetailUnits.getText().toString().trim();

        // Enforce the assignment validations rules
        if (unitsStr.isEmpty()) {
            etDetailUnits.setError("Please supply valid kWh consumption metrics.");
            etDetailUnits.requestFocus();
            return;
        }

        double updatedUnits = Double.parseDouble(unitsStr);
        if (updatedUnits < 1 || updatedUnits > 1000) {
            etDetailUnits.setError("Units must explicitly measure between 1 and 1000 kWh.");
            etDetailUnits.requestFocus();
            return;
        }

        String rebateText = spinnerDetailRebate.getSelectedItem().toString().replace("%", "");
        double updatedRebatePercent = Double.parseDouble(rebateText);

        // Re-execute calculations based on assignment tariff bracket requirements
        double remainingUnits = updatedUnits;
        double totalChargesSen = 0.0;

        if (remainingUnits > 200) {
            totalChargesSen += 200 * 21.8;
            remainingUnits -= 200;
        } else {
            totalChargesSen += remainingUnits * 21.8;
            remainingUnits = 0;
        }

        if (remainingUnits > 100) {
            totalChargesSen += 100 * 33.4;
            remainingUnits -= 100;
        } else {
            totalChargesSen += remainingUnits * 33.4;
            remainingUnits = 0;
        }

        if (remainingUnits > 300) {
            totalChargesSen += 300 * 51.6;
            remainingUnits -= 300;
        } else {
            totalChargesSen += remainingUnits * 51.6;
            remainingUnits = 0;
        }

        if (remainingUnits > 0) {
            totalChargesSen += remainingUnits * 54.6;
        }

        double updatedTotalCharges = totalChargesSen / 100.0;
        double rebateValue = updatedTotalCharges * (updatedRebatePercent / 100.0);
        double updatedFinalCost = updatedTotalCharges - rebateValue;

        // Push values to local storage table
        int rowsAffected = dbHelper.updateBill(recordId, recordMonth, updatedUnits, updatedTotalCharges, updatedRebatePercent, updatedFinalCost);

        if (rowsAffected > 0) {
            Toast.makeText(this, "Record successfully adjusted inside system logs.", Toast.LENGTH_SHORT).show();
            finish(); // Close activity and smoothly shift view perspective backwards to refreshed history stream
        } else {
            Toast.makeText(this, "Update action failed to execute correctly.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performRecordDeletion() {
        int rowsDeleted = dbHelper.deleteBill(recordId);

        if (rowsDeleted > 0) {
            Toast.makeText(this, "Estimation log dropped successfully.", Toast.LENGTH_SHORT).show();
            finish(); // Close activity and return seamlessly back onto updated history list
        } else {
            Toast.makeText(this, "Erase command tracking logic failed.", Toast.LENGTH_SHORT).show();
        }
    }
}