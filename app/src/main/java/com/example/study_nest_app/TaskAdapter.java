package com.example.study_nest_app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    List<Task> taskList;
    Context context;
    FirebaseFirestore db;

    public TaskAdapter(List<Task> taskList, Context context) {
        this.taskList = taskList;
        this.context = context;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvDateTime.setText(task.getDate() + " · " + task.getTime());
        holder.tvStatus.setText(task.getStatus());

        // Status bar color
        switch (task.getStatus()) {
            case "Pending":
                holder.statusBar.setBackgroundColor(0xFFEF9F27);
                break;
            case "In Progress":
                holder.statusBar.setBackgroundColor(0xFF1D9E75);
                break;
            case "Completed":
                holder.statusBar.setBackgroundColor(0xFF888780);
                break;
        }

        // Edit button — opens CreateTask with existing data
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, CreateTask.class);
            intent.putExtra("taskId", task.getTaskId());
            intent.putExtra("title", task.getTitle());
            intent.putExtra("description", task.getDescription());
            intent.putExtra("status", task.getStatus());
            intent.putExtra("date", task.getDate());
            intent.putExtra("time", task.getTime());
            intent.putExtra("alarm", task.isAlarm());
            context.startActivity(intent);
        });

        // Delete button — removes from Firestore and list
        holder.btnDelete.setOnClickListener(v -> {
            db.collection("tasks").document(task.getTaskId())
                    .delete()
                    .addOnSuccessListener(unused -> {
                        taskList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, taskList.size());
                        Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDateTime, tvStatus;
        View statusBar;
        Button btnEdit, btnDelete;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvTitle);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvStatus   = itemView.findViewById(R.id.tvStatus);
            statusBar  = itemView.findViewById(R.id.statusBar);
            btnEdit    = itemView.findViewById(R.id.btnEdit);
            btnDelete  = itemView.findViewById(R.id.btnDelete);
        }
    }
}