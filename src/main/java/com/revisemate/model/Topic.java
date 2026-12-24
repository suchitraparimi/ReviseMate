
package com.revisemate.model;

public class Topic {

    private int id;
    private int subjectId;
    private String topicName;
    private String difficulty;
    private String importance;
    private double studyHours;
    private String status;

    public Topic(
        int id,
        int subjectId,
        String topicName,
        String difficulty,
        String importance,
        double studyHours,
        String status
    ) {
        this.id = id;
        this.subjectId = subjectId;
        this.topicName = topicName;
        this.difficulty = difficulty;
        this.importance = importance;
        this.studyHours = studyHours;
        this.status = status;
    }

    public Topic(
        int subjectId,
        String topicName,
        String difficulty,
        String importance,
        double studyHours,
        String status
    ) {
        this.subjectId = subjectId;
        this.topicName = topicName;
        this.difficulty = difficulty;
        this.importance = importance;
        this.studyHours = studyHours;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getTopicName() {
        return topicName;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getImportance() {
        return importance;
    }

    public double getStudyHours() {
        return studyHours;
    }

    public String getStatus() {
        return status;
    }

    public void setTopicName(String topicName) {
        this.topicName = topicName;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setImportance(String importance) {
        this.importance = importance;
    }

    public void setStudyHours(double studyHours) {
        this.studyHours = studyHours;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
