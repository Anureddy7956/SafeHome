package com.safehome.model;

import java.io.Serializable;
import java.sql.Timestamp;

/** JavaBean for a registered user (customer or admin). */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_ADMIN = "ADMIN";

    private int id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String passwordHash;
    private String role = ROLE_CUSTOMER;
    private Timestamp createdAt;

    public User() { }

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }
    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }
    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }
    public String getPhone()              { return phone; }
    public void setPhone(String phone)    { this.phone = phone; }
    public String getAddress()            { return address; }
    public void setAddress(String a)      { this.address = a; }
    public String getPasswordHash()       { return passwordHash; }
    public void setPasswordHash(String h) { this.passwordHash = h; }
    public String getRole()               { return role; }
    public void setRole(String role)      { this.role = role; }
    public Timestamp getCreatedAt()       { return createdAt; }
    public void setCreatedAt(Timestamp t) { this.createdAt = t; }

    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }

    /** First name only, for greetings ("Hello, Anusha"). */
    public String getFirstName() {
        if (name == null || name.trim().isEmpty()) return "User";
        String[] parts = name.trim().split("\\s+");
        return parts[0];
    }

    @Override
    public String toString() { return name + " <" + email + ">"; }
}
