package com.devian.legalease;

public class Lawyer {
    private String name;
    private String specialization;
    private String contact;
    private String location;

    public Lawyer() {
        // Default constructor required for calls to DataSnapshot.getValue(Lawyer.class)
    }

    public Lawyer(String name, String specialization, String contact, String location) {
        this.name = name;
        this.specialization = specialization;
        this.contact = contact;
        this.location = location;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getContact() {
        return contact;
    }

    public String getLocation() {
        return location;
    }
}