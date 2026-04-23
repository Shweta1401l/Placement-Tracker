package com.placement.placement_tracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password;
    private String role;
    private String resumePath;

    public Long getId()           { return id; }
    public String getName()       { return name; }
    public String getEmail()      { return email; }
    public String getPassword()   { return password; }
    public String getRole()       { return role; }
    public String getResumePath() { return resumePath; }

    public void setId(Long id)              { this.id = id; }
    public void setName(String v)           { this.name = v; }
    public void setEmail(String v)          { this.email = v; }
    public void setPassword(String v)       { this.password = v; }
    public void setRole(String v)           { this.role = v; }
    public void setResumePath(String v)     { this.resumePath = v; }
}