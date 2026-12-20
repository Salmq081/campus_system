package org.example;

import java.util.ArrayList;
import java.util.List;

// SINGLETON PATTERN
// One shared object holds all the data and services of the system.
class CampusData {

    private volatile static CampusData instance;

    private List<User> users = new ArrayList<>();
    private List<Reservation> reservations = new ArrayList<>();
    private Location root = new Location("Campus");
    private int nextId = 1;

    private ReservationManager manager;
    private EligibilityProxy service;
    private WaitlistManager waitlist;

    private CampusData() {
        manager = new ReservationManager();
        service = new EligibilityProxy(manager);
        waitlist = new WaitlistManager(manager, service);
        manager.addObserver(new NotificationObserver());
        manager.addObserver(waitlist);
    }

    //called in sampleData.load() , user login , reservations , etc
    public static CampusData getInstance() {
        if (instance != null) return instance;
        synchronized (CampusData.class) {
            if (instance == null) {
                instance = new CampusData();
            }
        }
        return instance;
    }

    // ---------- users ----------
    public void addUser(User user) {
        users.add(user);
    }

    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }

    // ---------- resources ----------
    public Location getRoot() {
        return root;
    }

    public List<Resource> getAllResources() {
        return root.getResources();
    }

    public Resource findResource(String name) {
        for (Resource r : getAllResources()) {
            if (r.getName().equalsIgnoreCase(name)) return r;
        }
        return null;
    }

    // ---------- reservations ----------
    public int nextId() {
        return nextId++;
    }

    public void addReservation(Reservation reservation) {
        reservations.add(reservation);
    }

    public List<Reservation> getReservations() {
        return reservations;
    }

    public List<Reservation> getReservationsOf(User user) {
        List<Reservation> mine = new ArrayList<>();
        for (Reservation r : reservations) {
            if (r.getUser() == user) mine.add(r);
        }
        return mine;
    }

    public boolean hasReservations(Resource resource) {
        for (Reservation r : reservations) {
            if (r.getResource() == resource) return true;
        }
        return false;
    }

    public boolean hasActiveReservation(Resource resource) {
        for (Reservation r : reservations) {
            if (r.getResource() == resource && r.isActive()) return true;
        }
        return false;
    }

    // ---------- services ----------
    public ReservationManager getManager() {
        return manager;
    }

    public EligibilityProxy getService() {
        return service;
    }

    public WaitlistManager getWaitlist() {
        return waitlist;
    }
}
