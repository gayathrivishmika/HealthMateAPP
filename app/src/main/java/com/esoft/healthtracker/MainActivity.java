package com.esoft.healthtracker;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvStepsValue, tvCaloriesValue, tvWaterValue, tvWeightValue;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize UI Views
        tvStepsValue = findViewById(R.id.tvStepsValue);
        tvCaloriesValue = findViewById(R.id.tvCaloriesValue);
        tvWaterValue = findViewById(R.id.tvWaterValue);
        tvWeightValue = findViewById(R.id.tvWeightValue);
        ExtendedFloatingActionButton fabAddData = findViewById(R.id.fabAddData);
        Button btnViewHistory = findViewById(R.id.btnViewHistory);

        // Initialize SQLite Database Helper
        databaseHelper = new DatabaseHelper(this);

        fabAddData.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddDataActivity.class);
            startActivity(intent);
        });

        // History button click listener
        btnViewHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTodayData();
    }

    private void loadTodayData() {
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Cursor cursor = databaseHelper.getLogByDate(currentDate);

        if (cursor != null && cursor.moveToFirst()) {
            int stepsIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_STEPS);
            int caloriesIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_CALORIES);
            int waterIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_WATER);
            int weightIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_WEIGHT);

            int steps = (stepsIndex != -1) ? cursor.getInt(stepsIndex) : 0;
            int calories = (caloriesIndex != -1) ? cursor.getInt(caloriesIndex) : 0;
            int water = (waterIndex != -1) ? cursor.getInt(waterIndex) : 0;
            double weight = (weightIndex != -1) ? cursor.getDouble(weightIndex) : 0.0;

            cursor.close();

            tvStepsValue.setText(String.valueOf(steps));
            if (tvCaloriesValue != null) {
                tvCaloriesValue.setText(String.format(Locale.getDefault(), "%d kcal", calories));
            }
            tvWaterValue.setText(String.format(Locale.getDefault(), "%d ml", water));
            tvWeightValue.setText(String.format(Locale.getDefault(), "%.1f kg", weight));
        } else {
            if (cursor != null) {
                cursor.close();
            }
            tvStepsValue.setText("0");
            if (tvCaloriesValue != null) {
                tvCaloriesValue.setText("0 kcal");
            }
            tvWaterValue.setText("0 ml");
            tvWeightValue.setText("0.0 kg");
        }
    }
}
