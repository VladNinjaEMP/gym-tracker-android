package com.example.gymtracker;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private ArrayList<WorkoutLog> logList;
    private Dal dal;

    public HistoryAdapter(ArrayList<WorkoutLog> logList, Dal dal) {
        this.logList = logList;
        this.dal = dal;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        WorkoutLog log = logList.get(position);

        holder.tvExerciseName.setText(log.getExerciseName());
        holder.tvDate.setText(log.getWorkoutDate());
        holder.tvDetails.setText(log.getSets() + " Sets  •  " + log.getReps() + " Reps  •  " + log.getWeight() + " kg");

        // לחיצה על שורה פותחת AlertDialog למחיקת האימון
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            new AlertDialog.Builder(context)
                    .setTitle("Delete Workout Log")
                    .setMessage("Remove " + log.getExerciseName() + " from " + log.getWorkoutDate() + "?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (dal.deleteWorkoutLog(log.getLogId())) {
                            int currentPos = holder.getAdapterPosition();
                            logList.remove(currentPos);
                            notifyItemRemoved(currentPos);
                            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvExerciseName, tvDate, tvDetails;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExerciseName = itemView.findViewById(R.id.tvHistoryExerciseName);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvDetails = itemView.findViewById(R.id.tvHistoryDetails);
        }
    }
}