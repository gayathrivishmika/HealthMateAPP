package com.esoft.healthtracker;

import android.os.Bundle;
import android.text.Editable;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddDataActivity extends AppCompatActivity {
    private TextInputEditText etSteps, etCalories, etWater, etWeight;
    private DatabaseHelper databaseHelper;
    private String selectedDate = "";
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_data);

        etSteps = findViewById(R.id.etSteps);
        etCalories = findViewById(R.id.etCalories);
        etWater = findViewById(R.id.etWater);
        etWeight = findViewById(R.id.etWeight);
        Button btnSaveData = findViewById(R.id.btnSaveData);
        databaseHelper = new DatabaseHelper(this);

        if (getIntent().hasExtra("DATE")) {
            isEditMode = true;
            selectedDate = getIntent().getStringExtra("DATE");
            etSteps.setText(String.valueOf(getIntent().getIntExtra("STEPS", 0)));
            etCalories.setText(String.valueOf(getIntent().getIntExtra("CALORIES", 0)));
            etWater.setText(String.valueOf(getIntent().getIntExtra("WATER", 0)));
            etWeight.setText(String.valueOf(getIntent().getDoubleExtra("WEIGHT", 0.0)));
            btnSaveData.setText("Update Record");
        } else {
            selectedDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            btnSaveData.setText("Save Record");
        }

        btnSaveData.setOnClickListener(v -> saveData());
    }

    private void saveData() {
        Editable stepsText = etSteps.getText();
        Editable caloriesText = etCalories.getText();
        Editable waterText = etWater.getText();
        Editable weightText = etWeight.getText();

        String stepsStr = stepsText != null ? stepsText.toString().trim() : "";
        String caloriesStr = caloriesText != null ? caloriesText.toString().trim() : "";
        String waterStr = waterText != null ? waterText.toString().trim() : "";
        String weightStr = weightText != null ? weightText.toString().trim() : "";

        // 1. Input Validation for Check Empty Fields
        if (stepsStr.isEmpty() || caloriesStr.isEmpty() || waterStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int steps = Integer.parseInt(stepsStr);
            int calories = Integer.parseInt(caloriesStr);
            int water = Integer.parseInt(waterStr);
            double weight = Double.parseDouble(weightStr);

            // 2. Input Validation
            if (steps < 0 || calories < 0 || water < 0 || weight <= 0) {
                Toast.makeText(this, "Please enter valid positive values", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = databaseHelper.saveOrUpdateLog(selectedDate, steps, calories, water, weight);
            if (success) {
                Toast.makeText(this, isEditMode ? "Record updated successfully!" : "Record saved successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save record. Try again.", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numerical values", Toast.LENGTH_SHORT).show();
        }
    }
}
