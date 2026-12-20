package com.bara.peertutoring.entity;

import jakarta.persistence.*;

@Entity

@Table(name = "subject")

public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true,length = 80)
    private String name;

    protected Subject() {}
    public Subject(String name){
        this.name = name;
    }
    public Long getId() {return id;}
    public String getName() {return name;}
    public void setName(String name){this.name = name;}
}
