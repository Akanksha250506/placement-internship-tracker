package com.placementtracker.backend.service;

import com.placementtracker.backend.dto.*;
import com.placementtracker.backend.entity.*;
import com.placementtracker.backend.exception.InvalidRequestException;
import com.placementtracker.backend.exception.ResourceNotFoundException;
import com.placementtracker.backend.repository.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.stream.Collectors;

@Service @Transactional
public class StudentPortalService {
  private final StudentRepository students; private final DriveRepository drives; private final ApplicationRepository applications;
  private final ApplicationStatusHistoryRepository histories; private final NotificationRepository notifications; private final FileStorageService files;
  public StudentPortalService(StudentRepository students, DriveRepository drives, ApplicationRepository applications, ApplicationStatusHistoryRepository histories, NotificationRepository notifications, FileStorageService files) { this.students=students; this.drives=drives; this.applications=applications; this.histories=histories; this.notifications=notifications; this.files=files; }
  private Student me(String email) { return students.findByUserEmail(email).orElseThrow(() -> new ResourceNotFoundException("Student profile not found")); }
  public StudentResponse profile(String email) { return profileResponse(me(email)); }
  public StudentResponse updateProfile(String email, StudentProfileUpdateRequest r) { Student s=me(email); s.setCgpa(r.cgpa()); s.setBranch(r.branch()); s.setPassingYear(r.passingYear()); s.setSkills(r.skills()); s.setPhone(r.phone()); return profileResponse(s); }
  public StudentResponse resume(String email, MultipartFile file) { Student s=me(email); s.setResumeUrl(files.store(file, "resumes")); return profileResponse(s); }
  @Transactional(readOnly=true) public Resource resumeFile(String email) { String path=me(email).getResumeUrl(); if(path==null) throw new ResourceNotFoundException("Resume not uploaded"); return files.load(path); }
  @Transactional(readOnly=true) public List<DriveResponse> eligible(String email) { Student s=me(email); return drives.findAll().stream().filter(d -> eligible(s,d) && (d.getDeadline()==null || !d.getDeadline().isBefore(LocalDate.now()))).map(d -> new DriveResponse(d.getId(),d.getCompany().getId(),d.getCompany().getName(),d.getRole(),d.getPackageAmount(),d.getEligibilityCriteria(),d.getCgpaCutoff(),d.getBranch(),d.getBacklogLimit(),d.getPassingYear(),d.getJobType(),d.getLocation(),d.getDeadline())).toList(); }
  public StudentApplicationResponse apply(String email, Long driveId) { Student s=me(email); Drive d=drives.findById(driveId).orElseThrow(()->new ResourceNotFoundException("Drive not found: "+driveId)); if(!eligible(s,d) || (d.getDeadline()!=null && d.getDeadline().isBefore(LocalDate.now()))) throw new InvalidRequestException("You are not eligible for this drive"); if(applications.existsByStudentIdAndDriveId(s.getId(),driveId)) throw new InvalidRequestException("You have already applied to this drive"); Application a=new Application(); a.setStudent(s); a.setDrive(d); a.setAppliedDate(LocalDateTime.now()); applications.save(a); return appResponse(a); }
  @Transactional(readOnly=true) public List<StudentApplicationResponse> myApplications(String email) { return applications.findByStudentIdWithDrive(me(email).getId()).stream().map(this::appResponse).toList(); }
  @Transactional(readOnly=true) public List<ApplicationStatusHistoryResponse> history(String email, Long id) { Application a=owned(email,id); return histories.findByApplicationIdOrderByChangedAtAsc(a.getId()).stream().map(h->new ApplicationStatusHistoryResponse(h.getId(),h.getStatus(),h.getChangedAt(),h.getRemarks())).toList(); }
  @Transactional(readOnly=true) public Resource offer(String email, Long id) { Application a=owned(email,id); if(a.getOfferLetterUrl()==null) throw new ResourceNotFoundException("Offer letter not uploaded"); return files.load(a.getOfferLetterUrl()); }
  @Transactional(readOnly=true) public List<NotificationResponse> notifications(String email) { return notifications.findByStudentIdOrderByCreatedAtDesc(me(email).getId()).stream().map(n->new NotificationResponse(n.getId(),n.getMessage(),n.isRead(),n.getCreatedAt())).toList(); }
  public void read(String email, Long id) { Notification n=notifications.findById(id).orElseThrow(()->new ResourceNotFoundException("Notification not found")); if(!n.getStudent().getId().equals(me(email).getId())) throw new AccessDeniedException("Not your notification"); n.setRead(true); }
  private Application owned(String email, Long id) { Application a=applications.findById(id).orElseThrow(()->new ResourceNotFoundException("Application not found: "+id)); if(!a.getStudent().getId().equals(me(email).getId())) throw new AccessDeniedException("This application does not belong to you"); return a; }
  private boolean eligible(Student s, Drive d) { return s.getCgpa()!=null && d.getCgpaCutoff()!=null && s.getCgpa().compareTo(d.getCgpaCutoff())>=0 && (d.getBranch()==null || d.getBranch().isBlank() || d.getBranch().equalsIgnoreCase("any") || d.getBranch().equalsIgnoreCase(s.getBranch())) && (d.getBacklogLimit()==null || (s.getBacklogs()!=null && s.getBacklogs()<=d.getBacklogLimit())) && (d.getPassingYear()==null || d.getPassingYear().equals(s.getPassingYear())); }
  private StudentResponse profileResponse(Student s) { var u=s.getUser(); return new StudentResponse(s.getId(),u.getId(),u.getName(),u.getEmail(),s.getCgpa(),s.getBranch(),s.getResumeUrl(),s.getSkills(),s.getPhone(),s.isBlocked(),s.getPassingYear(),s.getBacklogs()); }
  private StudentApplicationResponse appResponse(Application a) { return new StudentApplicationResponse(a.getId(),a.getStatus(),a.getDrive().getRole(),a.getDrive().getCompany().getName(),a.getAppliedDate(),a.getOfferLetterUrl()!=null); }
  @Transactional(readOnly=true)
  public StudentDashboardStatsResponse dashboardStats(String email) {
    Student s = me(email);
    List<Application> apps = applications.findByStudentIdWithDrive(s.getId());
    int total = apps.size();
    var summary = apps.stream().collect(Collectors.groupingBy(Application::getStatus, Collectors.counting()));
    LocalDate now = LocalDate.now();
    LocalDate soon = now.plusDays(14);
    long upcoming = drives.findAll().stream()
        .filter(d -> eligible(s, d))
        .filter(d -> d.getDeadline() != null && !d.getDeadline().isBefore(now) && !d.getDeadline().isAfter(soon))
        .count();
    return new StudentDashboardStatsResponse(total, (int) upcoming, summary);
  }
  
}
