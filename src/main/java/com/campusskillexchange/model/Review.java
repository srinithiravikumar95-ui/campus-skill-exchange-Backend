package com.campusskillexchange.model;

import jakarta.persistence.*;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Completed session being reviewed
    @OneToOne
    @JoinColumn(name = "session_id", nullable = false)
    private SkillSession skillSession;

    // Rating from 1 to 5
    @Column(nullable = false)
    private Integer rating;

    private String comment;

    public Review() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SkillSession getSkillSession() {
        return skillSession;
    }

    public void setSkillSession(SkillSession skillSession) {
        this.skillSession = skillSession;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}