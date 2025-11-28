package database.models;

import java.sql.Timestamp;

public class Request {

    private int id;
    private int requesterId;
    private String patientName;
    private int age;
    private String bloodGroup;
    private String hospital;
    private String location;
    private String status;
    private Timestamp createdAt;

    public Request(int id, int requesterId, String patientName, int age,
                   String bloodGroup, String hospital, String location,
                   String status, Timestamp createdAt) {

        this.id = id;
        this.requesterId = requesterId;
        this.patientName = patientName;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.location = location;
        this.status = status;
        this.createdAt = createdAt;
    }

    // For INSERT operations
    public Request(int requesterId, String patientName, int age,
                   String bloodGroup, String hospital, String location, String status) {

        this.requesterId = requesterId;
        this.patientName = patientName;
        this.age = age;
        this.bloodGroup = bloodGroup;
        this.hospital = hospital;
        this.location = location;
        this.status = status;
    }

    // Getters
    public int getId() { return id; }
    public int getRequesterId() { return requesterId; }
    public String getPatientName() { return patientName; }
    public int getAge() { return age; }
    public String getBloodGroup() { return bloodGroup; }
    public String getHospital() { return hospital; }
    public String getLocation() { return location; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }
}
