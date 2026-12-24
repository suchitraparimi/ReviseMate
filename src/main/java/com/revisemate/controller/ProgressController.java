
package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.Subject;
import com.revisemate.model.Topic;
import com.revisemate.repository.SubjectRepository;
import com.revisemate.repository.TopicRepository;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

public class ProgressController {

    private final SubjectRepository subjectRepository =
            new SubjectRepository();

    private final TopicRepository topicRepository =
            new TopicRepository();

    public VBox createProgressScreen() {

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        Label heading = new Label("Progress Tracker");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label subtitle = new Label(
            "Track your learning progress and celebrate your achievements."
        );
        subtitle.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        List<Subject> subjects = subjectRepository.getAllSubjects();

        int totalTopics = 0;
        int completedTopics = 0;
        int inProgressTopics = 0;

        for (Subject subject : subjects) {
            List<Topic> topics =
                    topicRepository.getTopicsBySubject(subject.getId());

            totalTopics += topics.size();

            for (Topic topic : topics) {
                if ("Completed".equalsIgnoreCase(topic.getStatus())) {
                    completedTopics++;
                } else if ("In Progress".equalsIgnoreCase(topic.getStatus())) {
                    inProgressTopics++;
                }
            }
        }

        double overallPercentage = totalTopics == 0
                ? 0
                : (completedTopics * 100.0 / totalTopics);

        VBox overallCard = new VBox(12);
        overallCard.setPadding(new Insets(20));
        overallCard.setStyle(cardStyle());

        Label overallTitle = new Label("Overall Progress");
        overallTitle.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label percentageLabel = new Label(
            String.format("%.1f%%", overallPercentage)
        );
        percentageLabel.setStyle(
            "-fx-font-size: 32px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        ProgressBar overallBar = new ProgressBar(
            overallPercentage / 100.0
        );
        overallBar.setMaxWidth(Double.MAX_VALUE);
        styleProgressBar(overallBar);

        Label topicCount = new Label(
            completedTopics + " completed out of " +
            totalTopics + " topics"
        );
        topicCount.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        overallCard.getChildren().addAll(
            overallTitle,
            percentageLabel,
            overallBar,
            topicCount
        );

        HBox statsContainer = new HBox(15);

        VBox completedCard = createStatCard(
            "Completed Topics",
            String.valueOf(completedTopics)
        );

        VBox inProgressCard = createStatCard(
            "In Progress",
            String.valueOf(inProgressTopics)
        );

        VBox remainingCard = createStatCard(
            "Not Started",
            String.valueOf(totalTopics - completedTopics - inProgressTopics)
        );

        statsContainer.getChildren().addAll(
            completedCard,
            inProgressCard,
            remainingCard
        );

        Label subjectHeading = new Label("Subject-wise Progress");
        subjectHeading.setStyle(
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        VBox subjectProgressContainer = new VBox(15);

        for (Subject subject : subjects) {

            List<Topic> topics =
                    topicRepository.getTopicsBySubject(subject.getId());

            int subjectTotal = topics.size();
            int subjectCompleted = 0;

            for (Topic topic : topics) {
                if ("Completed".equalsIgnoreCase(topic.getStatus())) {
                    subjectCompleted++;
                }
            }

            double percentage = subjectTotal == 0
                    ? 0
                    : (subjectCompleted * 100.0 / subjectTotal);

            VBox subjectCard = new VBox(10);
            subjectCard.setPadding(new Insets(18));
            subjectCard.setStyle(cardStyle());

            Label subjectName = new Label(subject.getSubjectName());
            subjectName.setStyle(
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + ThemeManager.text() + ";"
            );

            Label details = new Label(
                subjectCompleted + " of " + subjectTotal +
                " topics completed"
            );
            details.setStyle(
                "-fx-text-fill: " + ThemeManager.mutedText() + ";"
            );

            ProgressBar progressBar =
                    new ProgressBar(percentage / 100.0);

            progressBar.setMaxWidth(Double.MAX_VALUE);
            styleProgressBar(progressBar);

            Label percentLabel = new Label(
                String.format("%.1f%%", percentage)
            );
            percentLabel.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + ThemeManager.text() + ";"
            );

            HBox progressRow = new HBox(10);
            HBox.setHgrow(progressBar, Priority.ALWAYS);

            progressRow.getChildren().addAll(
                progressBar,
                percentLabel
            );

            subjectCard.getChildren().addAll(
                subjectName,
                details,
                progressRow
            );

            subjectProgressContainer.getChildren().add(subjectCard);
        }

        if (subjects.isEmpty()) {
            Label emptyLabel = new Label(
                "No subjects available. Add subjects to track your progress."
            );
            emptyLabel.setStyle(
                "-fx-text-fill: " + ThemeManager.mutedText() + ";"
            );
            subjectProgressContainer.getChildren().add(emptyLabel);
        }

        layout.getChildren().addAll(
            heading,
            subtitle,
            overallCard,
            statsContainer,
            subjectHeading,
            subjectProgressContainer
        );

        return layout;
    }

    private VBox createStatCard(String title, String value) {

        VBox card = new VBox(10);
        card.setPadding(new Insets(18));
        card.setStyle(cardStyle());
        card.setMaxWidth(Double.MAX_VALUE);

        Label titleLabel = new Label(title);
        titleLabel.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-font-size: 25px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        card.getChildren().addAll(titleLabel, valueLabel);

        return card;
    }

    private void styleProgressBar(ProgressBar bar) {
        bar.setStyle(
            "-fx-accent: " + ThemeManager.accent() + ";"
        );
    }

    private String cardStyle() {
        return
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-border-radius: 12;";
    }
}
