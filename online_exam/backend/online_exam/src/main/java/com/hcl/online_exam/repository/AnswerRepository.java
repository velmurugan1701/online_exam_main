package com.hcl.online_exam.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.online_exam.entity.Answer;

public interface AnswerRepository extends JpaRepository<Answer, Long> {
    List<Answer> findByUserIdAndExamId(Long userId, Long examId);
}
