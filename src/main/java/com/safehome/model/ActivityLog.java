package com.safehome.model;

import java.io.Serializable;
import java.sql.Timestamp;

/** One line in a user's activity history ("Living Room Light turned ON"). */
public class ActivityLog implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String message;
    private Timestamp createdAt;

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }
    public int getUserId()                { return userId; }
    public void setUserId(int userId)     { this.userId = userId; }
    public String getMessage()            { return message; }
    public void setMessage(String m)      { this.message = m; }
    public Timestamp getCreatedAt()       { return createdAt; }
    public void setCreatedAt(Timestamp t) { this.createdAt = t; }
}
