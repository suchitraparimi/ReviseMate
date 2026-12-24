
package com.revisemate.model;

import java.time.LocalDate;

public class TimetableEntry {

    private int id;
    private int topicId;
    private String subjectName;
    private String topicName;
    private LocalDate studyDate;
    private double studyHours;
    private String status;

    public TimetableEntry(
        int id,
        int topicId,
        String subjectName,
        String topicName,
        LocalDate studyDate,
        double studyHours,
        String status
    ) {
        this.id = id;
        this.topicId = topicId;
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.studyDate = studyDate;
        this.studyHours = studyHours;
        this.status = status;
    }

    public TimetableEntry(
        int topicId,
        String subjectName,
        String topicName,
        LocalDate studyDate,
        double studyHours,
        String status
    ) {
        this(0, topicId, subjectName, topicName,
             studyDate, studyHours, status);
    }

    public int getId() {
        return id;
    }

    public int getTopicId() {
        return topicId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getTopicName() {
        return topicName;
    }

    public LocalDate getStudyDate() {
        return studyDate;
    }

    public double getStudyHours() {
        return studyHours;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
