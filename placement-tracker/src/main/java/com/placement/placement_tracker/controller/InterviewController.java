package com.placement.placement_tracker.controller;

import com.placement.placement_tracker.model.User;
import com.placement.placement_tracker.service.InterviewService;
import com.placement.placement_tracker.service.JobApplicationService;
import com.placement.placement_tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/interview")
public class InterviewController {

    @Autowired private InterviewService interviewService;
    @Autowired private JobApplicationService jobApplicationService;
    @Autowired private UserService userService;

    @GetMapping
    public String page(Model model, @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());
        model.addAttribute("jobs",        jobApplicationService.getByUserId(user.getId()));
        model.addAttribute("currentUser", user);
        model.addAttribute("activePage",  "interview");
        return "interview";
    }

    @PostMapping("/chat")
    @ResponseBody
    public ResponseEntity<Map<String, String>> chat(
            @RequestBody Map<String, Object> payload) {
        try {
            String company = (String) payload.get("company");
            String role    = (String) payload.get("role");
            @SuppressWarnings("unchecked")
            List<Map<String, String>> messages = (List<Map<String, String>>) payload.get("messages");
            String reply = interviewService.chat(company, role, messages);
            return ResponseEntity.ok(Map.of("reply", reply));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("error", e.getMessage()));
        }
    }
}