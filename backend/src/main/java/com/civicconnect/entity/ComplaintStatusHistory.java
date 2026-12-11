package com.civicconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="complaint_status_history")
public class ComplaintStatusHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="complaint_id", nullable=false) private Complaint complaint;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ComplaintStatus status;
    @Column(length=500) private String remarks;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="changed_by_id") private User changedBy;
    @Column(nullable=false) private LocalDateTime createdAt=LocalDateTime.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Complaint getComplaint(){return complaint;} public void setComplaint(Complaint v){complaint=v;}
    public ComplaintStatus getStatus(){return status;} public void setStatus(ComplaintStatus v){status=v;}
    public String getRemarks(){return remarks;} public void setRemarks(String v){remarks=v;}
    public User getChangedBy(){return changedBy;} public void setChangedBy(User v){changedBy=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
