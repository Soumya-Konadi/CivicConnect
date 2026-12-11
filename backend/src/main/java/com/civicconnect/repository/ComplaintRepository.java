package com.civicconnect.repository;
import com.civicconnect.entity.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import java.util.*;

public interface ComplaintRepository extends JpaRepository<Complaint, Long>, JpaSpecificationExecutor<Complaint> {
    Page<Complaint> findByCitizenId(Long citizenId, Pageable pageable);
    List<Complaint> findByWorkerId(Long workerId);
    List<Complaint> findByWorkerIdAndStatusIn(Long workerId, Collection<ComplaintStatus> statuses);
    long countByStatus(ComplaintStatus status);
    Optional<Complaint> findByTrackingId(String trackingId);
    @Query("select c.status, count(c) from Complaint c group by c.status")
    List<Object[]> countByStatusGroup();
    @Query("select c.category.name, count(c) from Complaint c group by c.category.name")
    List<Object[]> countByCategory();
    @Query("select c.priority, count(c) from Complaint c group by c.priority")
    List<Object[]> countByPriority();
}
