package com.placement.placement_tracker.controller;

import com.placement.placement_tracker.model.JobApplication;
import com.placement.placement_tracker.model.User;
import com.placement.placement_tracker.service.JobApplicationService;
import com.placement.placement_tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.*;
import java.util.List;

@Controller
@RequestMapping("/jobs")
public class JobApplicationController {

    @Autowired private JobApplicationService jobService;
    @Autowired private UserService userService;

    @Value("${resume.upload.dir:uploads/resumes}")
    private String uploadDir;

    private User getAuthUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername());
    }

    private void populateModel(Model model, User user) {
        List<JobApplication> jobs     = jobService.getByUserId(user.getId());
        List<JobApplication> upcoming = jobService.getUpcomingInterviews(user.getId());
        model.addAttribute("jobs",               jobs);
        model.addAttribute("upcomingInterviews", upcoming);
        model.addAttribute("interviewCount",     jobs.stream().filter(j -> "Interview".equals(j.getStatus())).count());
        model.addAttribute("selectedCount",      jobs.stream().filter(j -> "Selected".equals(j.getStatus())).count());
        model.addAttribute("rejectedCount",      jobs.stream().filter(j -> "Rejected".equals(j.getStatus())).count());
        model.addAttribute("activePage",         "jobs");
        model.addAttribute("currentUser",        user);
    }

    @GetMapping
    public String list(Model model, @AuthenticationPrincipal UserDetails ud) {
        populateModel(model, getAuthUser(ud));
        return "index";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute JobApplication job,
                      @AuthenticationPrincipal UserDetails ud) {
        job.setUser(getAuthUser(ud));
        jobService.saveApplication(job);
        return "redirect:/jobs";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model,
                           @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        JobApplication job = jobService.getById(id).orElseThrow();
        if (!job.getUser().getId().equals(user.getId())) return "redirect:/jobs";
        populateModel(model, user);
        model.addAttribute("editJob", job);
        return "index";
    }

    @PostMapping("/edit/{id}")
    public String editSave(@PathVariable Long id, @ModelAttribute JobApplication updated,
                           @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        JobApplication existing = jobService.getById(id).orElseThrow();
        if (!existing.getUser().getId().equals(user.getId())) return "redirect:/jobs";
        jobService.updateApplication(id, updated);
        return "redirect:/jobs";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        jobService.getById(id).ifPresent(job -> {
            if (job.getUser().getId().equals(user.getId()))
                jobService.deleteApplication(id);
        });
        return "redirect:/jobs";
    }

    // ── Resume Upload ──
    @PostMapping("/resume/upload")
    public String uploadResume(@RequestParam("resumeFile") MultipartFile file,
                               @AuthenticationPrincipal UserDetails ud) {
        try {
            User user = getAuthUser(ud);
            String userDir = uploadDir + File.separator + user.getId();
            Files.createDirectories(Paths.get(userDir));
            String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Files.write(Paths.get(userDir + File.separator + filename), file.getBytes());
            userService.updateResumePath(user.getId(), user.getId() + "/" + filename);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/jobs";
    }

    // ── Resume View ──
    @GetMapping("/resume/view")
    public ResponseEntity<Resource> viewResume(@AuthenticationPrincipal UserDetails ud) {
        try {
            User user = getAuthUser(ud);
            if (user.getResumePath() == null) return ResponseEntity.notFound().build();
            Path path = Paths.get(uploadDir + File.separator + user.getResumePath());
            Resource res = new UrlResource(path.toUri());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"resume.pdf\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/pdf")
                    .body(res);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ── Resume Delete ──
    @GetMapping("/resume/delete")
    public String deleteResume(@AuthenticationPrincipal UserDetails ud) {
        try {
            User user = getAuthUser(ud);
            if (user.getResumePath() != null) {
                Files.deleteIfExists(Paths.get(uploadDir + File.separator + user.getResumePath()));
                userService.updateResumePath(user.getId(), null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "redirect:/jobs";
    }
}