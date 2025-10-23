package com.autoapp.model;

import java.io.Serializable;
import java.util.Date;

public class Maintenance implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String description;
    private Date date;
    private MaintenanceType type;

    public enum MaintenanceType {
        RUTINA, MODIFICACION, REPARACION
    }

    public Maintenance(int id, String description, Date date, MaintenanceType type) {
        this.id = id;
        this.description = description;
        this.date = date;
        this.type = type;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public MaintenanceType getType() { return type; }
    public void setType(MaintenanceType type) { this.type = type; }
}