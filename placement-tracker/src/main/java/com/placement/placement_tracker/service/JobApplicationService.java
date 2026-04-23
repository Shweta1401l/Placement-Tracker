package com.placement.placement_tracker.service;

import com.placement.placement_tracker.model.JobApplication;
import com.placement.placement_tracker.repository.JobApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository jobApplicationRepository;

    public List<JobApplication> getByUserId(Long userId) {
        return jobApplicationRepository.findByUserId(userId);
    }

    public List<JobApplication> getAllApplications() {
        return jobApplicationRepository.findAll();
    }

    public Optional<JobApplication> getById(Long id) {
        return jobApplicationRepository.findById(id);
    }

    public JobApplication saveApplication(JobApplication job) {
        return jobApplicationRepository.save(job);
    }

    public JobApplication updateApplication(Long id, JobApplication updated) {
        JobApplication e = jobApplicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found: " + id));
        e.setCompanyName(updated.getCompanyName());
        e.setRole(updated.getRole());
        e.setStatus(updated.getStatus());
        e.setAppliedDate(updated.getAppliedDate());
        e.setInterviewDate(updated.getInterviewDate());
        e.setNotes(updated.getNotes());
        return jobApplicationRepository.save(e);
    }

    public void deleteApplication(Long id) {
        jobApplicationRepository.deleteById(id);
    }

    public List<JobApplication> getUpcomingInterviews(Long userId) {
        List<JobApplication> all = getByUserId(userId);
        LocalDate today = LocalDate.now();
        LocalDate limit = today.plusDays(2);
        List<JobApplication> upcoming = new ArrayList<>();
        for (JobApplication j : all) {
            if (j.getInterviewDate() != null && !j.getInterviewDate().isBlank()) {
                try {
                    LocalDate d = LocalDate.parse(j.getInterviewDate());
                    if (!d.isBefore(today) && !d.isAfter(limit)) {
                        upcoming.add(j);
                    }
                } catch (Exception ignored) {}
            }
        }
        return upcoming;
    }
}