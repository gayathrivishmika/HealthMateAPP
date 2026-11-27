package com.esoft.healthtracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class HealthLogAdapter extends RecyclerView.Adapter<HealthLogAdapter.LogViewHolder> {
    private final List<HealthLogModel> logList;
    private final Context context;
    private final DatabaseHelper databaseHelper;

    public HealthLogAdapter(Context context, List<HealthLogModel> logList) {
        this.context = context;
        this.logList = logList;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_health_log, parent, false);
        return new LogViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        HealthLogModel log = logList.get(position);
        holder.tvItemDate.setText(String.format("📅 %s", log.getDate()));
        holder.tvItemSteps.setText(String.format(Locale.getDefault(), "👣 %d", log.getSteps()));
        holder.tvItemCalories.setText(String.format(Locale.getDefault(), "🔥 %d", log.getCalories()));
        holder.tvItemWater.setText(String.format(Locale.getDefault(), "💧 %dml", log.getWater()));
        holder.tvItemWeight.setText(String.format(Locale.getDefault(), "⚖️ %.1fkg", log.getWeight()));

        if (holder.btnEdit != null) {
            holder.btnEdit.setOnClickListener(v -> {
                Intent intent = new Intent(context, AddDataActivity.class);
                intent.putExtra("DATE", log.getDate());
                intent.putExtra("STEPS", log.getSteps());
                intent.putExtra("CALORIES", log.getCalories());
                intent.putExtra("WATER", log.getWater());
                intent.putExtra("WEIGHT", log.getWeight());
                context.startActivity(intent);
            });
        }

        // Confirmation message for delete button
        if (holder.btnDelete != null) {
            holder.btnDelete.setOnClickListener(v -> new AlertDialog.Builder(context)
                    .setTitle("Delete Record")
                    .setMessage("Are you sure you want to delete this record?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        databaseHelper.deleteLog(log.getDate());
                        int currentPos = holder.getBindingAdapterPosition();
                        if (currentPos != RecyclerView.NO_POSITION && currentPos < logList.size()) {
                            logList.remove(currentPos);
                            notifyItemRemoved(currentPos);
                            notifyItemRangeChanged(currentPos, logList.size());
                        }
                        Toast.makeText(context, "Record deleted successfully", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                    .show());
        }
    }

    @Override
    public int getItemCount() {
        return logList != null ? logList.size() : 0;
    }

    public static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvItemDate, tvItemSteps, tvItemCalories, tvItemWater, tvItemWeight;
        Button btnEdit, btnDelete;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvItemDate = itemView.findViewById(R.id.tvItemDate);
            tvItemSteps = itemView.findViewById(R.id.tvItemSteps);
            tvItemCalories = itemView.findViewById(R.id.tvItemCalories);
            tvItemWater = itemView.findViewById(R.id.tvItemWater);
            tvItemWeight = itemView.findViewById(R.id.tvItemWeight);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
