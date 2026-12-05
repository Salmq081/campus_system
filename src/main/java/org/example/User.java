package org.example;

import java.util.ArrayList;
import java.util.List;

enum Role {
    STUDENT, STAFF, FACULTY, ADMIN;

    // maximum number of hours for one reservation
    public int getMaxHours() {
        if (this == STUDENT) return 2;
        if (this == STAFF) return 4;
        if (this == FACULTY) return 6;
        return 12;
    }
}

class User {
    private String username;
    private String password;
    private String name;
    private Role role;
    private List<String> trainings = new ArrayList<>();
    private List<String> notifications = new ArrayList<>();
    private boolean emailOn;
    private boolean smsOn;

    public User(String username, String password, String name, Role role) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getName() {
        return name;
    }

    public Role getRole() {
        return role;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    public void addTraining(String training) {
        trainings.add(training);
    }

    public boolean hasTraining(String training) {
        return trainings.contains(training);
    }

    public List<String> getTrainings() {
        return trainings;
    }

    public void addNotification(String message) {
        notifications.add(0, message); // newest first
    }

    public List<String> getNotifications() {
        return notifications;
    }

    public boolean isEmailOn() {
        return emailOn;
    }

    public void setEmailOn(boolean emailOn) {
        this.emailOn = emailOn;
    }

    public boolean isSmsOn() {
        return smsOn;
    }

    public void setSmsOn(boolean smsOn) {
        this.smsOn = smsOn;
    }

    @Override
    public String toString() {
        return name + " (" + role + ")";
    }
}
