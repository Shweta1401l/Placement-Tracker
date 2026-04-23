package com.placement.placement_tracker.controller;

import com.placement.placement_tracker.model.JobApplication;
import com.placement.placement_tracker.model.PreparationTopic;
import com.placement.placement_tracker.model.User;
import com.placement.placement_tracker.service.JobApplicationService;
import com.placement.placement_tracker.service.PreparationTopicService;
import com.placement.placement_tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    @Autowired private JobApplicationService jobService;
    @Autowired private PreparationTopicService prepService;
    @Autowired private UserService userService;

    @GetMapping("/home")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());

        List<PreparationTopic> focusTopics   = new ArrayList<>();
        List<JobApplication>  upcoming       = new ArrayList<>();
        int totalJobs = 0, totalTopics = 0, completedTopics = 0, progressPct = 0;

        try {
            List<JobApplication>   jobs    = jobService.getByUserId(user.getId());
            List<PreparationTopic> topics  = prepService.getByUserId(user.getId());

            totalJobs      = jobs.size();
            totalTopics    = topics.size();
            completedTopics = (int) topics.stream()
                    .filter(t -> "Completed".equals(t.getStatus())).count();
            progressPct = totalTopics == 0 ? 0 : (int)(completedTopics * 100.0 / totalTopics);

            // Today's focus: InProgress first, then Pending — max 3
            List<PreparationTopic> inProg = topics.stream()
                    .filter(t -> "InProgress".equals(t.getStatus()))
                    .limit(3).collect(Collectors.toList());
            if (inProg.size() < 3) {
                topics.stream()
                        .filter(t -> "Pending".equals(t.getStatus()))
                        .limit(3 - inProg.size())
                        .forEach(inProg::add);
            }
            focusTopics = inProg;

            // Upcoming interviews within 2 days
            upcoming = jobService.getUpcomingInterviews(user.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }

        int hour = LocalTime.now().getHour();
        String greeting = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        String today = LocalDate.now().toString();

        model.addAttribute("currentUser",        user);
        model.addAttribute("focusTopics",        focusTopics);
        model.addAttribute("upcomingInterviews", upcoming);
        model.addAttribute("totalJobs",          totalJobs);
        model.addAttribute("totalTopics",        totalTopics);
        model.addAttribute("completedTopics",    completedTopics);
        model.addAttribute("progressPct",        progressPct);
        model.addAttribute("greeting",           greeting);
        model.addAttribute("today",              today);
        model.addAttribute("activePage",         "home");
        return "home";
    }
}