package com.civicconnect.repository;
import com.civicconnect.entity.Feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    Optional<Feedback> findByComplaintId(Long complaintId);
}
