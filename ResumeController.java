package com.resume.resume_scanner.controller;

import com.resume.resume_scanner.model.Resume;
import com.resume.resume_scanner.repository.ResumeRepository;
import com.resume.resume_scanner.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.File;

@Controller
public class ResumeController {
    @Autowired
    ResumeService service;

    @Autowired
    ResumeRepository repository;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @PostMapping("/upload")
    public String upload(@RequestParam("resume") MultipartFile file, Model model) throws Exception {

        // 1️⃣ Create uploads directory safely
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 2️⃣ Clean file name
        String fileName = file.getOriginalFilename().replaceAll("\\s+", "_");

        // 3️⃣ Save file
        File savedFile = new File(uploadDir + File.separator + fileName);
        file.transferTo(savedFile);

        // 4️⃣ Resume processing
        String text = service.readResume(savedFile);
        String email = service.extractEmail(text);
        String phone = service.extractPhone(text);
        double score = service.skillMatch(text);
        String status = score >= 60 ? "Selected" : "Not Selected";

        // 5️⃣ Save to DB
        Resume r = new Resume();
        r.setEmail(email);
        r.setPhone(phone);
        r.setScore(score);
        r.setStatus(status);
        repository.save(r);

        // 6️⃣ Send result to UI
        model.addAttribute("email", email);
        model.addAttribute("phone", phone);
        model.addAttribute("score", score);
        model.addAttribute("status", status);

        return "result";
    }

}
