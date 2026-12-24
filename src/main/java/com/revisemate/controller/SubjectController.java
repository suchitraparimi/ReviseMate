package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.Subject;
import com.revisemate.model.Topic;
import com.revisemate.repository.SubjectRepository;
import com.revisemate.repository.TopicRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

public class SubjectController {

    private final SubjectRepository repository =
            new SubjectRepository();

    private final TopicRepository topicRepository =
            new TopicRepository();

    private final ObservableList<Subject> subjects =
            FXCollections.observableArrayList();

    public VBox createSubjectScreen() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        populateSubjectScreen(layout);
        return layout;
    }

    private void populateSubjectScreen(VBox layout) {

        layout.getChildren().clear();
        layout.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        Label heading = new Label("My Subjects");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label subtitle = new Label(
            "Manage your subjects and organise your syllabus."
        );
        subtitle.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        TextField subjectInput = new TextField();
        subjectInput.setPromptText("Enter subject name");
        styleInput(subjectInput);

        Button addButton = new Button("Add Subject");
        styleButton(addButton);

        Button renameButton = new Button("Rename Selected");
        styleButton(renameButton);

        HBox formActions = new HBox(10, addButton, renameButton);

        ListView<Subject> subjectList = new ListView<>();
        subjectList.setItems(subjects);
        subjectList.setPrefHeight(300);
        styleList(subjectList);

        subjectList.setCellFactory(list -> new ListCell<Subject>() {

            {
                selectedProperty().addListener(
                    (observable, oldValue, newValue) -> {
                        updateCellAppearance(this);
                    }
                );
            }

            @Override
            protected void updateItem(Subject subject, boolean empty) {

                super.updateItem(subject, empty);

                if (empty || subject == null) {
                    setText(null);
                } else {
                    List<Topic> subjectTopics =
                            topicRepository.getTopicsBySubject(subject.getId());
                    long completedCount = subjectTopics.stream()
                            .filter(t -> "Completed".equalsIgnoreCase(t.getStatus()))
                            .count();

                    setText(
                        subject.getSubjectName()
                        + "  (" + subjectTopics.size() + " topics"
                        + " • " + completedCount + " completed)"
                    );
                }

                updateCellAppearance(this);
            }
        });

        subjectList.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldSubject, newSubject) -> {
                if (newSubject != null) {
                    subjectInput.setText(newSubject.getSubjectName());
                }
            }
        );

        addButton.setOnAction(event -> {

            String name = subjectInput.getText().trim();

            if (name.isEmpty()) {
                showMessage("Please enter a subject name.");
                return;
            }

            if (repository.subjectExists(name)) {
                showMessage("This subject already exists.");
                return;
            }

            Subject subject = new Subject(name);

            repository.addSubject(subject);

            subjectInput.clear();

            loadSubjects();
        });

        renameButton.setOnAction(event -> {

            Subject selected = subjectList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a subject to rename.");
                return;
            }

            String newName = subjectInput.getText().trim();

            if (newName.isEmpty()) {
                showMessage("Please enter a new subject name.");
                return;
            }

            if (!newName.equalsIgnoreCase(selected.getSubjectName())
                    && repository.subjectExists(newName)) {
                showMessage("Another subject with that name already exists.");
                return;
            }

            if (repository.updateSubject(selected.getId(), newName)) {
                subjectInput.clear();
                loadSubjects();
            } else {
                showMessage("Unable to rename subject.");
            }
        });

        Button viewTopicsButton = new Button("View Topics");
        styleButton(viewTopicsButton);

        viewTopicsButton.setOnAction(event -> {

            Subject selected = subjectList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a subject first.");
                return;
            }

            TopicController topicController = new TopicController();

            VBox topicScreen = topicController.createTopicScreen(
                selected.getId(),
                selected.getSubjectName(),
                () -> populateSubjectScreen(layout)
            );

            layout.getChildren().setAll(topicScreen);
        });

        Button deleteButton = new Button("Delete Selected");
        styleButton(deleteButton);

        deleteButton.setOnAction(event -> {

            Subject selected = subjectList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a subject to delete.");
                return;
            }

            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Subject");
            confirm.setHeaderText("Delete \"" + selected.getSubjectName() + "\"?");
            confirm.setContentText(
                "Deleting this subject will also remove its topics and scheduled exams."
            );

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    repository.deleteSubject(selected.getId());
                    subjectInput.clear();
                    loadSubjects();
                }
            });
        });

        HBox listActions = new HBox(10, viewTopicsButton, deleteButton);

        layout.getChildren().addAll(
            heading,
            subtitle,
            subjectInput,
            formActions,
            subjectList,
            listActions
        );

        loadSubjects();
    }

    private void updateCellAppearance(ListCell<Subject> cell) {

        if (cell.isEmpty()) {
            cell.setStyle(
                "-fx-background-color: transparent;"
            );
            return;
        }

        if (cell.isSelected()) {

            cell.setStyle(
                "-fx-background-color: " + ThemeManager.accent() + ";" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 7 10 7 10;" +
                "-fx-font-weight: bold;"
            );

            cell.setTextFill(
                Color.web(ThemeManager.isDarkMode() ? "#202522" : "#3B302A")
            );

        } else {

            cell.setStyle(
                "-fx-background-color: " +
                ThemeManager.cardBackground() + ";" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 7 10 7 10;" +
                "-fx-font-weight: normal;"
            );

            cell.setTextFill(
                Color.web(ThemeManager.text())
            );
        }
    }

    private void loadSubjects() {
        subjects.setAll(repository.getAllSubjects());
    }

    private void styleInput(TextField input) {

        input.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-prompt-text-fill: " + ThemeManager.mutedText() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;"
        );
    }

    private void styleList(ListView<Subject> list) {

        list.setStyle(
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-background-color: " +
            ThemeManager.cardBackground() + ";" +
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
