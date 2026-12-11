package com.civicconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="complaints", indexes={
 @Index(name="idx_complaint_tracking", columnList="trackingId"),
 @Index(name="idx_complaint_status", columnList="status"),
 @Index(name="idx_complaint_created", columnList="createdAt")
})
public class Complaint {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=30) private String trackingId;
    @Column(nullable=false, length=180) private String title;
    @Column(nullable=false, columnDefinition="TEXT") private String description;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="category_id", nullable=false) private Category category;
    @Column(nullable=false, length=255) private String address;
    private Double latitude; private Double longitude;
    private String imageUrl;
    private String resolutionImageUrl;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ComplaintStatus status=ComplaintStatus.SUBMITTED;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private Priority priority=Priority.MEDIUM;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="citizen_id", nullable=false) private User citizen;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="worker_id") private User worker;
    @Column(columnDefinition="TEXT") private String workerRemarks;
    @Column(nullable=false, updatable=false) private LocalDateTime createdAt=LocalDateTime.now();
    @Column(nullable=false) private LocalDateTime updatedAt=LocalDateTime.now();
    private LocalDateTime resolvedAt;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getTrackingId(){return trackingId;} public void setTrackingId(String v){trackingId=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Category getCategory(){return category;} public void setCategory(Category v){category=v;}
    public String getAddress(){return address;} public void setAddress(String v){address=v;}
    public Double getLatitude(){return latitude;} public void setLatitude(Double v){latitude=v;}
    public Double getLongitude(){return longitude;} public void setLongitude(Double v){longitude=v;}
    public String getImageUrl(){return imageUrl;} public void setImageUrl(String v){imageUrl=v;}
    public String getResolutionImageUrl(){return resolutionImageUrl;} public void setResolutionImageUrl(String v){resolutionImageUrl=v;}
    public ComplaintStatus getStatus(){return status;} public void setStatus(ComplaintStatus v){status=v;}
    public Priority getPriority(){return priority;} public void setPriority(Priority v){priority=v;}
    public User getCitizen(){return citizen;} public void setCitizen(User v){citizen=v;}
    public User getWorker(){return worker;} public void setWorker(User v){worker=v;}
    public String getWorkerRemarks(){return workerRemarks;} public void setWorkerRemarks(String v){workerRemarks=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getUpdatedAt(){return updatedAt;} public void setUpdatedAt(LocalDateTime v){updatedAt=v;}
    public LocalDateTime getResolvedAt(){return resolvedAt;} public void setResolvedAt(LocalDateTime v){resolvedAt=v;}
}
