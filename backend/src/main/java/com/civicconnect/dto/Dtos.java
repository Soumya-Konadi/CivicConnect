package com.civicconnect.dto;

import com.civicconnect.entity.*;
import jakarta.validation.constraints.*;
import org.springframework.lang.NonNull;
import java.time.LocalDateTime;
import java.util.*;

public class Dtos {
    public record RegisterRequest(@NotBlank @Size(max=120) String name,
        @NotBlank @Email String email, @NotBlank @Size(min=8,max=72) String password,
        @Size(max=20) String phone) {}
    public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}
    public record AuthResponse(String token, Long id, String name, String email, Role role) {}
    public record ComplaintRequest(@NotBlank @Size(max=180) String title,
        @NotBlank String description, @NotNull @NonNull Long categoryId, @NotBlank @Size(max=255) String address,
        Double latitude, Double longitude) {}
    public record UpdateStatusRequest(@NotNull ComplaintStatus status, String remarks) {}
    public record AssignRequest(@NotNull @NonNull Long workerId, Priority priority) {}
    public record FeedbackRequest(@Min(1) @Max(5) Integer rating, String comment) {}
    public record CategoryRequest(@NotBlank @Size(max=80) String name, String description) {}
    public record StatusHistoryDto(ComplaintStatus status, String remarks, LocalDateTime createdAt) {}
    public record CategoryDto(Long id, String name, String description) {}
    public record ComplaintDto(Long id, String trackingId, String title, String description,
        CategoryDto category, String address, Double latitude, Double longitude, String imageUrl,
        String resolutionImageUrl, ComplaintStatus status, Priority priority, Long citizenId,
        String citizenName, Long workerId, String workerName, String workerRemarks,
        LocalDateTime createdAt, LocalDateTime resolvedAt, List<StatusHistoryDto> timeline) {
        public static ComplaintDto from(Complaint c, List<StatusHistoryDto> timeline) {
            return new ComplaintDto(c.getId(), c.getTrackingId(), c.getTitle(), c.getDescription(),
                new CategoryDto(c.getCategory().getId(), c.getCategory().getName(), c.getCategory().getDescription()),
                c.getAddress(), c.getLatitude(), c.getLongitude(), c.getImageUrl(),
                c.getResolutionImageUrl(), c.getStatus(), c.getPriority(),
                c.getCitizen()!=null?c.getCitizen().getId():null,
                c.getCitizen()!=null?c.getCitizen().getName():null,
                c.getWorker()!=null?c.getWorker().getId():null,
                c.getWorker()!=null?c.getWorker().getName():null,
                c.getWorkerRemarks(), c.getCreatedAt(), c.getResolvedAt(), timeline);
        }
        public ComplaintDto withImageUrls(String complaintImageUrl,String resolutionImageUrl) {
            return new ComplaintDto(id,trackingId,title,description,category,address,latitude,longitude,
                complaintImageUrl,resolutionImageUrl,status,priority,citizenId,citizenName,workerId,workerName,
                workerRemarks,createdAt,resolvedAt,timeline);
        }
    }
    public record NotificationDto(Long id, String message, Long complaintId, boolean read, LocalDateTime createdAt) {}
    public record UserDto(Long id, String name, String email, String phone, Role role, boolean active) {}
}
