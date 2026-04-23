package com.placement.placement_tracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "job_applications")
public class JobApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;
    private String role;
    private String status;
    private String appliedDate;
    private String interviewDate;
    private String notes;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public Long getId()             { return id; }
    public String getCompanyName()  { return companyName; }
    public String getRole()         { return role; }
    public String getStatus()       { return status; }
    public String getAppliedDate()  { return appliedDate; }
    public String getInterviewDate(){ return interviewDate; }
    public String getNotes()        { return notes; }
    public User getUser()           { return user; }

    public void setId(Long v)              { this.id = v; }
    public void setCompanyName(String v)   { this.companyName = v; }
    public void setRole(String v)          { this.role = v; }
    public void setStatus(String v)        { this.status = v; }
    public void setAppliedDate(String v)   { this.appliedDate = v; }
    public void setInterviewDate(String v) { this.interviewDate = v; }
    public void setNotes(String v)         { this.notes = v; }
    public void setUser(User v)            { this.user = v; }
}