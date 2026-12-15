package com.safehome.model;

import java.io.Serializable;
import java.sql.Timestamp;

/** A smart device installed in a customer's home. */
public class Device implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int userId;
    private String name;
    private String room;
    private DeviceType type;
    private boolean on;
    private int level;
    private Timestamp updatedAt;

    public Device() { }

    public Device(int userId, String name, String room, DeviceType type, boolean on, int level) {
        this.userId = userId;
        this.name = name;
        this.room = room;
        this.type = type;
        this.on = on;
        this.level = level;
    }

    public int getId()                    { return id; }
    public void setId(int id)             { this.id = id; }
    public int getUserId()                { return userId; }
    public void setUserId(int userId)     { this.userId = userId; }
    public String getName()               { return name; }
    public void setName(String name)      { this.name = name; }
    public String getRoom()               { return room; }
    public void setRoom(String room)      { this.room = room; }
    public DeviceType getType()           { return type; }
    public void setType(DeviceType type)  { this.type = type; }
    public boolean isOn()                 { return on; }
    public void setOn(boolean on)         { this.on = on; }
    public int getLevel()                 { return level; }
    public void setLevel(int level)       { this.level = level; }
    public Timestamp getUpdatedAt()       { return updatedAt; }
    public void setUpdatedAt(Timestamp t) { this.updatedAt = t; }

    public String getStateText() { return type == null ? (on ? "On" : "Off") : type.stateText(on); }

    @Override
    public String toString() {
        return name + " [" + getStateText() + "]";
    }
}
