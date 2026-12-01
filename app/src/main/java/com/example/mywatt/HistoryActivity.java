package com.example.mywatt;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private TextView tvEmpty, tvRecordCount;

    private DatabaseHelper databaseHelper;

    private final ArrayList<HashMap<String, String>> billList =
            new ArrayList<>();

    private final ArrayList<Integer> billIds =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.historyRoot),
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

        listViewBills = findViewById(R.id.listViewBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvRecordCount = findViewById(R.id.tvRecordCount);

        ImageButton btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());

        listViewBills.setEmptyView(tvEmpty);

        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int billId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailsActivity.class
                    );

                    intent.putExtra("bill_id", billId);

                    startActivity(intent);
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        try (Cursor cursor =
                     databaseHelper.getAllBills()) {

            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_ID));

                String month = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_MONTH));

                double finalCost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow(
                                DatabaseHelper.COL_FINAL));

                HashMap<String, String> bill =
                        new HashMap<>();

                bill.put("month", month);

                bill.put("final_cost",
                        String.format(
                                Locale.US,
                                "RM %.2f",
                                finalCost));

                billList.add(bill);
                billIds.add(id);
            }
        }

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        for (int i = 0; i < billList.size(); i++) {

            for (int j = i + 1;
                 j < billList.size(); j++) {

                int first = Arrays.asList(months)
                        .indexOf(
                                billList.get(i).get("month"));

                int second = Arrays.asList(months)
                        .indexOf(
                                billList.get(j).get("month"));

                if (first > second) {

                    Collections.swap(billList, i, j);
                    Collections.swap(billIds, i, j);
                }
            }
        }

        SimpleAdapter adapter = new SimpleAdapter(
                this,
                billList,
                R.layout.item_bill,
                new String[]{"month", "final_cost"},
                new int[]{
                        R.id.tvItemMonth,
                        R.id.tvItemCost
                }
        );

        listViewBills.setAdapter(adapter);

        int count = billList.size();

        tvRecordCount.setText(
                count + (count == 1
                        ? " saved record"
                        : " saved records")
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
