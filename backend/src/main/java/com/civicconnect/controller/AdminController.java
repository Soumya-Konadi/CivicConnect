package com.civicconnect.controller;
import com.civicconnect.dto.Dtos.*;
import com.civicconnect.entity.*;
import com.civicconnect.exception.ApiException;
import com.civicconnect.repository.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.io.PrintWriter;
import java.util.*;

@RestController @RequestMapping("/api/admin") @PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ComplaintRepository complaints; private final UserRepository users;
    public AdminController(ComplaintRepository complaints,UserRepository users){this.complaints=complaints;this.users=users;}
    @GetMapping("/stats") public Map<String,Object> stats(){
        Map<String,Object> m=new LinkedHashMap<>();m.put("total",complaints.count());
        for(ComplaintStatus s:ComplaintStatus.values())m.put(s.name().toLowerCase(),complaints.countByStatus(s));
        m.put("statusChart",complaints.countByStatusGroup());
        m.put("categoryChart",complaints.countByCategory());
        m.put("priorityChart",complaints.countByPriority());
        m.put("users",users.count());m.put("workers",users.findByRole(Role.WORKER).size());
        return m;
    }
    @GetMapping("/users") public Page<UserDto> users(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){
        return users.findAll(PageRequest.of(page,size,Sort.by("createdAt").descending())).map(u->new UserDto(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole(),u.isActive()));
    }
    @PatchMapping("/users/{id}/active") public UserDto active(@PathVariable @NonNull Long id,@RequestParam boolean active){
        User u=users.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"User not found"));u.setActive(active);users.save(u);
        return new UserDto(u.getId(),u.getName(),u.getEmail(),u.getPhone(),u.getRole(),u.isActive());
    }
    @GetMapping("/export") @Transactional(readOnly=true) public void export(HttpServletResponse response)throws Exception{
        response.setContentType("text/csv");response.setHeader("Content-Disposition","attachment; filename=complaints.csv");
        PrintWriter w=response.getWriter();w.println("trackingId,title,status,priority,category,address,citizen,worker,createdAt");
        complaints.findAll().forEach(c->w.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
          c.getTrackingId(),csv(c.getTitle()),c.getStatus(),c.getPriority(),csv(c.getCategory().getName()),csv(c.getAddress()),
          csv(c.getCitizen().getName()),c.getWorker()==null?"":csv(c.getWorker().getName()),c.getCreatedAt()));
    }
    private String csv(String s){return s==null?"":"\""+s.replace("\"","\"\"")+"\"";}
}
