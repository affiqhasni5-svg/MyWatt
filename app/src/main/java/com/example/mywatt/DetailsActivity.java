package com.example.mywatt;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class DetailsActivity extends AppCompatActivity {

    private TextView tvHeaderMonth, tvHeaderCost;
    private TextView tvDetailMonth, tvDetailUnits;
    private TextView tvDetailTotal, tvDetailRebate;
    private TextView tvDetailFinal;

    private DatabaseHelper databaseHelper;

    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_details);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.detailsRoot),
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

        tvHeaderMonth = findViewById(R.id.tvHeaderMonth);
        tvHeaderCost = findViewById(R.id.tvHeaderCost);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        ImageButton btnBack = findViewById(R.id.btnBack);

        Button btnEdit = findViewById(R.id.btnEdit);
        Button btnDelete = findViewById(R.id.btnDelete);

        btnBack.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailsActivity.this,
                    EditActivity.class
            );

            intent.putExtra("bill_id", billId);

            startActivity(intent);
        });

        btnDelete.setOnClickListener(v ->
                confirmDelete());

        if (billId == -1) {

            Toast.makeText(
                    this,
                    "Invalid bill record.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1 && !isFinishing()) {
            loadBillDetails();
        }
    }

    private void loadBillDetails() {

        try (Cursor cursor =
                     databaseHelper.getBillById(billId)) {

            if (cursor.moveToFirst()) {

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                int units = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_UNITS));

                int rebate = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_REBATE));

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_TOTAL));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                tvHeaderMonth.setText(month);
                tvHeaderCost.setText(formatMoney(finalCost));

                tvDetailMonth.setText(month);
                tvDetailUnits.setText(units + " kWh");
                tvDetailTotal.setText(formatMoney(total));
                tvDetailRebate.setText(rebate + "%");
                tvDetailFinal.setText(formatMoney(finalCost));

            } else {

                Toast.makeText(
                        this,
                        "Bill record not found.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
            }
        }
    }

    private String formatMoney(double amount) {

        return String.format(
                Locale.US,
                "RM %.2f",
                amount
        );
    }

    private void confirmDelete() {

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage(
                        "Are you sure you want to delete this bill? "
                                + "This action cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton(
                        "Delete",
                        (d, which) -> deleteBill())
                .create();

        dialog.show();

        dialog.getButton(
                        AlertDialog.BUTTON_POSITIVE)
                .setTextColor(
                        getColor(R.color.error_red));

        dialog.getButton(
                        AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(
                        getColor(R.color.black));
    }

    private void deleteBill() {

        boolean deleted =
                databaseHelper.deleteBill(billId);

        if (deleted) {

            Toast.makeText(
                    this,
                    "Bill deleted successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to delete bill.",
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
