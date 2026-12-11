package com.civicconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="feedback")
public class Feedback {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.LAZY) @JoinColumn(name="complaint_id", nullable=false, unique=true) private Complaint complaint;
    @Column(nullable=false) private Integer rating;
    @Column(columnDefinition="TEXT") private String comment;
    @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
    public Integer getRating(){return rating;} public void setRating(Integer v){rating=v;}
    public String getComment(){return comment;} public void setComment(String v){comment=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
