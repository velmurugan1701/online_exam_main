package com.hcl.online_exam.payload;


import java.util.List;
import com.hcl.online_exam.entity.Exam;

public class ExamRequest {
    private Exam exam;
    private List<Long> studentIds;

    public Exam getExam() { return exam; }
    public void setExam(Exam exam) { this.exam = exam; }

    public List<Long> getStudentIds() { return studentIds; }
    public void setStudentIds(List<Long> studentIds) { this.studentIds = studentIds; }
}

