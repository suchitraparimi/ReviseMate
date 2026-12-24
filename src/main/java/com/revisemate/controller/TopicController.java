package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.model.Topic;
import com.revisemate.repository.TopicRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class TopicController {

    private final TopicRepository repository = new TopicRepository();

    private final ObservableList<Topic> topics =
            FXCollections.observableArrayList();

    public VBox createTopicScreen(int subjectId, String subjectName) {
        return createTopicScreen(subjectId, subjectName, null);
    }

    public VBox createTopicScreen(
        int subjectId,
        String subjectName,
        Runnable onBack
    ) {

        VBox layout = new VBox(15);
        layout.setPadding(onBack == null ? new Insets(30) : new Insets(0));
        layout.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        if (onBack != null) {
            Button backButton = new Button("← Back to Subjects");
            styleButton(backButton);
            backButton.setOnAction(event -> onBack.run());
            layout.getChildren().add(backButton);
        }

        Label heading = new Label(subjectName + " - Topics");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        Label instruction = new Label(
            "Add, update, and track your syllabus topics for this subject."
        );
        instruction.setStyle(
            "-fx-text-fill: " + ThemeManager.mutedText() + ";"
        );

        Label summaryLabel = new Label();
        summaryLabel.setStyle(
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.accent() + ";"
        );

        TextField topicInput = new TextField();
        topicInput.setPromptText("Enter topic name");
        styleInput(topicInput);

        ComboBox<String> difficultyInput = new ComboBox<>();
        difficultyInput.getItems().addAll("Easy", "Medium", "Hard");
        difficultyInput.setValue("Medium");
        difficultyInput.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(difficultyInput);

        ComboBox<String> importanceInput = new ComboBox<>();
        importanceInput.getItems().addAll("Low", "Medium", "High");
        importanceInput.setValue("Medium");
        importanceInput.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(importanceInput);

        TextField hoursInput = new TextField("1");
        hoursInput.setPromptText("Estimated study hours");
        styleInput(hoursInput);

        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll(
            "Not Started",
            "In Progress",
            "Completed"
        );
        statusInput.setValue("Not Started");
        statusInput.setMaxWidth(Double.MAX_VALUE);
        styleComboBox(statusInput);

        Button addButton = new Button("Add Topic");
        styleButton(addButton);

        Button updateTopicButton = new Button("Update Selected Topic");
        styleButton(updateTopicButton);

        Button clearFormButton = new Button("Clear Form");
        styleButton(clearFormButton);

        HBox formButtons = new HBox(10, addButton, updateTopicButton, clearFormButton);

        ListView<Topic> topicList = new ListView<>();
        topicList.setItems(topics);
        topicList.setPrefHeight(280);
        styleList(topicList);

        topicList.setCellFactory(list -> new ListCell<>() {

            {
                selectedProperty().addListener(
                    (observable, oldValue, newValue) -> updateCellAppearance(this)
                );
            }

            @Override
            protected void updateItem(Topic topic, boolean empty) {

                super.updateItem(topic, empty);

                if (empty || topic == null) {
                    setText(null);
                } else {
                    setText(
                        topic.getTopicName()
                        + " | Difficulty: " + topic.getDifficulty()
                        + " | Importance: " + topic.getImportance()
                        + " | " + topic.getStudyHours() + " hours"
                        + " | " + topic.getStatus()
                    );
                }

                updateCellAppearance(this);
            }
        });

        topicList.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldTopic, selected) -> {
                if (selected != null) {
                    topicInput.setText(selected.getTopicName());
                    difficultyInput.setValue(selected.getDifficulty());
                    importanceInput.setValue(selected.getImportance());
                    hoursInput.setText(String.valueOf(selected.getStudyHours()));
                    statusInput.setValue(selected.getStatus());
                }
            }
        );

        addButton.setOnAction(event -> {

            String name = topicInput.getText().trim();

            if (name.isEmpty()) {
                showMessage("Please enter a topic name.");
                return;
            }

            double hours = parsePositiveHours(hoursInput.getText());
            if (hours <= 0) {
                return;
            }

            String initialStatus = statusInput.getValue() != null
                ? statusInput.getValue()
                : "Not Started";

            Topic topic = new Topic(
                subjectId,
                name,
                difficultyInput.getValue(),
                importanceInput.getValue(),
                hours,
                initialStatus
            );

            repository.addTopic(topic);

            resetForm(
                topicInput,
                difficultyInput,
                importanceInput,
                hoursInput,
                statusInput,
                topicList
            );

            refreshTopics(subjectId, summaryLabel);
        });

        updateTopicButton.setOnAction(event -> {

            Topic selected = topicList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a topic to update.");
                return;
            }

            String name = topicInput.getText().trim();
            if (name.isEmpty()) {
                showMessage("Please enter a topic name.");
                return;
            }

            double hours = parsePositiveHours(hoursInput.getText());
            if (hours <= 0) {
                return;
            }

            selected.setTopicName(name);
            selected.setDifficulty(difficultyInput.getValue());
            selected.setImportance(importanceInput.getValue());
            selected.setStudyHours(hours);
            selected.setStatus(statusInput.getValue());

            if (repository.updateTopic(selected)) {
                refreshTopics(subjectId, summaryLabel);
                resetForm(
                    topicInput,
                    difficultyInput,
                    importanceInput,
                    hoursInput,
                    statusInput,
                    topicList
                );
            } else {
                showMessage("Unable to update the selected topic.");
            }
        });

        clearFormButton.setOnAction(event ->
            resetForm(
                topicInput,
                difficultyInput,
                importanceInput,
                hoursInput,
                statusInput,
                topicList
            )
        );

        Button updateStatusButton = new Button("Update Selected Topic Status");
        styleButton(updateStatusButton);

        updateStatusButton.setOnAction(event -> {

            Topic selected = topicList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a topic first.");
                return;
            }

            repository.updateTopicStatus(
                selected.getId(),
                statusInput.getValue()
            );

            refreshTopics(subjectId, summaryLabel);
        });

        Button deleteButton = new Button("Delete Selected Topic");
        styleButton(deleteButton);

        deleteButton.setOnAction(event -> {

            Topic selected = topicList.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Please select a topic to delete.");
                return;
            }

            repository.deleteTopic(selected.getId());

            resetForm(
                topicInput,
                difficultyInput,
                importanceInput,
                hoursInput,
                statusInput,
                topicList
            );

            refreshTopics(subjectId, summaryLabel);
        });

        Label formHeading = new Label("Topic Details");
        formHeading.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: " + ThemeManager.text() + ";"
        );

        HBox listActions = new HBox(10, updateStatusButton, deleteButton);

        layout.getChildren().addAll(
            heading,
            instruction,
            summaryLabel,
            formHeading,
            topicInput,
            createFieldLabel("Difficulty"),
            difficultyInput,
            createFieldLabel("Importance"),
            importanceInput,
            createFieldLabel("Estimated Study Hours"),
            hoursInput,
            createFieldLabel("Completion Status"),
            statusInput,
            formButtons,
            createFieldLabel("Your Topics"),
            topicList,
            listActions
        );

        refreshTopics(subjectId, summaryLabel);

        return layout;
    }

    private double parsePositiveHours(String rawHours) {

        try {
            double hours = Double.parseDouble(rawHours.trim());

            if (!Double.isFinite(hours) || hours <= 0) {
                showMessage("Please enter study hours greater than zero.");
                return -1;
            }

            return hours;

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid number of study hours.");
            return -1;
        }
    }

    private void resetForm(
        TextField topicInput,
        ComboBox<String> difficultyInput,
        ComboBox<String> importanceInput,
        TextField hoursInput,
        ComboBox<String> statusInput,
        ListView<Topic> topicList
    ) {
        topicInput.clear();
        difficultyInput.setValue("Medium");
        importanceInput.setValue("Medium");
        hoursInput.setText("1");
        statusInput.setValue("Not Started");
        topicList.getSelectionModel().clearSelection();
    }

    private void refreshTopics(int subjectId, Label summaryLabel) {

        topics.setAll(repository.getTopicsBySubject(subjectId));

        int total = topics.size();
        long completed = topics.stream()
                .filter(t -> "Completed".equalsIgnoreCase(t.getStatus()))
                .count();
        double totalHours = topics.stream()
                .mapToDouble(Topic::getStudyHours)
                .sum();

        summaryLabel.setText(
            String.format(
                "%d topics • %d completed • %.1f total study hours",
                total,
                completed,
                totalHours
            )
        );
    }

    private void updateCellAppearance(ListCell<Topic> cell) {

        if (cell.isEmpty()) {
            cell.setStyle("-fx-background-color: transparent;");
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
                "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
                "-fx-background-radius: 5;" +
                "-fx-padding: 7 10 7 10;" +
                "-fx-font-weight: normal;"
            );
            cell.setTextFill(Color.web(ThemeManager.text()));
        }
    }

    private Label createFieldLabel(String text) {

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
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-prompt-text-fill: " + ThemeManager.mutedText() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-background-radius: 7;" +
            "-fx-border-radius: 7;"
        );
    }

    private void styleComboBox(ComboBox<String> comboBox) {

        comboBox.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-control-inner-background: " +
            ThemeManager.cardBackground() + ";" +
            "-fx-text-fill: " + ThemeManager.text() + ";" +
            "-fx-border-color: " + ThemeManager.border() + ";"
        );

        comboBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setTextFill(Color.web(ThemeManager.text()));
                setStyle(
                    "-fx-background-color: " + ThemeManager.cardBackground() + ";"
                );
            }
        });

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setTextFill(Color.web(ThemeManager.text()));
            }
        });
    }

    private void styleList(ListView<Topic> list) {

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
