
package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.Subject;
import com.revisemate.repository.SubjectRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class SubjectController {

    private final SubjectRepository repository =
            new SubjectRepository();

    private final ObservableList<Subject> subjects =
            FXCollections.observableArrayList();

    public VBox createSubjectScreen() {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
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
                    setText(subject.getSubjectName());
                }

                updateCellAppearance(this);
            }
        });

        addButton.setOnAction(event -> {

            String name = subjectInput.getText().trim();

            if (name.isEmpty()) {
                showMessage("Please enter a subject name.");
                return;
            }

            Subject subject = new Subject(name);

            repository.addSubject(subject);

            subjectInput.clear();

            loadSubjects();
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
                selected.getSubjectName()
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

            repository.deleteSubject(selected.getId());

            loadSubjects();
        });

        layout.getChildren().addAll(
            heading,
            subtitle,
            subjectInput,
            addButton,
            subjectList,
            viewTopicsButton,
            deleteButton
        );

        loadSubjects();

        return layout;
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
                "-fx-background-color: #777777;" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 7 10 7 10;" +
                "-fx-font-weight: bold;"
            );

            cell.setTextFill(Color.WHITE);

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
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-prompt-text-fill: " + ThemeManager.mutedText() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-background-radius: 8;"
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
