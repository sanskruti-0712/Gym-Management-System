package com.gym.model;

public class Trainer {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String specialization;
    private double salary;

    public Trainer() {}

    public Trainer(int id, String name, String email, String phone,
                   String specialization, double salary) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.specialization = specialization;
        this.salary = salary;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public String getName()                 { return name; }
    public void setName(String n)           { this.name = n; }

    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }

    public String getPhone()                { return phone; }
    public void setPhone(String p)          { this.phone = p; }

    public String getSpecialization()       { return specialization; }
    public void setSpecialization(String s) { this.specialization = s; }

    public double getSalary()               { return salary; }
    public void setSalary(double s)         { this.salary = s; }

    @Override
    public String toString() { return name; }
}
