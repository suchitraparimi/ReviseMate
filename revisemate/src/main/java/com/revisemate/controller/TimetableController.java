
package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.*;
import com.revisemate.repository.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.*;

public class TimetableController {

    private final TimetableRepository timetableRepository =
            new TimetableRepository();

    private final TopicRepository topicRepository =
            new TopicRepository();

    private final SubjectRepository subjectRepository =
            new SubjectRepository();

    private final ExamRepository examRepository =
            new ExamRepository();

    private final ObservableList<TimetableEntry> entries =
            FXCollections.observableArrayList();

    public VBox createTimetableScreen() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        Label heading = new Label("Study Timetable");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label subtitle = new Label(
            "Generate your personalised revision plan until your exams."
        );
        subtitle.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        TextField hoursInput = new TextField("3");
        hoursInput.setPromptText("Available study hours per day");
        styleInput(hoursInput);

        Button generateButton = new Button("Generate My Timetable");
        styleButton(generateButton);

        ListView<TimetableEntry> timetableList = new ListView<>();
        timetableList.setItems(entries);
        timetableList.setPrefHeight(350);
        timetableList.setStyle(
            "-fx-control-inner-background: " + ThemeManager.cardBackground() + ";" +
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );

        timetableList.setCellFactory(list -> new ListCell<>() {

            @Override
            protected void updateItem(TimetableEntry entry, boolean empty) {

                super.updateItem(entry, empty);

                setStyle(
                    "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
                    "-fx-text-fill: " + ThemeManager.text() + ";"
                );

                if (empty || entry == null) {
                    setText(null);
                } else {
                    setText(
                        entry.getStudyDate()
                        + " | " + entry.getSubjectName()
                        + " | " + entry.getTopicName()
                        + " | " + entry.getStudyHours() + " hours"
                        + " | " + entry.getStatus()
                    );

                    setTextFill(
                        javafx.scene.paint.Color.web(ThemeManager.text())
                    );
                }
            }
        });

        generateButton.setOnAction(event ->
            generateTimetable(hoursInput)
        );

        Button refreshButton =
                new Button("Refresh / Regenerate Timetable");

        styleButton(refreshButton);

        refreshButton.setOnAction(event ->
            generateTimetable(hoursInput)
        );

        Label statusHeading = new Label("Update Study Session");

        statusHeading.setStyle(
            "-fx-font-size: 19px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label selectionLabel = new Label(
            "Select a session from your timetable first."
        );

        selectionLabel.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        ComboBox<String> statusInput = new ComboBox<>();

        statusInput.getItems().addAll(
            "Not Started",
            "In Progress",
            "Completed"
        );

        statusInput.setValue("Not Started");
        statusInput.setMaxWidth(Double.MAX_VALUE);

        styleComboBox(statusInput);

        statusInput.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setTextFill(
                    javafx.scene.paint.Color.web(ThemeManager.text())
                );
                setStyle(
                    "-fx-background-color: " + ThemeManager.cardBackground() + ";"
                );
            }
        });

        statusInput.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setTextFill(
                    javafx.scene.paint.Color.web(ThemeManager.text())
                );
            }
        });

        Button updateButton = new Button("Save Session Status");
        styleButton(updateButton);

        updateButton.setOnAction(event -> {

            TimetableEntry selected =
                timetableList.getSelectionModel().getSelectedItem();

            if (selected == null) {
                showMessage("Please select a study session first.");
                return;
            }

            String newStatus = statusInput.getValue();

            if (newStatus == null) {
                showMessage("Please select a status.");
                return;
            }

            boolean updated = timetableRepository.updateEntryStatus(
                selected.getId(),
                newStatus
            );

            if (updated) {

                topicRepository.updateTopicStatus(
                    selected.getTopicId(),
                    newStatus
                );

                selected.setStatus(newStatus);

                loadEntries();

                timetableList.refresh();

                showMessage(
                    "Study session and topic status saved successfully!"
                );

            } else {

                showMessage(
                    "Status could not be saved. Please check the console."
                );
            }
        });

        timetableList.getSelectionModel()
            .selectedItemProperty()
            .addListener((observable, oldEntry, newEntry) -> {

                if (newEntry != null) {

                    selectionLabel.setText(
                        "Selected: " + newEntry.getTopicName()
                    );

                    statusInput.setValue(newEntry.getStatus());
                }
            });

        Label hoursLabel = createLabel("Available Study Hours Per Day");
        Label timetableLabel = createLabel("Your Generated Timetable");
        Label completionLabel = createLabel("Select Completion Status");

        layout.getChildren().addAll(
            heading,
            subtitle,
            hoursLabel,
            hoursInput,
            generateButton,
            timetableLabel,
            timetableList,
            refreshButton,
            statusHeading,
            selectionLabel,
            completionLabel,
            statusInput,
            updateButton
        );

        loadEntries();

        return layout;
    }

    // Generate timetable
    private void generateTimetable(TextField hoursInput) {

        double dailyHours;

        try {

            dailyHours = Double.parseDouble(
                hoursInput.getText().trim()
            );

            if (!Double.isFinite(dailyHours) || dailyHours <= 0) {
                showMessage("Enter study hours greater than zero.");
                return;
            }

        } catch (NumberFormatException e) {

            showMessage("Enter a valid number of study hours.");
            return;
        }

        LocalDate today = LocalDate.now();

        List<Exam> upcomingExams = examRepository.getAllExams()
            .stream()
            .filter(exam ->
                !exam.getExamDate().isBefore(today)
            )
            .sorted(Comparator.comparing(Exam::getExamDate))
            .toList();

        if (upcomingExams.isEmpty()) {
            showMessage("Please add an upcoming exam first.");
            return;
        }

        List<Subject> subjects =
                subjectRepository.getAllSubjects();

        Map<Integer, String> subjectNames = new HashMap<>();

        for (Subject subject : subjects) {

            subjectNames.put(
                subject.getId(),
                subject.getSubjectName()
            );
        }

        Map<Integer, LocalDate> examDeadlines = new HashMap<>();

        for (Exam exam : upcomingExams) {

            examDeadlines.merge(
                exam.getSubjectId(),
                exam.getExamDate(),
                (oldDate, newDate) ->
                    oldDate.isBefore(newDate) ? oldDate : newDate
            );
        }

        List<Topic> pendingTopics = new ArrayList<>();

        for (Subject subject : subjects) {

            for (Topic topic :
                    topicRepository.getTopicsBySubject(subject.getId())) {

                if (!"Completed".equalsIgnoreCase(topic.getStatus())
                        && examDeadlines.containsKey(topic.getSubjectId())) {

                    pendingTopics.add(topic);
                }
            }
        }

        if (pendingTopics.isEmpty()) {
            showMessage(
                "No unfinished topics found for your upcoming exams."
            );
            return;
        }

        pendingTopics.sort((a, b) ->
            Integer.compare(priorityScore(b), priorityScore(a))
        );

        timetableRepository.deleteAllEntries();

        Map<LocalDate, Double> dailyLoad = new HashMap<>();

        int scheduledCount = 0;

        for (Topic topic : pendingTopics) {

            LocalDate examDate =
                    examDeadlines.get(topic.getSubjectId());

            double remainingHours = topic.getStudyHours();

            LocalDate studyDate = today;

            while (remainingHours > 0 && studyDate.isBefore(examDate)) {

                double usedHours =
                    dailyLoad.getOrDefault(studyDate, 0.0);

                double availableHours = dailyHours - usedHours;

                if (availableHours > 0) {

                    double sessionHours =
                        Math.min(remainingHours, availableHours);

                    String topicStatus = topic.getStatus();

                    TimetableEntry entry = new TimetableEntry(
                        topic.getId(),
                        subjectNames.getOrDefault(
                            topic.getSubjectId(),
                            "Unknown"
                        ),
                        topic.getTopicName(),
                        studyDate,
                        sessionHours,
                        topicStatus
                    );

                    timetableRepository.addEntry(entry);

                    dailyLoad.put(
                        studyDate,
                        usedHours + sessionHours
                    );

                    remainingHours -= sessionHours;
                    scheduledCount++;
                }

                studyDate = studyDate.plusDays(1);
            }
        }

        loadEntries();

        if (scheduledCount == 0) {

            showMessage(
                "No study sessions could be scheduled before your exams."
            );

        } else {

            showMessage(
                "Your timetable has been regenerated using your latest data!"
            );
        }
    }

    // Topic priority
    private int priorityScore(Topic topic) {

        int score = 0;

        switch (topic.getDifficulty()) {
            case "Hard" -> score += 3;
            case "Medium" -> score += 2;
            default -> score += 1;
        }

        switch (topic.getImportance()) {
            case "High" -> score += 3;
            case "Medium" -> score += 2;
            default -> score += 1;
        }

        return score;
    }

    // Reload saved timetable entries
    private void loadEntries() {

        entries.setAll(
            timetableRepository.getAllEntries()
        );
    }

    // Theme-aware labels
    private Label createLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        return label;
    }

    // Theme-aware text fields
    private void styleInput(TextField input) {

        input.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " + ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-prompt-text-fill: " + ThemeManager.mutedText() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-background-radius: 7;" +
            "-fx-border-radius: 7;"
        );
    }

    // Theme-aware ComboBox
    private void styleComboBox(ComboBox<String> comboBox) {

        comboBox.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " + ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );
    }

    // Theme-aware buttons
    private void styleButton(Button button) {

        button.setStyle(
            "-fx-background-color: " + ThemeManager.button() + ";" +
            "-fx-text-fill: " + ThemeManager.buttonText() + ";" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 18;" +
            "-fx-cursor: hand;"
        );
    }

    // Alert messages
    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("ReviseMate");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
