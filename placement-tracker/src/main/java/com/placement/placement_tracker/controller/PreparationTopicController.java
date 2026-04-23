package com.placement.placement_tracker.controller;

import com.placement.placement_tracker.model.PreparationTopic;
import com.placement.placement_tracker.model.User;
import com.placement.placement_tracker.service.PreparationTopicService;
import com.placement.placement_tracker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/prep")
public class PreparationTopicController {

    @Autowired private PreparationTopicService prepService;
    @Autowired private UserService userService;

    private static final Map<String, List<String[]>> DOMAIN_TOPICS = new LinkedHashMap<>();

    static {
        DOMAIN_TOPICS.put("DSA", Arrays.asList(
                new String[]{"Arrays & Strings","DSA"}, new String[]{"Linked Lists","DSA"},
                new String[]{"Stacks & Queues","DSA"}, new String[]{"Trees & Binary Trees","DSA"},
                new String[]{"Graphs (BFS & DFS)","DSA"}, new String[]{"Dynamic Programming","DSA"},
                new String[]{"Sorting Algorithms","DSA"}, new String[]{"Binary Search","DSA"},
                new String[]{"Hashing & HashMaps","DSA"}, new String[]{"Recursion & Backtracking","DSA"},
                new String[]{"Greedy Algorithms","DSA"}, new String[]{"Bit Manipulation","DSA"}
        ));
        DOMAIN_TOPICS.put("Data Science", Arrays.asList(
                new String[]{"Python Basics & Libraries","Data Science"},
                new String[]{"Statistics & Probability","Data Science"},
                new String[]{"Pandas & NumPy","Data Science"},
                new String[]{"Data Cleaning & EDA","Data Science"},
                new String[]{"Data Visualization","Data Science"},
                new String[]{"Machine Learning Fundamentals","Data Science"},
                new String[]{"Supervised Learning","Data Science"},
                new String[]{"Unsupervised Learning","Data Science"},
                new String[]{"Model Evaluation & Metrics","Data Science"},
                new String[]{"Feature Engineering","Data Science"},
                new String[]{"Deep Learning Basics","Data Science"},
                new String[]{"SQL for Data Science","Data Science"}
        ));
        DOMAIN_TOPICS.put("Cloud Computing", Arrays.asList(
                new String[]{"Cloud Fundamentals (IaaS/PaaS/SaaS)","Cloud Computing"},
                new String[]{"AWS Core Services (EC2, S3, RDS)","Cloud Computing"},
                new String[]{"Azure Fundamentals","Cloud Computing"},
                new String[]{"Google Cloud Platform Basics","Cloud Computing"},
                new String[]{"Docker & Containerization","Cloud Computing"},
                new String[]{"Kubernetes Basics","Cloud Computing"},
                new String[]{"Serverless Computing","Cloud Computing"},
                new String[]{"Cloud Security & IAM","Cloud Computing"},
                new String[]{"CI/CD Pipelines","Cloud Computing"},
                new String[]{"Cloud Networking (VPC, Subnets)","Cloud Computing"}
        ));
        DOMAIN_TOPICS.put("DevOps", Arrays.asList(
                new String[]{"Linux Commands & Shell Scripting","DevOps"},
                new String[]{"Git & Version Control","DevOps"},
                new String[]{"Docker","DevOps"}, new String[]{"Kubernetes","DevOps"},
                new String[]{"Jenkins & CI/CD","DevOps"}, new String[]{"Ansible","DevOps"},
                new String[]{"Terraform","DevOps"}, new String[]{"Monitoring (Prometheus, Grafana)","DevOps"},
                new String[]{"Nginx & Web Servers","DevOps"}, new String[]{"DevOps Culture & Agile","DevOps"}
        ));
        DOMAIN_TOPICS.put("Java", Arrays.asList(
                new String[]{"OOPs Concepts","Java"}, new String[]{"Java Collections Framework","Java"},
                new String[]{"Exception Handling","Java"}, new String[]{"Multithreading & Concurrency","Java"},
                new String[]{"Java 8 Features (Streams, Lambda)","Java"},
                new String[]{"Spring Boot Basics","Java"}, new String[]{"Spring MVC & REST APIs","Java"},
                new String[]{"Hibernate & JPA","Java"}, new String[]{"Design Patterns","Java"},
                new String[]{"Unit Testing (JUnit)","Java"}
        ));
        DOMAIN_TOPICS.put("Web Development", Arrays.asList(
                new String[]{"HTML5 & Semantic Tags",        "Web Development"},
                new String[]{"CSS3 & Flexbox/Grid",          "Web Development"},
                new String[]{"JavaScript Fundamentals",      "Web Development"},
                new String[]{"DOM Manipulation & Events",    "Web Development"},
                new String[]{"React.js Basics",              "Web Development"},
                new String[]{"REST API Integration",         "Web Development"},
                new String[]{"Node.js & Express Basics",     "Web Development"},
                new String[]{"Responsive Design",            "Web Development"},
                new String[]{"TypeScript Basics",            "Web Development"},
                new String[]{"Git & GitHub",                 "Web Development"}
        ));

        DOMAIN_TOPICS.put("SQL & Databases", Arrays.asList(
                new String[]{"SELECT, WHERE, ORDER BY","SQL"},
                new String[]{"JOINs (INNER, LEFT, RIGHT, FULL)","SQL"},
                new String[]{"GROUP BY & Aggregate Functions","SQL"},
                new String[]{"Subqueries & Nested Queries","SQL"},
                new String[]{"Indexes & Performance","SQL"},
                new String[]{"Normalization (1NF, 2NF, 3NF)","SQL"},
                new String[]{"Stored Procedures & Functions","SQL"},
                new String[]{"Transactions & ACID Properties","SQL"},
                new String[]{"NoSQL Basics (MongoDB)","SQL"},
                new String[]{"Database Design & ER Diagrams","SQL"}
        ));
        DOMAIN_TOPICS.put("Aptitude", Arrays.asList(
                new String[]{"Number System",                "Aptitude"},
                new String[]{"Percentages & Profit/Loss",    "Aptitude"},
                new String[]{"Time, Speed & Distance",       "Aptitude"},
                new String[]{"Time & Work",                  "Aptitude"},
                new String[]{"Permutations & Combinations",  "Aptitude"},
                new String[]{"Probability",                  "Aptitude"},
                new String[]{"Logical Reasoning",            "Aptitude"},
                new String[]{"DataInterpretation",          "Aptitude"}
        ));
    }

    private User getAuthUser(UserDetails ud) {
        return userService.findByEmail(ud.getUsername());
    }

    @GetMapping
    public String list(@RequestParam(required = false) String domain,
                       Model model, @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        List<PreparationTopic> allTopics = prepService.getByUserId(user.getId());

        // Filter by domain
        List<PreparationTopic> topics;
        if (domain != null && !domain.isBlank()) {
            topics = allTopics.stream()
                    .filter(t -> domain.equals(t.getCategory()))
                    .collect(Collectors.toList());
        } else {
            topics = new ArrayList<>(); // show nothing until domain selected
        }

        long completed  = topics.stream().filter(t -> "Completed".equals(t.getStatus())).count();
        long inProgress = topics.stream().filter(t -> "InProgress".equals(t.getStatus())).count();
        long pending    = topics.stream().filter(t -> "Pending".equals(t.getStatus())).count();
        int  pct        = topics.isEmpty() ? 0 : (int)(completed * 100 / topics.size());

        // User's existing domains (for tab highlighting)
        Set<String> userDomainSet = new LinkedHashSet<>();
        for (PreparationTopic t : allTopics) {
            if (t.getCategory() != null) userDomainSet.add(t.getCategory());
        }

        model.addAttribute("topics",          topics);
        model.addAttribute("selectedDomain",  domain != null ? domain : "");
        model.addAttribute("domainList",      new ArrayList<>(DOMAIN_TOPICS.keySet()));
        model.addAttribute("userDomains",     new ArrayList<>(userDomainSet));
        model.addAttribute("completedCount",  completed);
        model.addAttribute("inProgressCount", inProgress);
        model.addAttribute("pendingCount",    pending);
        model.addAttribute("progressPct",     pct);
        model.addAttribute("activePage",      "prep");
        model.addAttribute("currentUser",     user);
        return "index";
    }

    @PostMapping("/add")
    public String add(@ModelAttribute PreparationTopic topic,
                      @AuthenticationPrincipal UserDetails ud) {
        topic.setUser(getAuthUser(ud));
        prepService.saveTopic(topic);
        String domain = topic.getCategory();
        return "redirect:/prep?domain=" + (domain != null ? domain : "");
    }

    @PostMapping("/load-domain")
    public String loadDomain(@RequestParam String domain,
                             @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        List<String[]> domainTopics = DOMAIN_TOPICS.get(domain);
        if (domainTopics == null) return "redirect:/prep";

        List<PreparationTopic> existing = prepService.getByUserId(user.getId());
        Set<String> existingNames = new HashSet<>();
        existing.forEach(t -> existingNames.add(t.getTopicName().toLowerCase()));

        for (String[] t : domainTopics) {
            if (!existingNames.contains(t[0].toLowerCase())) {
                PreparationTopic topic = new PreparationTopic();
                topic.setTopicName(t[0]);
                topic.setCategory(t[1]);
                topic.setStatus("Pending");
                topic.setUser(user);
                prepService.saveTopic(topic);
            }
        }
        return "redirect:/prep?domain=" + domain;
    }

    @GetMapping("/complete/{id}")
    public String complete(@PathVariable Long id,
                           @RequestParam(required = false) String domain,
                           @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        prepService.getByUserId(user.getId()).stream()
                .filter(t -> t.getId().equals(id)).findFirst()
                .ifPresent(t -> prepService.updateStatus(id, "Completed"));
        return "redirect:/prep?domain=" + (domain != null ? domain : "");
    }

    @GetMapping("/inprogress/{id}")
    public String inProgress(@PathVariable Long id,
                             @RequestParam(required = false) String domain,
                             @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        prepService.getByUserId(user.getId()).stream()
                .filter(t -> t.getId().equals(id)).findFirst()
                .ifPresent(t -> prepService.updateStatus(id, "InProgress"));
        return "redirect:/prep?domain=" + (domain != null ? domain : "");
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam(required = false) String domain,
                         @AuthenticationPrincipal UserDetails ud) {
        User user = getAuthUser(ud);
        prepService.getByUserId(user.getId()).stream()
                .filter(t -> t.getId().equals(id)).findFirst()
                .ifPresent(t -> prepService.deleteTopic(id));
        return "redirect:/prep?domain=" + (domain != null ? domain : "");
    }
}