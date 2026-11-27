package com.esoft.healthtracker;

import android.database.Cursor;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {
    private SearchView searchView;
    private DatabaseHelper databaseHelper;
    private HealthLogAdapter adapter;
    private List<HealthLogModel> logList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        RecyclerView recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        searchView = findViewById(R.id.searchView);
        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));

        databaseHelper = new DatabaseHelper(this);
        logList = new ArrayList<>();

        adapter = new HealthLogAdapter(this, logList);
        recyclerViewHistory.setAdapter(adapter);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadHistoryData(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadHistoryData(newText);
                return false;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        String query = searchView != null ? searchView.getQuery().toString() : "";
        loadHistoryData(query);
    }

    private void loadHistoryData(String dateQuery) {
        logList.clear();
        Cursor cursor = databaseHelper.getLogByDate(dateQuery);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int dateIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_DATE);
                    int stepsIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_STEPS);
                    int calIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_CALORIES);
                    int waterIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_WATER);
                    int weightIdx = cursor.getColumnIndex(DatabaseHelper.COLUMN_WEIGHT);

                    do {
                        logList.add(new HealthLogModel(
                                cursor.getString(dateIdx),
                                cursor.getInt(stepsIdx),
                                cursor.getInt(calIdx),
                                cursor.getInt(waterIdx),
                                cursor.getDouble(weightIdx)
                        ));
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
        if (adapter != null) adapter.notifyDataSetChanged();
    }
}
