
package com.revisemate.model;

import java.time.LocalDate;

public class Exam {

    private int id;
    private int subjectId;
    private String examName;
    private LocalDate examDate;

    public Exam(
        int id,
        int subjectId,
        String examName,
        LocalDate examDate
    ) {
        this.id = id;
        this.subjectId = subjectId;
        this.examName = examName;
        this.examDate = examDate;
    }

    public Exam(
        int subjectId,
        String examName,
        LocalDate examDate
    ) {
        this.subjectId = subjectId;
        this.examName = examName;
        this.examDate = examDate;
    }

    public int getId() {
        return id;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getExamName() {
        return examName;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public long getDaysRemaining() {
        return LocalDate.now().until(examDate).getDays();
    }
}
