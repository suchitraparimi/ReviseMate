
package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.Exam;
import com.revisemate.model.Subject;
import com.revisemate.repository.ExamRepository;
import com.revisemate.repository.SubjectRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class ExamController {

    private final ExamRepository examRepository =
            new ExamRepository();

    private final SubjectRepository subjectRepository =
            new SubjectRepository();

    private final ObservableList<Exam> exams =
            FXCollections.observableArrayList();

    public VBox createExamScreen() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        Label heading = new Label("Exam Management");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label subtitle = new Label(
            "Schedule your exams and keep track of important dates."
        );
        subtitle.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        List<Subject> subjectRecords =
                subjectRepository.getAllSubjects();

        ObservableList<Subject> subjectOptions =
                FXCollections.observableArrayList(subjectRecords);

        ComboBox<Subject> subjectInput = new ComboBox<>();
        subjectInput.setItems(subjectOptions);
        subjectInput.setPromptText("Select subject");
        subjectInput.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(subjectInput);

        subjectInput.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Subject subject, boolean empty) {
                super.updateItem(subject, empty);

                setText(empty || subject == null
                    ? null : subject.getSubjectName());

                setTextFill(Color.web(ThemeManager.text()));
                setStyle(
                    "-fx-background-color: " +
                    ThemeManager.cardBackground() + ";"
                );
            }
        });

        subjectInput.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Subject subject, boolean empty) {
                super.updateItem(subject, empty);

                setText(empty || subject == null
                    ? null : subject.getSubjectName());

                setTextFill(Color.web(ThemeManager.text()));
            }
        });

        TextField examNameInput = new TextField();
        examNameInput.setPromptText("Enter exam name");
        styleInput(examNameInput);

        DatePicker examDateInput = new DatePicker();
        examDateInput.setPromptText("Select exam date");
        examDateInput.setMinWidth(200);
        styleDatePicker(examDateInput);

        Button addButton = new Button("Add Exam");
        styleButton(addButton);

        ListView<Exam> examList = new ListView<>();
        examList.setItems(exams);
        examList.setPrefHeight(300);

        examList.setStyle(
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-background-color: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );

        examList.setCellFactory(list -> new ListCell<Exam>() {

            {
                selectedProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        updateAppearance();
                    }
                );
            }

            @Override
            protected void updateItem(Exam exam, boolean empty) {

                super.updateItem(exam, empty);

                if (empty || exam == null) {
                    setText(null);
                } else {

                    long days = ChronoUnit.DAYS.between(
                        LocalDate.now(),
                        exam.getExamDate()
                    );

                    String countdown;

                    if (days < 0) {
                        countdown = "Exam date passed";
                    } else if (days == 0) {
                        countdown = "Exam is today!";
                    } else {
                        countdown = days + " days remaining";
                    }

                    String subjectName = subjectRepository
                        .getAllSubjects()
                        .stream()
                        .filter(s -> s.getId() == exam.getSubjectId())
                        .map(Subject::getSubjectName)
                        .findFirst()
                        .orElse("Unknown subject");

                    setText(
                        exam.getExamName()
                        + " | " + subjectName
                        + " | " + exam.getExamDate()
                        + " | " + countdown
                    );
                }

                updateAppearance();
            }

            private void updateAppearance() {

                if (isEmpty()) {
                    setStyle(
                        "-fx-background-color: transparent;"
                    );
                    return;
                }

                if (isSelected()) {

                    setStyle(
                        "-fx-background-color: #777777;" +
                        "-fx-background-radius: 5;" +
                        "-fx-padding: 7 10 7 10;" +
                        "-fx-font-weight: bold;"
                    );

                    setTextFill(Color.WHITE);

                } else {

                    setStyle(
                        "-fx-background-color: " +
                        ThemeManager.cardBackground() + ";" +
                        "-fx-background-radius: 5;" +
                        "-fx-padding: 7 10 7 10;" +
                        "-fx-font-weight: normal;"
                    );

                    setTextFill(
                        Color.web(ThemeManager.text())
                    );
                }
            }
        });

        addButton.setOnAction(event -> {

            Subject selectedSubject = subjectInput.getValue();
            String examName = examNameInput.getText().trim();
            LocalDate examDate = examDateInput.getValue();

            if (selectedSubject == null) {
                showMessage("Please select a subject.");
                return;
            }

            if (examName.isEmpty()) {
                showMessage("Please enter an exam name.");
                return;
            }

            if (examDate == null) {
                showMessage("Please select an exam date.");
                return;
            }

            Exam exam = new Exam(
                selectedSubject.getId(),
                examName,
                examDate
            );

            examRepository.addExam(exam);

            examNameInput.clear();
            examDateInput.setValue(null);
            subjectInput.setValue(null);

            loadExams();
        });

        Button deleteButton = new Button("Delete Selected Exam");
        styleButton(deleteButton);

        deleteButton.setOnAction(event -> {

            Exam selected = examList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select an exam to delete.");
                return;
            }

            examRepository.deleteExam(selected.getId());
            loadExams();
        });

        Label formHeading = new Label("Schedule a New Exam");
        formHeading.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label subjectLabel = createLabel("Subject");
        Label examNameLabel = createLabel("Exam Name");
        Label examDateLabel = createLabel("Exam Date");
        Label scheduledLabel = createLabel("Your Scheduled Exams");

        layout.getChildren().addAll(
            heading,
            subtitle,
            formHeading,
            subjectLabel,
            subjectInput,
            examNameLabel,
            examNameInput,
            examDateLabel,
            examDateInput,
            addButton,
            scheduledLabel,
            examList,
            deleteButton
        );

        loadExams();

        return layout;
    }

    private void loadExams() {
        exams.setAll(examRepository.getAllExams());
    }

    private Label createLabel(String text) {

        Label label = new Label(text);

        label.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        return label;
    }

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

    private void styleComboBox(ComboBox<?> comboBox) {

        comboBox.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " + ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );
    }

    private void styleDatePicker(DatePicker datePicker) {

        datePicker.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " + ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );
    }

    private void styleButton(Button button) {

        button.setStyle(
            "-fx-background-color: " + ThemeManager.button() + ";" +
            "-fx-text-fill: " + ThemeManager.buttonText() + ";" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 18;" +
            "-fx-cursor: hand;"
        );
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("ReviseMate");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
