package com.gym.model;

import java.time.LocalDate;

public class Member {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate dob;
    private String gender;
    private LocalDate joinDate;
    private String status;

    public Member() {}

    public Member(int id, String name, String email, String phone,
                  String address, LocalDate dob, String gender,
                  LocalDate joinDate, String status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.dob = dob;
        this.gender = gender;
        this.joinDate = joinDate;
        this.status = status;
    }

    // Getters & Setters
    public int getId()                  { return id; }
    public void setId(int id)           { this.id = id; }

    public String getName()             { return name; }
    public void setName(String n)       { this.name = n; }

    public String getEmail()            { return email; }
    public void setEmail(String e)      { this.email = e; }

    public String getPhone()            { return phone; }
    public void setPhone(String p)      { this.phone = p; }

    public String getAddress()          { return address; }
    public void setAddress(String a)    { this.address = a; }

    public LocalDate getDob()           { return dob; }
    public void setDob(LocalDate d)     { this.dob = d; }

    public String getGender()           { return gender; }
    public void setGender(String g)     { this.gender = g; }

    public LocalDate getJoinDate()      { return joinDate; }
    public void setJoinDate(LocalDate j){ this.joinDate = j; }

    public String getStatus()           { return status; }
    public void setStatus(String s)     { this.status = s; }

    @Override
    public String toString() { return name; }
}
