package com.civicconnect.controller;
import com.civicconnect.dto.Dtos.NotificationDto;
import com.civicconnect.repository.NotificationRepository;
import com.civicconnect.security.UserPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.*;
@RestController @RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationRepository notifications;
    public NotificationController(NotificationRepository notifications){this.notifications=notifications;}
    @GetMapping public List<NotificationDto> mine(@AuthenticationPrincipal UserPrincipal p){return notifications.findByUserIdOrderByCreatedAtDesc(p.user().getId()).stream().map(n->new NotificationDto(n.getId(),n.getMessage(),n.getComplaintId(),n.isReadFlag(),n.getCreatedAt())).toList();}
    @PatchMapping("/{id}/read") public void read(@PathVariable @NonNull Long id,@AuthenticationPrincipal UserPrincipal p){notifications.findById(id).ifPresent(n->{
        if(n.getUser().getId().equals(p.user().getId())){n.setReadFlag(true);notifications.save(n);}
    });}
}
