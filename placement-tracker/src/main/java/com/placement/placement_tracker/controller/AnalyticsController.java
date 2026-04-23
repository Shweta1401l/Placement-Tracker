package com.placement.placement_tracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.util.*;

@Controller
public class AnalyticsController {

    @Autowired private JobApplicationService jobService;
    @Autowired private PreparationTopicService prepService;
    @Autowired private UserService userService;
    private final ObjectMapper om = new ObjectMapper();

    @GetMapping("/analytics")
    public String analytics(Model model, @AuthenticationPrincipal UserDetails ud) {
        User user = userService.findByEmail(ud.getUsername());

        List<JobApplication>   jobs   = new ArrayList<>();
        List<PreparationTopic> topics = new ArrayList<>();

        try {
            jobs   = jobService.getByUserId(user.getId());
            topics = prepService.getByUserId(user.getId());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // ── Basic stats ──
        long applied   = jobs.stream().filter(j -> "Applied".equals(j.getStatus())).count();
        long interview = jobs.stream().filter(j -> "Interview".equals(j.getStatus())).count();
        long selected  = jobs.stream().filter(j -> "Selected".equals(j.getStatus())).count();
        long rejected  = jobs.stream().filter(j -> "Rejected".equals(j.getStatus())).count();

        // ── Domain-wise completion ──
        Map<String, long[]> dMap = new LinkedHashMap<>();
        for (PreparationTopic t : topics) {
            String cat = t.getCategory() != null ? t.getCategory() : "Other";
            dMap.computeIfAbsent(cat, k -> new long[]{0, 0});
            dMap.get(cat)[1]++;
            if ("Completed".equals(t.getStatus())) dMap.get(cat)[0]++;
        }

        // Build simple lists for Thymeleaf
        List<String>  domainNames = new ArrayList<>();
        List<Integer> domainPcts  = new ArrayList<>();
        List<Long>    domainDone  = new ArrayList<>();
        List<Long>    domainTotal = new ArrayList<>();

        Map<String, Integer> domainPctMap = new LinkedHashMap<>();
        for (Map.Entry<String, long[]> e : dMap.entrySet()) {
            int pct = e.getValue()[1] == 0 ? 0 : (int)(e.getValue()[0] * 100 / e.getValue()[1]);
            domainNames.add(e.getKey());
            domainPcts.add(pct);
            domainDone.add(e.getValue()[0]);
            domainTotal.add(e.getValue()[1]);
            domainPctMap.put(e.getKey(), pct);
        }

        // ── Role Readiness ──
        int appFactor = Math.min(100, jobs.size() * 10);
        int dsa   = domainPctMap.getOrDefault("DSA", 0);
        int java  = domainPctMap.getOrDefault("Java", 0);
        int sql   = domainPctMap.getOrDefault("SQL", 0);
        int ds    = domainPctMap.getOrDefault("Data Science", 0);
        int cloud = domainPctMap.getOrDefault("Cloud Computing", 0);
        int devop = domainPctMap.getOrDefault("DevOps", 0);
        int front = domainPctMap.getOrDefault("Frontend", 0);
        int apt   = domainPctMap.getOrDefault("Aptitude", 0);
        int overall = topics.isEmpty() ? 0 :
                (int)(topics.stream().filter(t -> "Completed".equals(t.getStatus())).count() * 100.0 / topics.size());

        int sdeReadiness    = (int)(dsa * 0.4 + java * 0.3 + appFactor * 0.15 + apt * 0.15);
        int daReadiness     = (int)(ds  * 0.4 + sql  * 0.3 + appFactor * 0.15 + apt * 0.15);
        int devopsReadiness = (int)(devop * 0.45 + cloud * 0.35 + appFactor * 0.2);
        int webReadiness    = (int)(front * 0.5 + sql * 0.2 + appFactor * 0.2 + apt * 0.1);

        // ── Monthly chart data ──
        Map<String, Long> monthlyMap = new LinkedHashMap<>();
        for (JobApplication j : jobs) {
            if (j.getAppliedDate() != null && j.getAppliedDate().length() >= 7) {
                String month = j.getAppliedDate().substring(0, 7);
                monthlyMap.merge(month, 1L, Long::sum);
            }
        }
        List<String> months = new ArrayList<>(monthlyMap.keySet());
        Collections.sort(months);
        List<Long> monthlyCounts = new ArrayList<>();
        months.forEach(m -> monthlyCounts.add(monthlyMap.get(m)));

        try {
            model.addAttribute("monthsJson",       om.writeValueAsString(months));
            model.addAttribute("monthlyCountsJson", om.writeValueAsString(monthlyCounts));
            model.addAttribute("statusData",       om.writeValueAsString(
                    Arrays.asList(applied, interview, selected, rejected)));
        } catch (Exception e) {
            model.addAttribute("monthsJson",       "[]");
            model.addAttribute("monthlyCountsJson","[]");
            model.addAttribute("statusData",       "[0,0,0,0]");
        }

        model.addAttribute("currentUser",      user);
        model.addAttribute("activePage",       "analytics");
        model.addAttribute("totalJobs",        jobs.size());
        model.addAttribute("totalTopics",      topics.size());
        model.addAttribute("applied",          applied);
        model.addAttribute("interview",        interview);
        model.addAttribute("selected",         selected);
        model.addAttribute("rejected",         rejected);
        model.addAttribute("overall",          overall);
        model.addAttribute("domainNames",      domainNames);
        model.addAttribute("domainPcts",       domainPcts);
        model.addAttribute("domainDone",       domainDone);
        model.addAttribute("domainTotal",      domainTotal);
        model.addAttribute("sdeReadiness",     sdeReadiness);
        model.addAttribute("daReadiness",      daReadiness);
        model.addAttribute("devopsReadiness",  devopsReadiness);
        model.addAttribute("webReadiness",     webReadiness);
        return "analytics";
    }
}