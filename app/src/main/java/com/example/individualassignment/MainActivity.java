package com.example.individualassignment;

import android.annotation.SuppressLint;
import android.content.Intent;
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

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth, spinnerRebate;
    private EditText etUnits;
    private TextView tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewHistory, btnViewProfile;

    private DatabaseHelper dbHelper;
    private double calculatedTotalCharges = 0.0;
    private double calculatedFinalCost = 0.0;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        spinnerRebate = findViewById(R.id.spinnerRebate);
        etUnits = findViewById(R.id.etUnits);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnViewProfile = findViewById(R.id.btnViewProfile);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(monthAdapter);

        String[] rebates = {"0%", "1%", "2%", "3%", "4%", "5%"};
        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, rebates);
        spinnerRebate.setAdapter(rebateAdapter);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                processCalculation();
            }
        });

        btnViewHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });

        btnViewProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private void processCalculation() {
        String inputUnits = etUnits.getText().toString().trim();

        if (inputUnits.isEmpty()) {
            etUnits.setError("Please enter the number of kWh units consumed!");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(inputUnits);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid numeric value!");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be within the range of 1 to 1000 kWh!");
            etUnits.requestFocus();
            return;
        }

        String selectedMonth = "January";
        if (spinnerMonth.getSelectedItem() != null) {
            selectedMonth = spinnerMonth.getSelectedItem().toString();
        }

        double rebatePercent = spinnerRebate.getSelectedItemPosition();
        if (rebatePercent < 0) rebatePercent = 0.0;

        double remainingUnits = units;
        double totalChargesSen = 0.0;

        if (remainingUnits > 200) {
            totalChargesSen += 200 * 21.8;
            remainingUnits -= 200;
        } else {
            totalChargesSen += remainingUnits * 21.8;
            remainingUnits = 0;
        }

        if (remainingUnits > 0) {
            if (remainingUnits > 100) {
                totalChargesSen += 100 * 33.4;
                remainingUnits -= 100;
            } else {
                totalChargesSen += remainingUnits * 33.4;
                remainingUnits = 0;
            }
        }

        if (remainingUnits > 0) {
            if (remainingUnits > 300) {
                totalChargesSen += 300 * 51.6;
                remainingUnits -= 300;
            } else {
                totalChargesSen += remainingUnits * 51.6;
                remainingUnits = 0;
            }
        }

        if (remainingUnits > 0) {
            totalChargesSen += remainingUnits * 54.6;
        }

        calculatedTotalCharges = totalChargesSen / 100.0;
        double rebateValue = calculatedTotalCharges * (rebatePercent / 100.0);
        calculatedFinalCost = calculatedTotalCharges - rebateValue;

        tvTotalCharges.setText(String.format(Locale.getDefault(), "RM %.2f", calculatedTotalCharges));
        tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", calculatedFinalCost));

        if (dbHelper != null) {
            long resultId = dbHelper.insertBill(selectedMonth, units, calculatedTotalCharges, rebatePercent, calculatedFinalCost);
            if (resultId != -1) {
                Toast.makeText(this, "Calculation saved successfully for " + selectedMonth, Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Database error: Could not save the entry.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}