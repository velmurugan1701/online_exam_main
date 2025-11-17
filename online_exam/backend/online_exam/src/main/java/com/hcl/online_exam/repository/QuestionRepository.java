package com.hcl.online_exam.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hcl.online_exam.entity.Question;

import java.util.List;
public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExamId(Long examId);
}
