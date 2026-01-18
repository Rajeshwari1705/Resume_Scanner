package com.resume.resume_scanner.repository;

import com.resume.resume_scanner.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

}
