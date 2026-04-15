package com.gym.model;

import java.time.LocalDate;

public class Payment {
    private int id;
    private int memberId;
    private String memberName;
    private double amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String notes;

    public Payment() {}

    public Payment(int id, int memberId, String memberName, double amount,
                   LocalDate paymentDate, String paymentMethod, String notes) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.paymentMethod = paymentMethod;
        this.notes = notes;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public int getMemberId()                { return memberId; }
    public void setMemberId(int m)          { this.memberId = m; }

    public String getMemberName()           { return memberName; }
    public void setMemberName(String n)     { this.memberName = n; }

    public double getAmount()               { return amount; }
    public void setAmount(double a)         { this.amount = a; }

    public LocalDate getPaymentDate()       { return paymentDate; }
    public void setPaymentDate(LocalDate d) { this.paymentDate = d; }

    public String getPaymentMethod()        { return paymentMethod; }
    public void setPaymentMethod(String m)  { this.paymentMethod = m; }

    public String getNotes()                { return notes; }
    public void setNotes(String n)          { this.notes = n; }
}
