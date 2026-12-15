package com.safehome.model;

import java.io.Serializable;

/** A service professional who can be assigned to requests. */
public class Technician implements Serializable, Comparable<Technician> {
    private static final long serialVersionUID = 1L;

    private int id;
    private String name;
    private String phone;
    private ServiceType skill;
    private double rating;
    private boolean available = true;
    private int jobsDone;

    public Technician() { }

    public Technician(String name, String phone, ServiceType skill, double rating) {
        this.name = name;
        this.phone = phone;
        this.skill = skill;
        this.rating = rating;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getName()                 { return name; }
    public void setName(String name)        { this.name = name; }
    public String getPhone()                { return phone; }
    public void setPhone(String phone)      { this.phone = phone; }
    public ServiceType getSkill()           { return skill; }
    public void setSkill(ServiceType skill) { this.skill = skill; }
    public double getRating()               { return rating; }
    public void setRating(double rating)    { this.rating = rating; }
    public boolean isAvailable()            { return available; }
    public void setAvailable(boolean a)     { this.available = a; }
    public int getJobsDone()                { return jobsDone; }
    public void setJobsDone(int jobsDone)   { this.jobsDone = jobsDone; }

    /** Natural ordering: highest rating first (used by Collections.sort). */
    @Override
    public int compareTo(Technician other) {
        return Double.compare(other.rating, this.rating);
    }

    @Override
    public String toString() {
        return name + " (" + (skill == null ? "-" : skill.getLabel()) + ")";
    }
}
