package com.civicconnect.service;

import com.civicconnect.entity.*;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {
    @Mock private ComplaintRepository complaints;
    @Mock private UserRepository users;
    @Mock private CategoryRepository categories;
    @Mock private ComplaintStatusHistoryRepository history;
    @Mock private FeedbackRepository feedbacks;
    @Mock private NotificationRepository notifications;
    @Mock private ImageStorageService imageStorage;
    private ComplaintService service;

    @BeforeEach
    void setUp() {
        service=new ComplaintService(complaints,users,categories,history,feedbacks,notifications,imageStorage);
    }

    @Test
    @SuppressWarnings("null")
    void assignedReturnsOnlyActiveComplaintStatuses() {
        User worker=new User();
        worker.setId(7L);

        assertTrue(service.assigned(worker).isEmpty());
        verify(complaints).findByWorkerIdAndStatusIn(7L,List.of(ComplaintStatus.ASSIGNED,ComplaintStatus.IN_PROGRESS));
    }

    @Test
    void progressRejectsResolvedComplaints() {
        User worker=new User();
        worker.setId(7L);
        Complaint complaint=new Complaint();
        complaint.setWorker(worker);
        complaint.setStatus(ComplaintStatus.RESOLVED);
        when(complaints.findById(12L)).thenReturn(Optional.of(complaint));

        ApiException error=assertThrows(ApiException.class,()->service.progress(12L,null,"work complete",worker));

        assertEquals(HttpStatus.CONFLICT,error.getStatus());
        assertEquals(ComplaintStatus.RESOLVED,complaint.getStatus());
    }
}
