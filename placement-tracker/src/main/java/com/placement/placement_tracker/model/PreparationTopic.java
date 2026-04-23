package com.placement.placement_tracker.model;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "preparation_topics")
public class PreparationTopic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String topicName;
    private String category;
    private String status;
    private String targetDate;
    private String notes;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}