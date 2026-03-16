package com.group4.javagrader.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/create-assignment")
    public String createAssignment() {
        return "create-assignment";
    }

    @GetMapping("/assignment-detail")
    public String assignmentDetail() {
        return "assignment-detail";
    }

    @GetMapping("/batch-grading")
    public String batchGrading() {
        return "batch-grading";
    }

    @GetMapping("/report")
    public String report() {
        return "report";
    }

    @GetMapping("/plagiarism")
    public String plagiarism() {
        return "plagiarism";
    }

    @GetMapping("/exports")
    public String exports() {
        return "exports";
    }
}
