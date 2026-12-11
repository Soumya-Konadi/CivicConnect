package com.civicconnect.service;

import com.civicconnect.dto.Dtos.*;
import com.civicconnect.entity.*;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ComplaintService {
    private final ComplaintRepository complaints; private final UserRepository users; private final CategoryRepository categories;
    private final ComplaintStatusHistoryRepository history; private final FeedbackRepository feedbacks; private final NotificationRepository notifications;
    private final ImageStorageService imageStorage;
    public ComplaintService(ComplaintRepository complaints,UserRepository users,CategoryRepository categories,
      ComplaintStatusHistoryRepository history,FeedbackRepository feedbacks,NotificationRepository notifications,ImageStorageService imageStorage){
        this.complaints=complaints;this.users=users;this.categories=categories;this.history=history;this.feedbacks=feedbacks;this.notifications=notifications;
        this.imageStorage=imageStorage;
    }
    @Transactional(readOnly=true)
    public ComplaintDto get(@NonNull Long id, User current){
        Complaint c=complaints.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Complaint not found"));
        if(current.getRole()==Role.CITIZEN && !Objects.equals(c.getCitizen().getId(),current.getId())) throw new ApiException(HttpStatus.FORBIDDEN,"Not permitted");
        if(current.getRole()==Role.WORKER && (c.getWorker()==null||!Objects.equals(c.getWorker().getId(),current.getId()))) throw new ApiException(HttpStatus.FORBIDDEN,"Not assigned");
        return toDto(c);
    }
    @Transactional
    public ComplaintDto create(ComplaintRequest r, MultipartFile image, User citizen) throws Exception{
        Category cat=categories.findById(r.categoryId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Category not found"));
        Complaint c=new Complaint(); c.setTrackingId("CC-"+System.currentTimeMillis()+"-"+UUID.randomUUID().toString().substring(0,6).toUpperCase());
        c.setTitle(r.title());c.setDescription(r.description());c.setCategory(cat);c.setAddress(r.address());c.setLatitude(r.latitude());c.setLongitude(r.longitude());c.setCitizen(citizen);
        if(image!=null&&!image.isEmpty()) c.setImageUrl(saveImage(image,false));
        complaints.save(c); addHistory(c,ComplaintStatus.SUBMITTED,"Complaint submitted",citizen);
        return toDto(c);
    }
    @Transactional(readOnly=true)
    public Page<ComplaintDto> mine(User citizen,int page,int size,String sort){
        Pageable p=PageRequest.of(page,size,sort.equals("oldest")?Sort.by("createdAt").ascending():Sort.by("createdAt").descending());
        return complaints.findByCitizenId(citizen.getId(),p).map(this::toDto);
    }
    @Transactional(readOnly=true)
    public Page<ComplaintDto> search(String status,String priority,Long categoryId,String search,int page,int size,String sort){
        Pageable p=PageRequest.of(page,size,sort.equals("oldest")?Sort.by("createdAt").ascending():Sort.by("createdAt").descending());
        Specification<Complaint> spec=(root,q,cb)->cb.conjunction();
        if(status!=null&&!status.isBlank()) spec=spec.and((root,q,cb)->cb.equal(root.get("status"),ComplaintStatus.valueOf(status)));
        if(priority!=null&&!priority.isBlank()) spec=spec.and((root,q,cb)->cb.equal(root.get("priority"),Priority.valueOf(priority)));
        if(categoryId!=null) spec=spec.and((root,q,cb)->cb.equal(root.get("category").get("id"),categoryId));
        if(search!=null&&!search.isBlank()) spec=spec.and((root,q,cb)->cb.or(cb.like(cb.lower(root.get("title")),"%"+search.toLowerCase()+"%"),
          cb.like(cb.lower(root.get("description")),"%"+search.toLowerCase()+"%"),
          cb.like(cb.lower(root.get("trackingId")),"%"+search.toLowerCase()+"%")));
        return complaints.findAll(spec,p).map(this::toDto);
    }
    @Transactional
    public ComplaintDto updateStatus(@NonNull Long id,UpdateStatusRequest r,String remarks,User actor) throws Exception{
        Complaint c=complaints.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Complaint not found"));
        if(actor.getRole()==Role.CITIZEN) throw new ApiException(HttpStatus.FORBIDDEN,"Citizens cannot change status");
        if(!isValidTransition(c.getStatus(),r.status(),actor)) throw new ApiException(HttpStatus.CONFLICT,"Invalid status transition");
        c.setStatus(r.status());c.setUpdatedAt(LocalDateTime.now());
        if(r.status()==ComplaintStatus.RESOLVED||r.status()==ComplaintStatus.CLOSED) c.setResolvedAt(LocalDateTime.now());
        addHistory(c,r.status(),r.remarks()!=null?r.remarks():remarks,actor);
        notify(c.getCitizen(),"Complaint "+c.getTrackingId()+" status changed to "+r.status(),c.getId());
        complaints.save(c);return toDto(c);
    }
    @Transactional
    public ComplaintDto assign(@NonNull Long id,AssignRequest r,User admin){
        Complaint c=complaints.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Complaint not found"));
        User worker=users.findById(r.workerId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Worker not found"));
        if(worker.getRole()!=Role.WORKER) throw new ApiException(HttpStatus.BAD_REQUEST,"Selected user is not a worker");
        c.setWorker(worker);c.setPriority(r.priority()!=null?r.priority():c.getPriority());
        if(c.getStatus()==ComplaintStatus.SUBMITTED||c.getStatus()==ComplaintStatus.UNDER_REVIEW) c.setStatus(ComplaintStatus.ASSIGNED);
        addHistory(c,c.getStatus(),"Assigned to worker "+worker.getName(),admin);
        notify(worker,"New complaint assigned: "+c.getTrackingId(),c.getId()); complaints.save(c);return toDto(c);
    }
    @Transactional
    public ComplaintDto progress(@NonNull Long id,MultipartFile resolutionImage,String remarks,User worker) throws Exception{
        Complaint c=complaints.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Complaint not found"));
        if(c.getWorker()==null||!Objects.equals(c.getWorker().getId(),worker.getId())) throw new ApiException(HttpStatus.FORBIDDEN,"Complaint not assigned to you");
        if(c.getStatus()!=ComplaintStatus.ASSIGNED&&c.getStatus()!=ComplaintStatus.IN_PROGRESS)
            throw new ApiException(HttpStatus.CONFLICT,"Only assigned or in-progress complaints can be updated");
        c.setWorkerRemarks(remarks);
        if(resolutionImage!=null&&!resolutionImage.isEmpty()) c.setResolutionImageUrl(saveImage(resolutionImage,true));
        if(c.getStatus()!=ComplaintStatus.IN_PROGRESS) c.setStatus(ComplaintStatus.IN_PROGRESS);
        c.setUpdatedAt(LocalDateTime.now());addHistory(c,ComplaintStatus.IN_PROGRESS,remarks,worker);complaints.save(c);return toDto(c);
    }
    private boolean isValidTransition(ComplaintStatus from,ComplaintStatus to,User actor){
        if(actor.getRole()==Role.ADMIN) return switch(from){
            case SUBMITTED,UNDER_REVIEW -> to==ComplaintStatus.UNDER_REVIEW||to==ComplaintStatus.ASSIGNED||to==ComplaintStatus.REJECTED;
            case ASSIGNED -> to==ComplaintStatus.IN_PROGRESS||to==ComplaintStatus.UNDER_REVIEW||to==ComplaintStatus.REJECTED;
            case IN_PROGRESS -> to==ComplaintStatus.RESOLVED||to==ComplaintStatus.REJECTED;
            case RESOLVED -> to==ComplaintStatus.CLOSED||to==ComplaintStatus.IN_PROGRESS;
            default -> false;
        };
        if(actor.getRole()==Role.WORKER) return (from==ComplaintStatus.ASSIGNED||from==ComplaintStatus.IN_PROGRESS)&&
          (to==ComplaintStatus.IN_PROGRESS||to==ComplaintStatus.RESOLVED);
        return false;
    }
    private void addHistory(Complaint c,ComplaintStatus status,String remarks,User actor){
        ComplaintStatusHistory h=new ComplaintStatusHistory();h.setComplaint(c);h.setStatus(status);h.setRemarks(remarks);h.setChangedBy(actor);history.save(h);
    }
    private void notify(User u,String message,Long cid){Notification n=new Notification();n.setUser(u);n.setMessage(message);n.setComplaintId(cid);notifications.save(n);}
    public ComplaintDto toDto(Complaint c){
        var timeline=history.findByComplaintIdOrderByCreatedAtAsc(c.getId()).stream().map(h->new StatusHistoryDto(h.getStatus(),h.getRemarks(),h.getCreatedAt())).toList();
        ComplaintDto dto=ComplaintDto.from(c,timeline);
        return dto.withImageUrls(imageStorage.deliveryUrl(dto.imageUrl()),imageStorage.deliveryUrl(dto.resolutionImageUrl()));
    }
    private String saveImage(MultipartFile file,boolean resolution)throws Exception{
        String ct=file.getContentType();if(ct==null||!Set.of("image/jpeg","image/png","image/webp").contains(ct))throw new ApiException(HttpStatus.BAD_REQUEST,"Only JPG, PNG or WEBP images allowed");
        if(file.getSize()>5*1024*1024)throw new ApiException(HttpStatus.BAD_REQUEST,"Image exceeds 5 MB");
        String ext=ct.equals("image/png")?".png":ct.equals("image/webp")?".webp":".jpg";
        String name=(resolution?"resolution-":"complaint-")+UUID.randomUUID()+ext;
        return imageStorage.store(file,name);
    }
    public void feedback(@NonNull Long id,FeedbackRequest r,User citizen){
        Complaint c=complaints.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Complaint not found"));
        if(!Objects.equals(c.getCitizen().getId(),citizen.getId()))throw new ApiException(HttpStatus.FORBIDDEN,"Not your complaint");
        if(c.getStatus()!=ComplaintStatus.RESOLVED&&c.getStatus()!=ComplaintStatus.CLOSED)throw new ApiException(HttpStatus.CONFLICT,"Feedback requires resolution");
        Feedback f=feedbacks.findByComplaintId(id).orElse(new Feedback());f.setComplaint(c);f.setRating(r.rating());f.setComment(r.comment());feedbacks.save(f);
    }
    @Transactional(readOnly=true)
    public List<ComplaintDto> assigned(User worker){
        return complaints.findByWorkerIdAndStatusIn(worker.getId(),List.of(ComplaintStatus.ASSIGNED,ComplaintStatus.IN_PROGRESS))
          .stream().map(this::toDto).toList();
    }
}
