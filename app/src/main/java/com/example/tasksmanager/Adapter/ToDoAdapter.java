package com.example.tasksmanager.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasksmanager.Model.ToDo;
import com.example.tasksmanager.R;

import java.util.List;

public class ToDoAdapter extends RecyclerView.Adapter<ToDoAdapter.ViewHolder> {

    private Context context; // used for inflating and dialogs
    private List<ToDo> tasks; // backing list, may be direct ref from activity
    private OnTaskChangeListener changeListener; // callback to activity

    public ToDoAdapter(Context context, List<ToDo> tasks) {
        this.context = context;
        this.tasks = tasks; 
    }

    public void setOnTaskChangeListener(OnTaskChangeListener listener) {
        this.changeListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_manager, parent, false);
        return new ViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ToDo todo = tasks.get(position);
        holder.checkBox.setText(todo.getTask());
        holder.checkBox.setChecked(todo.getStatus() == 1); // 1 = done

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            todo.setStatus(isChecked ? 1 : 0);
            notifyItemChanged(position);
            if (changeListener != null) changeListener.onTasksChanged(tasks); // let activity know
        });

        holder.deleteButton.setOnClickListener(v -> {
            tasks.remove(position); // remove item itself
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, tasks.size());
            if (changeListener != null) changeListener.onTasksChanged(tasks); // update
        });

        holder.editButton.setOnClickListener(v -> {
            // show simple dialog to edit text
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Edit Task");
            final EditText input = new EditText(context);
            input.setText(todo.getTask());
            builder.setView(input);
            builder.setPositiveButton("Save", (dialog, which) -> {
                // User input for task text is trimmed and checked for emptiness before adding to the list. 
                // This avoids storing blank tasks and reduced potential misuse of the input field.
                String newText = input.getText().toString().trim();
                if (!newText.isEmpty()) {
                    todo.setTask(newText);
                    notifyItemChanged(position);
                    if (changeListener != null) changeListener.onTasksChanged(tasks);
                }
            });
            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public interface OnTaskChangeListener {
        void onTasksChanged(List<ToDo> updatedTasks);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageButton deleteButton;
        ImageButton editButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.todoCheckBox);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }
}

