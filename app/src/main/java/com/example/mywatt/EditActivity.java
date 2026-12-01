package com.example.mywatt;

import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Arrays;
import java.util.Locale;

public class EditActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;

    private TextView tvRebate, tvTotal, tvFinal;

    private Button btnUpdate;

    private DatabaseHelper databaseHelper;

    private int billId;
    private int units;
    private int rebate;

    private String selectedMonth;

    private double totalCharges;
    private double finalCost;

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
        setContentView(R.layout.activity_edit);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.editRoot),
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

        billId = getIntent().getIntExtra("bill_id", -1);

        spinnerMonth = findViewById(R.id.spinnerEditMonth);
        etUnits = findViewById(R.id.etEditUnits);
        seekBarRebate = findViewById(R.id.seekBarEditRebate);

        tvRebate = findViewById(R.id.tvEditRebate);
        tvTotal = findViewById(R.id.tvEditTotal);
        tvFinal = findViewById(R.id.tvEditFinal);

        btnUpdate = findViewById(R.id.btnUpdate);

        Button btnRecalculate =
                findViewById(R.id.btnRecalculate);

        Button btnCancel =
                findViewById(R.id.btnCancel);

        ImageButton btnBack =
                findViewById(R.id.btnBack);

        setupMonthSpinner();

        if (billId == -1) {

            Toast.makeText(
                    this,
                    "Invalid bill record.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        if (!loadExistingBill()) {
            return;
        }

        setupInputListeners();

        btnRecalculate.setOnClickListener(v ->
                calculateBill());

        btnUpdate.setOnClickListener(v ->
                updateBill());

        btnCancel.setOnClickListener(v -> finish());

        btnBack.setOnClickListener(v -> finish());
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

    private boolean loadExistingBill() {

        try (Cursor cursor =
                     databaseHelper.getBillById(billId)) {

            if (!cursor.moveToFirst()) {

                Toast.makeText(
                        this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return false;
            }

            selectedMonth = cursor.getString(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_MONTH));

            units = cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_UNITS));

            rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_REBATE));

            totalCharges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_TOTAL));

            finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow(
                            DatabaseHelper.COL_FINAL));

            int monthPosition =
                    Arrays.asList(months).indexOf(selectedMonth);

            if (monthPosition >= 0) {
                spinnerMonth.setSelection(monthPosition);
            }

            etUnits.setText(String.valueOf(units));

            seekBarRebate.setMax(5);
            seekBarRebate.setProgress(rebate);

            tvRebate.setText(rebate + "%");

            displayResults();

            btnUpdate.setEnabled(false);

            return true;
        }
    }

    private void setupInputListeners() {

        spinnerMonth.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        String newMonth = months[position];

                        if (!newMonth.equals(selectedMonth)) {
                            invalidateCalculation();
                        }
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                });

        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        tvRebate.setText(progress + "%");

                        if (fromUser) {
                            invalidateCalculation();
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                });

        etUnits.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                invalidateCalculation();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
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

            etUnits.setError(
                    "Usage must be between 1 and 1000 kWh");

            etUnits.requestFocus();
            return;
        }

        etUnits.setError(null);

        selectedMonth =
                spinnerMonth.getSelectedItem().toString();

        rebate = seekBarRebate.getProgress();

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        }

        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        displayResults();

        calculated = true;
        btnUpdate.setEnabled(true);

        Toast.makeText(
                this,
                "Bill recalculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void displayResults() {

        tvTotal.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        totalCharges
                ));

        tvFinal.setText(
                String.format(
                        Locale.US,
                        "RM %.2f",
                        finalCost
                ));
    }

    private void invalidateCalculation() {

        calculated = false;

        btnUpdate.setEnabled(false);

        tvTotal.setText("RM 0.00");
        tvFinal.setText("RM 0.00");
    }

    private void updateBill() {

        if (!calculated) {

            Toast.makeText(
                    this,
                    "Please recalculate the bill first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        boolean updated = databaseHelper.updateBill(
                billId,
                selectedMonth,
                units,
                rebate,
                totalCharges,
                finalCost
        );

        if (updated) {

            Toast.makeText(
                    this,
                    "Bill updated successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to update bill.",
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
