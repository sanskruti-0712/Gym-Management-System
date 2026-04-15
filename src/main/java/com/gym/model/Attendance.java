package com.gym.model;

import java.time.LocalDateTime;

public class Attendance {
    private int id;
    private int memberId;
    private String memberName;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;

    public Attendance() {}

    public Attendance(int id, int memberId, String memberName, LocalDateTime checkIn) {
        this.id = id;
        this.memberId = memberId;
        this.memberName = memberName;
        this.checkIn = checkIn;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }

    public int getMemberId()                { return memberId; }
    public void setMemberId(int m)          { this.memberId = m; }

    public String getMemberName()           { return memberName; }
    public void setMemberName(String n)     { this.memberName = n; }

    public LocalDateTime getCheckIn()       { return checkIn; }
    public void setCheckIn(LocalDateTime c) { this.checkIn = c; }

    public LocalDateTime getCheckOut()      { return checkOut; }
    public void setCheckOut(LocalDateTime c){ this.checkOut = c; }
}
