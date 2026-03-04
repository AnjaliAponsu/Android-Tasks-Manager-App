package com.example.tasksmanager;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tasksmanager.Adapter.ToDoAdapter;
import com.example.tasksmanager.Model.ToDo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String SHARED_PREF_TODO = "To_do_list"; // name for shared prefs
    private static final String KEY_TASKS = "Tasks"; // key inside prefs where json palced

    private RecyclerView tasksRecyclerView; // main list view
    private ToDoAdapter adapter; // adapter for the recyclerview
    private TextView emptyTextView; // shown when no tasks, maybe later change style
    private List<ToDo> tasks = new ArrayList<>(); // keep track of all tasks (LOLL)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        tasksRecyclerView = findViewById(R.id.recyclerView);
        tasksRecyclerView.setLayoutManager(new LinearLayoutManager(this)); // default vertical list
        emptyTextView = findViewById(R.id.emptyTextView); //  show a msg if no items

        loadTasksFromPrefs(); // read todo items we saved before
        updateEmptyView(); // show or hide empty msg if tasks list empty or not empty

        adapter = new ToDoAdapter(this, tasks);
        adapter.setOnTaskChangeListener(updated -> {
            // when adapter says tasks changed (edit/delete/check)
            saveToDoListTasks(updated);
            updateEmptyView(); // 
        });
        tasksRecyclerView.setAdapter(adapter);

        findViewById(R.id.floatingActionButton).setOnClickListener(v -> showAddTasksDialog()); // plus button
    }

    private void showAddTasksDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.new_task, null);
        EditText input = dialogView.findViewById(R.id.addNewTaskInput);
        Button saveBtn = dialogView.findViewById(R.id.addTask_button);
        Button cancelBtn = dialogView.findViewById(R.id.cancel_button);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create(); // create the dialog, no title atm

        saveBtn.setOnClickListener(v -> {
            // User input for task text is trimmed and checked for emptiness before adding to the list. 
                // This avoids storing blank tasks and reduced potential misuse of the input field.
            String text = input.getText().toString().trim();

            if (!text.isEmpty()) {
                ToDo task = new ToDo(generatePrimaryId(),text,0);
                tasks.add(task); // add to list
                adapter.notifyItemInserted(tasks.size() - 1); // update recycler
                saveToDoListTasks(tasks); // save taks
                updateEmptyView(); //  hide empty msg
            }
            dialog.dismiss(); // close dialog
        });

        cancelBtn.setOnClickListener(v -> dialog.dismiss());


        dialog.show();
    }

    public void saveToDoListTasks(List<ToDo> tasks){
        JSONArray jsonArray = new JSONArray();
        try {
            for(ToDo toDo : tasks){
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("id",toDo.getId());
                jsonObject.put("task",toDo.getTask());
                jsonObject.put("status",toDo.getStatus());
                jsonArray.put(jsonObject);
            }
        }catch (JSONException e){
            e.printStackTrace();
        }
        // Save new tasks to shared preferences
        getSharedPreferences(SHARED_PREF_TODO, MODE_PRIVATE)
                .edit().putString(KEY_TASKS,jsonArray.toString())
                .apply();
    }

    private void loadTasksFromPrefs() {
        String json = getSharedPreferences(SHARED_PREF_TODO, MODE_PRIVATE)
                .getString(KEY_TASKS, "");
        if (json == null || json.isEmpty()) return;

        try {
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                int id = obj.getInt("id");
                String taskText = obj.getString("task");
                int status = obj.getInt("status");
                long date = obj.has("date") ? obj.getLong("date") : System.currentTimeMillis();
                tasks.add(new ToDo(id, taskText, status, date));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void updateEmptyView() {
        if (emptyTextView == null) return;
        if (tasks.isEmpty()) {
            emptyTextView.setVisibility(View.VISIBLE);
            tasksRecyclerView.setVisibility(View.GONE);
        } else {
            emptyTextView.setVisibility(View.GONE);
            tasksRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private int generatePrimaryId() {
        return (int) (System.currentTimeMillis() & 0x7fffffff);
    }
}