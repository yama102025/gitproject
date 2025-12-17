package com.example.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Report {

    @Id
    private Long id;

    private String title;
    private String content;

    private LocalDateTime submissionDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    //@OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
//    @OneToMany(mappedBy = "report", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<Comment> comments;

}
