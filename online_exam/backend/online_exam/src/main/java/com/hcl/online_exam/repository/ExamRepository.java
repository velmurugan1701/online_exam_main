package com.hcl.online_exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.online_exam.entity.Exam;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByUserId(Long userId);
    List<Exam> findByStudents_Id(Long studentId); 
}
