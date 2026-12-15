package com.safehome.model;

import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

/** A booking made by a customer for a home service. */
public class ServiceRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String refNo;
    private int userId;
    private String customerName;      // filled by JOIN queries
    private String customerPhone;     // filled by JOIN queries
    private ServiceType serviceType;
    private String description;
    private String address;
    private Date preferredDate;
    private String timeSlot;
    private Priority priority = Priority.NORMAL;
    private RequestStatus status = RequestStatus.PENDING;
    private Integer technicianId;     // Integer (not int) because it can be NULL -> autoboxing
    private String technicianName;    // filled by JOIN queries
    private double estimatedCost;
    private Integer rating;
    private String feedback;
    private Timestamp createdAt;

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public String getRefNo()                    { return refNo; }
    public void setRefNo(String refNo)          { this.refNo = refNo; }
    public int getUserId()                      { return userId; }
    public void setUserId(int userId)           { this.userId = userId; }
    public String getCustomerName()             { return customerName; }
    public void setCustomerName(String n)       { this.customerName = n; }
    public String getCustomerPhone()            { return customerPhone; }
    public void setCustomerPhone(String p)      { this.customerPhone = p; }
    public ServiceType getServiceType()         { return serviceType; }
    public void setServiceType(ServiceType t)   { this.serviceType = t; }
    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }
    public String getAddress()                  { return address; }
    public void setAddress(String address)      { this.address = address; }
    public Date getPreferredDate()              { return preferredDate; }
    public void setPreferredDate(Date d)        { this.preferredDate = d; }
    public String getTimeSlot()                 { return timeSlot; }
    public void setTimeSlot(String timeSlot)    { this.timeSlot = timeSlot; }
    public Priority getPriority()               { return priority; }
    public void setPriority(Priority priority)  { this.priority = priority; }
    public RequestStatus getStatus()            { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public Integer getTechnicianId()            { return technicianId; }
    public void setTechnicianId(Integer id)     { this.technicianId = id; }
    public String getTechnicianName()           { return technicianName; }
    public void setTechnicianName(String n)     { this.technicianName = n; }
    public double getEstimatedCost()            { return estimatedCost; }
    public void setEstimatedCost(double c)      { this.estimatedCost = c; }
    public Integer getRating()                  { return rating; }
    public void setRating(Integer rating)       { this.rating = rating; }
    public String getFeedback()                 { return feedback; }
    public void setFeedback(String feedback)    { this.feedback = feedback; }
    public Timestamp getCreatedAt()             { return createdAt; }
    public void setCreatedAt(Timestamp t)       { this.createdAt = t; }

    /** Cost = base price of the service x priority multiplier. */
    public static double calculateCost(ServiceType type, Priority priority) {
        if (type == null) return 0;
        Priority p = (priority == null) ? Priority.NORMAL : priority;
        return Math.round(type.getBasePrice() * p.getMultiplier());
    }
}
