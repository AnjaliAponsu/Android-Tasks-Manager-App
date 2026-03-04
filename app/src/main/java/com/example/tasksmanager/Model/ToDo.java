package com.example.tasksmanager.Model;

public class ToDo {
    private int id, status; // id and status (0/1)
    private String task; // the actual text

    public ToDo(int id, String task, int status) {
        this.id = id;
        this.task = task;
        this.status = status;
    }

    public ToDo(int id, String task, int status, long dateMillis) {
        this.id = id;
        this.task = task;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getTask() {
        return task;
    }

    public void setTask(String task) {
        this.task = task;
    }
}
