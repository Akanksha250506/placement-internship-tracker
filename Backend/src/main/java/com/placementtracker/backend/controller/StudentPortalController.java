package com.placementtracker.backend.controller;
import com.placementtracker.backend.dto.*;
import com.placementtracker.backend.service.StudentPortalService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController @RequestMapping("/api/student")
public class StudentPortalController {
 private final StudentPortalService service; public StudentPortalController(StudentPortalService service){this.service=service;} private String me(Authentication a){return a.getName();}
 @GetMapping("/profile") StudentResponse profile(Authentication a){return service.profile(me(a));}
 @PutMapping("/profile") StudentResponse update(Authentication a,@Valid @RequestBody StudentProfileUpdateRequest r){return service.updateProfile(me(a),r);}
 @PostMapping(value="/resume",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) StudentResponse resume(Authentication a,@RequestParam("file") MultipartFile f){return service.resume(me(a),f);}
 @GetMapping("/resume") ResponseEntity<Resource> resumeFile(Authentication a){return download(service.resumeFile(me(a)),"resume.pdf");}
 @GetMapping("/drives/eligible") List<DriveResponse> eligible(Authentication a){return service.eligible(me(a));}
 @PostMapping("/apply/{driveId}") StudentApplicationResponse apply(Authentication a,@PathVariable Long driveId){return service.apply(me(a),driveId);}
 @GetMapping("/applications") List<StudentApplicationResponse> applications(Authentication a){return service.myApplications(me(a));}
 @GetMapping("/applications/{id}/history") List<ApplicationStatusHistoryResponse> history(Authentication a,@PathVariable Long id){return service.history(me(a),id);}
 @GetMapping("/applications/{id}/offer-letter") ResponseEntity<Resource> offer(Authentication a,@PathVariable Long id){return download(service.offer(me(a),id),"offer-letter.pdf");}
 @GetMapping("/notifications") List<NotificationResponse> notifications(Authentication a){return service.notifications(me(a));}
 @PutMapping("/notifications/{id}/read") ResponseEntity<Void> read(Authentication a,@PathVariable Long id){service.read(me(a),id);return ResponseEntity.noContent().build();}
 private ResponseEntity<Resource> download(Resource r,String name){return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+name+"\"").body(r);}
  @GetMapping("/dashboard/stats") StudentDashboardStatsResponse dashboardStats(Authentication a){return service.dashboardStats(me(a));}
}
