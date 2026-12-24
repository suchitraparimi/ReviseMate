
package com.revisemate.controller;

import com.revisemate.ThemeManager;
import com.revisemate.repository.SettingsRepository;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class SettingsController {

    private final Runnable onThemeChanged;

    public SettingsController(Runnable onThemeChanged) {
        this.onThemeChanged = onThemeChanged;
    }

    public VBox getView() {

        VBox page = new VBox(25);
        page.setPadding(new Insets(35));
        page.setStyle(
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        Label heading = new Label("Settings");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.web(ThemeManager.text()));

        Label subtitle = new Label(
            "Manage your ReviseMate application."
        );
        subtitle.setTextFill(Color.web(ThemeManager.mutedText()));

        VBox headingBox = new VBox(8, heading, subtitle);

        // Appearance card
        VBox appearanceCard = createCard();

        Label appearanceTitle = cardTitle("Appearance");

        Label appearanceDescription = mutedLabel(
            "Customize the look and feel of your study space."
        );

        Label themeLabel = cardTitle("Choose Your Theme");

        ToggleButton darkModeToggle = new ToggleButton();

        darkModeToggle.setSelected(ThemeManager.isDarkMode());
        updateToggleText(darkModeToggle);

        darkModeToggle.setStyle(
            "-fx-background-color: " + ThemeManager.accent() + ";" +
            "-fx-text-fill: " +
            (ThemeManager.isDarkMode() ? "#202522" : "#3B302A") + ";" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 11 20;" +
            "-fx-cursor: hand;"
        );

        darkModeToggle.setOnAction(event -> {

            boolean enabled = darkModeToggle.isSelected();

            boolean saved = SettingsRepository.saveDarkMode(enabled);

            if (!saved) {

                darkModeToggle.setSelected(!enabled);
                updateToggleText(darkModeToggle);

                showMessage(
                    "Unable to save your theme preference."
                );

                return;
            }

            ThemeManager.setDarkMode(enabled);

            onThemeChanged.run();
        });

        Label themeDescription = mutedLabel(
            "Your selected theme will be remembered when you reopen ReviseMate."
        );

        appearanceCard.getChildren().addAll(
            appearanceTitle,
            appearanceDescription,
            themeLabel,
            darkModeToggle,
            themeDescription
        );

        // Data and storage card
        VBox dataCard = createCard();

        Label dataTitle = cardTitle("Data & Storage");

        Label dataDescription = mutedLabel(
            "Your subjects, topics, exams and timetable are stored " +
            "locally on your computer using SQLite."
        );

        Label storageInfo = new Label(
            "Storage Type: Local SQLite Database"
        );
        storageInfo.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        storageInfo.setTextFill(Color.web(ThemeManager.accent()));

        Label warning = new Label(
            "Warning: Clearing your data will permanently remove " +
            "your saved subjects, topics, exams and timetable."
        );
        warning.setWrapText(true);
        warning.setTextFill(Color.web("#D4776B"));
        warning.setFont(Font.font("Arial", 12));

        Button clearButton = new Button("Clear All Study Data");

        clearButton.setPadding(new Insets(11, 18, 11, 18));
        clearButton.setStyle(
            "-fx-background-color: #A34B40;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        clearButton.setOnAction(event -> confirmClearData());

        dataCard.getChildren().addAll(
            dataTitle,
            dataDescription,
            storageInfo,
            warning,
            clearButton
        );

        // About card
        VBox aboutCard = createCard();

        Label aboutTitle = cardTitle("About ReviseMate");

        Label appName = cardTitle("ReviseMate");

        Label version = mutedLabel("Version 1.0");

        Label aboutDescription = mutedLabel(
            "ReviseMate is a smart study planning application " +
            "designed to help students organize subjects, manage " +
            "topics, plan study sessions and track exam preparation."
        );

        Label tagline = new Label("Plan smarter. Study better.");
        tagline.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        tagline.setTextFill(Color.web(ThemeManager.accent()));

        aboutCard.getChildren().addAll(
            aboutTitle,
            appName,
            version,
            aboutDescription,
            tagline
        );

        page.getChildren().addAll(
            headingBox,
            appearanceCard,
            dataCard,
            aboutCard
        );

        return page;
    }

    private void updateToggleText(ToggleButton button) {

        button.setText(
            button.isSelected()
                ? "Dark Mode: ON"
                : "Dark Mode: OFF"
        );
    }

    private VBox createCard() {

        VBox card = new VBox(14);
        card.setPadding(new Insets(24));
        card.setMaxWidth(650);

        card.setStyle(
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-background-radius: 15;" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-border-radius: 15;"
        );

        return card;
    }

    private Label cardTitle(String text) {

        Label label = new Label(text);
        label.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        label.setTextFill(Color.web(ThemeManager.text()));

        return label;
    }

    private Label mutedLabel(String text) {

        Label label = new Label(text);
        label.setWrapText(true);
        label.setTextFill(Color.web(ThemeManager.mutedText()));

        return label;
    }

    private void confirmClearData() {

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Clear Study Data");
        confirmation.setHeaderText(
            "Are you sure you want to clear all study data?"
        );

        confirmation.setContentText(
            "This will permanently delete:\n\n" +
            "• All subjects\n" +
            "• All topics\n" +
            "• All exams\n" +
            "• All timetable entries\n\n" +
            "This action cannot be undone."
        );

        ButtonType clear = new ButtonType(
            "Clear Data",
            ButtonBar.ButtonData.OK_DONE
        );

        ButtonType cancel = new ButtonType(
            "Cancel",
            ButtonBar.ButtonData.CANCEL_CLOSE
        );

        confirmation.getButtonTypes().setAll(clear, cancel);

        confirmation.showAndWait().ifPresent(response -> {

            if (response == clear) {

                boolean success =
                    SettingsRepository.clearAllData();

                Alert result = new Alert(
                    success
                        ? Alert.AlertType.INFORMATION
                        : Alert.AlertType.ERROR
                );

                result.setTitle("ReviseMate");

                if (success) {
                    result.setHeaderText("Study data cleared!");
                    result.setContentText(
                        "Your study data has been cleared successfully."
                    );
                } else {
                    result.setHeaderText("Unable to clear data");
                    result.setContentText(
                        "Something went wrong. Please check the console."
                    );
                }

                result.showAndWait();
            }
        });
    }

    private void showMessage(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ReviseMate");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
