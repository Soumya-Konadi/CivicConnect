package com.civicconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="notifications", indexes=@Index(name="idx_notification_user", columnList="user_id"))
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id", nullable=false) private User user;
    @Column(nullable=false, length=255) private String message;
    private Long complaintId;
    @Column(nullable=false) private boolean readFlag=false;
    @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public User getUser(){return user;} public void setUser(User v){user=v;}
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public Long getComplaintId(){return complaintId;} public void setComplaintId(Long v){complaintId=v;}
    public boolean isReadFlag(){return readFlag;} public void setReadFlag(boolean v){readFlag=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
