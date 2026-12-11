package com.civicconnect.controller;

import com.civicconnect.dto.Dtos.*;
import com.civicconnect.security.UserPrincipal;
import com.civicconnect.service.ComplaintService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.lang.NonNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController @RequestMapping("/api/complaints")
public class ComplaintController {
    private final ComplaintService service;
    public ComplaintController(ComplaintService service){this.service=service;}
    @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<ComplaintDto> create(@RequestPart("complaint") @Valid ComplaintRequest request,
      @RequestPart(value="image",required=false)MultipartFile image,@AuthenticationPrincipal UserPrincipal p)throws Exception{
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request,image,p.user()));
    }
    @GetMapping("/{id}") public ComplaintDto get(@PathVariable @NonNull Long id,@AuthenticationPrincipal UserPrincipal p){return service.get(id,p.user());}
    @GetMapping("/mine") @PreAuthorize("hasRole('CITIZEN')")
    public Object mine(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,
      @RequestParam(defaultValue="newest")String sort,@AuthenticationPrincipal UserPrincipal p){return service.mine(p.user(),page,size,sort);}
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','WORKER')")
    public Object search(@RequestParam(required=false)String status,@RequestParam(required=false)String priority,
      @RequestParam(required=false)Long categoryId,@RequestParam(required=false)String search,
      @RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="newest")String sort){return service.search(status,priority,categoryId,search,page,size,sort);}
    @PatchMapping("/{id}/status") @PreAuthorize("hasAnyRole('ADMIN','WORKER')")
    public ComplaintDto status(@PathVariable @NonNull Long id,@Valid @RequestBody UpdateStatusRequest r,@AuthenticationPrincipal UserPrincipal p)throws Exception{return service.updateStatus(id,r,r.remarks(),p.user());}
    @PatchMapping("/{id}/assign") @PreAuthorize("hasRole('ADMIN')")
    public ComplaintDto assign(@PathVariable @NonNull Long id,@Valid @RequestBody AssignRequest r,@AuthenticationPrincipal UserPrincipal p){return service.assign(id,r,p.user());}
    @PatchMapping(value="/{id}/progress",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) @PreAuthorize("hasRole('WORKER')")
    public ComplaintDto progress(@PathVariable @NonNull Long id,@RequestParam(required=false)String remarks,
      @RequestPart(value="resolutionImage",required=false)MultipartFile image,@AuthenticationPrincipal UserPrincipal p)throws Exception{return service.progress(id,image,remarks,p.user());}
    @PostMapping("/{id}/feedback") @PreAuthorize("hasRole('CITIZEN')")
    public ResponseEntity<Void> feedback(@PathVariable @NonNull Long id,@Valid @RequestBody FeedbackRequest r,@AuthenticationPrincipal UserPrincipal p){service.feedback(id,r,p.user());return ResponseEntity.status(HttpStatus.CREATED).build();}
    @GetMapping("/assigned") @PreAuthorize("hasRole('WORKER')")
    public Object assigned(@AuthenticationPrincipal UserPrincipal p){return service.assigned(p.user());}
}
