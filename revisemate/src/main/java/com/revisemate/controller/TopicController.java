
package com.revisemate.controller;

import com.revisemate.model.Topic;
import com.revisemate.repository.TopicRepository;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class TopicController {

    private final TopicRepository repository = new TopicRepository();

    private final ObservableList<Topic> topics =
            FXCollections.observableArrayList();

    public VBox createTopicScreen(int subjectId, String subjectName) {

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setStyle("-fx-background-color: #F5F1EB;");

        Label heading = new Label(subjectName + " - Topics");
        heading.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #3B302A;"
        );

        Label instruction = new Label("Manage your syllabus topics here.");
        instruction.setStyle("-fx-text-fill: #80736A;");

        TextField topicInput = new TextField();
        topicInput.setPromptText("Enter topic name");

        ComboBox<String> difficultyInput = new ComboBox<>();
        difficultyInput.getItems().addAll("Easy", "Medium", "Hard");
        difficultyInput.setValue("Medium");
        difficultyInput.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> importanceInput = new ComboBox<>();
        importanceInput.getItems().addAll("Low", "Medium", "High");
        importanceInput.setValue("Medium");
        importanceInput.setMaxWidth(Double.MAX_VALUE);

        TextField hoursInput = new TextField("1");
        hoursInput.setPromptText("Estimated study hours");

        Button addButton = new Button("Add Topic");
        styleButton(addButton);

        ListView<Topic> topicList = new ListView<>();
        topicList.setItems(topics);
        topicList.setPrefHeight(300);

        topicList.setCellFactory(list -> new ListCell<>() {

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
            }
        });

        addButton.setOnAction(event -> {

            String name = topicInput.getText().trim();

            if (name.isEmpty()) {
                showMessage("Please enter a topic name.");
                return;
            }

            double hours;

            try {
                hours = Double.parseDouble(hoursInput.getText().trim());

                if (!Double.isFinite(hours) || hours <= 0) {
                    showMessage("Please enter study hours greater than zero.");
                    return;
                }

            } catch (NumberFormatException e) {
                showMessage("Please enter a valid number of study hours.");
                return;
            }

            Topic topic = new Topic(
                subjectId,
                name,
                difficultyInput.getValue(),
                importanceInput.getValue(),
                hours,
                "Not Started"
            );

            repository.addTopic(topic);

            topicInput.clear();
            hoursInput.setText("1");

            loadTopics(subjectId);
        });

        ComboBox<String> statusInput = new ComboBox<>();
        statusInput.getItems().addAll(
            "Not Started",
            "In Progress",
            "Completed"
        );
        statusInput.setValue("Not Started");
        statusInput.setMaxWidth(Double.MAX_VALUE);

        Button updateButton = new Button("Update Selected Topic Status");
        styleButton(updateButton);

        updateButton.setOnAction(event -> {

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

            loadTopics(subjectId);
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

            loadTopics(subjectId);
        });

        Label formHeading = new Label("Add New Topic");
        formHeading.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #3B302A;"
        );

        layout.getChildren().addAll(
            heading,
            instruction,
            formHeading,
            topicInput,
            new Label("Difficulty"),
            difficultyInput,
            new Label("Importance"),
            importanceInput,
            new Label("Estimated Study Hours"),
            hoursInput,
            addButton,
            new Label("Your Topics"),
            topicList,
            new Label("Update Completion Status"),
            statusInput,
            updateButton,
            deleteButton
        );

        loadTopics(subjectId);

        return layout;
    }

    private void loadTopics(int subjectId) {
        topics.setAll(repository.getTopicsBySubject(subjectId));
    }

    private void styleButton(Button button) {

        button.setStyle(
            "-fx-background-color: #3B302A;" +
            "-fx-text-fill: white;" +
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
