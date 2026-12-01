package com.example.mywatt;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;

    private TextView tvRebate;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;

    private Button btnSave;
    private Button btnHistory;
    private Button btnAbout;

    private DatabaseHelper databaseHelper;

    private String selectedMonth;
    private int units = 0;
    private int rebate = 0;
    private double totalCharges = 0.0;
    private double finalCost = 0.0;
    private boolean calculated = false;

    private final String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });

        databaseHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);

        tvRebate = findViewById(R.id.tvRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        Button btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        setupMonthSpinner();
        setupInputListeners();

        btnCalculate.setOnClickListener(v -> calculateBill());

        btnSave.setOnClickListener(v -> saveBillRecord());

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void setupMonthSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);
    }

    private void setupInputListeners() {
        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebate = progress;
                tvRebate.setText(String.format(Locale.US, "%d%%", progress));
                if (fromUser && calculated) {
                    calculateBill();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        etUnits.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                invalidateCalculation();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void calculateBill() {
        String input = etUnits.getText().toString().trim();

        if (input.isEmpty()) {
            etUnits.setError("Please enter electricity usage");
            etUnits.requestFocus();
            return;
        }

        try {
            units = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Usage must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        etUnits.setError(null);

        selectedMonth = spinnerMonth.getSelectedItem().toString();
        rebate = seekBarRebate.getProgress();

        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218) + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((units - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((units - 600) * 0.546);
        }

        finalCost = totalCharges - (totalCharges * rebate / 100.0);

        displayResults();

        calculated = true;
        btnSave.setEnabled(true);

        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void displayResults() {
        tvTotalCharges.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        totalCharges
                ));

        tvFinalCost.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        finalCost
                ));
    }

    private void invalidateCalculation() {
        calculated = false;
        btnSave.setEnabled(false);
    }

    private void saveBillRecord() {
        if (!calculated) {
            Toast.makeText(
                    this,
                    "Please calculate the bill first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean inserted = databaseHelper.insertBill(
                selectedMonth,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (inserted) {
            Toast.makeText(
                    this,
                    "Bill record saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            etUnits.setText("");
            seekBarRebate.setProgress(0);
            tvTotalCharges.setText("RM 0.00");
            tvFinalCost.setText("RM 0.00");
            calculated = false;
            btnSave.setEnabled(false);
        } else {
            Toast.makeText(
                    this,
                    "Failed to save bill record.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
