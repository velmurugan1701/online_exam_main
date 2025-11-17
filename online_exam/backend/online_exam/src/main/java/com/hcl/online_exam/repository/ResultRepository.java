package com.hcl.online_exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.online_exam.entity.Result;

import java.util.List;
public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByUserId(Long userId);
    List<Result> findByExamId(Long examId);
    //List<Result> findByStudentId(Long studentId);

}
