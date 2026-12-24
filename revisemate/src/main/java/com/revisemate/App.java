
package com.revisemate;

import com.revisemate.database.DatabaseSetup;
import com.revisemate.controller.*;
import com.revisemate.model.*;
import com.revisemate.repository.*;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class App extends Application {

    private BorderPane root;
    private VBox sidebar;

    private Label logo;
    private Label tagline;
    private Label menuTitle;
    private Label footer;

    private Button dashboardButton;
    private Button subjectsButton;
    private Button examsButton;
    private Button timetableButton;
    private Button progressButton;
    private Button settingsButton;

    private String currentPage = "Dashboard";

    private final SubjectRepository subjectRepository =
            new SubjectRepository();

    private final TopicRepository topicRepository =
            new TopicRepository();

    private final ExamRepository examRepository =
            new ExamRepository();

    @Override
    public void start(Stage stage) {

        DatabaseSetup.createTables();

        ThemeManager.setDarkMode(
            SettingsRepository.getDarkMode()
        );

        root = new BorderPane();

        createSidebar();

        showScreen("Dashboard");

        Scene scene = new Scene(root, 1100, 720);

        stage.setTitle("ReviseMate - Smart Exam Planner");
        stage.setMinWidth(850);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }

    // Create sidebar
    private void createSidebar() {

        sidebar = new VBox(25);
        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(220);

        logo = new Label("ReviseMate");
        logo.setFont(Font.font("Arial", FontWeight.BOLD, 25));

        tagline = new Label("YOUR SMART STUDY SPACE");
        tagline.setFont(Font.font("Arial", 10));

        VBox branding = new VBox(7, logo, tagline);

        menuTitle = new Label("MENU");

        dashboardButton = navButton("Dashboard");
        subjectsButton = navButton("My Subjects");
        examsButton = navButton("Exams");
        timetableButton = navButton("Study Timetable");
        progressButton = navButton("Progress Tracker");
        settingsButton = navButton("Settings");

        VBox navigation = new VBox(
            15,
            dashboardButton,
            subjectsButton,
            examsButton,
            timetableButton,
            progressButton,
            settingsButton
        );

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        footer = new Label("Plan smarter. Study better.");
        footer.setWrapText(true);

        sidebar.getChildren().addAll(
            branding,
            menuTitle,
            navigation,
            spacer,
            footer
        );

        root.setLeft(sidebar);

        dashboardButton.setOnAction(e -> showScreen("Dashboard"));
        subjectsButton.setOnAction(e -> showScreen("My Subjects"));
        examsButton.setOnAction(e -> showScreen("Exams"));
        timetableButton.setOnAction(e -> showScreen("Study Timetable"));
        progressButton.setOnAction(e -> showScreen("Progress Tracker"));
        settingsButton.setOnAction(e -> showScreen("Settings"));

        applySidebarTheme();
    }

    // Apply current theme to entire sidebar
    private void applySidebarTheme() {

        boolean dark = ThemeManager.isDarkMode();

        String normalText = dark ? "#F5F1EB" : "#3B302A";

        sidebar.setStyle(
            "-fx-background-color: " +
            ThemeManager.sidebarBackground() + ";"
        );

        logo.setTextFill(Color.web(normalText));

        tagline.setTextFill(
            Color.web(ThemeManager.accent())
        );

        menuTitle.setTextFill(
            Color.web(ThemeManager.accent())
        );

        footer.setTextFill(
            Color.web(dark ? "#C8BDB4" : "#80736A")
        );

        updateNavigation();
    }

    // Display selected screen
    private void showScreen(String page) {

        currentPage = page;

        root.setStyle(
            "-fx-background-color: " +
            ThemeManager.background() + ";"
        );

        VBox screen;

        switch (page) {

            case "My Subjects":
                screen = new SubjectController().createSubjectScreen();
                break;

            case "Exams":
                screen = new ExamController().createExamScreen();
                break;

            case "Study Timetable":
                screen = new TimetableController().createTimetableScreen();
                break;

            case "Progress Tracker":
                screen = new ProgressController().createProgressScreen();
                break;

            case "Settings":
                screen = new SettingsController(
                    () -> showScreen("Settings")
                ).getView();
                break;

            default:
                screen = createDashboard();
                break;
        }

        root.setCenter(createScrollPane(screen));

        applySidebarTheme();
    }

    // Dashboard
    private VBox createDashboard() {

        VBox content = new VBox(25);
        content.setPadding(new Insets(35, 40, 35, 40));

        Label greeting = new Label("Good day!");
        greeting.setFont(Font.font("Arial", 15));
        greeting.setTextFill(Color.web(ThemeManager.accent()));

        Label heading = new Label("Welcome to ReviseMate");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        heading.setTextFill(Color.web(ThemeManager.text()));

        Label subtitle = new Label(
            "Let's make your study sessions more productive."
        );
        subtitle.setTextFill(Color.web(ThemeManager.mutedText()));

        VBox welcome = new VBox(10, greeting, heading, subtitle);

        List<Subject> subjects = subjectRepository.getAllSubjects();
        List<Exam> allExams = examRepository.getAllExams();

        int totalTopics = 0;
        int completedTopics = 0;

        HBox overview = new HBox(18);

        for (Subject subject : subjects) {

            List<Topic> topics =
                topicRepository.getTopicsBySubject(subject.getId());

            totalTopics += topics.size();

            for (Topic topic : topics) {
                if ("Completed".equalsIgnoreCase(topic.getStatus())) {
                    completedTopics++;
                }
            }
        }

        int upcomingCount = (int) allExams.stream()
            .filter(exam ->
                !exam.getExamDate().isBefore(LocalDate.now())
            )
            .count();

        overview.getChildren().addAll(
            createCard("TOTAL SUBJECTS", subjects.size(),
                "Subjects added"),
            createCard("TOTAL TOPICS", totalTopics,
                "Topics in your subjects"),
            createCard("COMPLETED TOPICS", completedTopics,
                "Keep progressing"),
            createCard("UPCOMING EXAMS", upcomingCount,
                "Exams scheduled")
        );

        VBox subjectBox = createSectionBox("Your Study Overview");

        for (Subject subject : subjects) {

            List<Topic> topics =
                topicRepository.getTopicsBySubject(subject.getId());

            int completed = 0;

            for (Topic topic : topics) {
                if ("Completed".equalsIgnoreCase(topic.getStatus())) {
                    completed++;
                }
            }

            double percentage = topics.isEmpty()
                ? 0 : completed * 100.0 / topics.size();

            Label name = new Label(subject.getSubjectName());
            name.setStyle(
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + ThemeManager.text() + ";"
            );

            Label details = new Label(
                completed + " / " + topics.size() +
                " topics completed"
            );
            details.setTextFill(Color.web(ThemeManager.mutedText()));

            ProgressBar bar = new ProgressBar(percentage / 100.0);
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setStyle("-fx-accent: " + ThemeManager.accent() + ";");

            Label percent = new Label(
                String.format("%.0f%%", percentage)
            );
            percent.setTextFill(Color.web(ThemeManager.text()));

            HBox row = new HBox(12, bar, percent);
            HBox.setHgrow(bar, Priority.ALWAYS);

            subjectBox.getChildren().add(
                new VBox(7, name, details, row)
            );
        }

        if (subjects.isEmpty()) {
            subjectBox.getChildren().add(
                mutedLabel("Add your first subject to see your study progress here.")
            );
        }

        VBox examBox = createSectionBox("Upcoming Exams");

        List<Exam> upcomingExams = new ArrayList<>();

        LocalDate today = LocalDate.now();

        for (Exam exam : allExams) {
            if (!exam.getExamDate().isBefore(today)) {
                upcomingExams.add(exam);
            }
        }

        upcomingExams.sort(
            Comparator.comparing(Exam::getExamDate)
        );

        if (upcomingExams.isEmpty()) {

            examBox.getChildren().add(
                mutedLabel("No upcoming exams. Add an exam to see its countdown here.")
            );

        } else {

            for (Exam exam : upcomingExams) {

                String subjectName = subjects.stream()
                    .filter(s -> s.getId() == exam.getSubjectId())
                    .map(Subject::getSubjectName)
                    .findFirst()
                    .orElse("Unknown Subject");

                long daysLeft = ChronoUnit.DAYS.between(
                    today,
                    exam.getExamDate()
                );

                String countdown = daysLeft == 0
                    ? "Today!"
                    : daysLeft == 1
                    ? "Tomorrow!"
                    : daysLeft + " days left";

                Label name = new Label(subjectName);
                name.setStyle(
                    "-fx-font-size: 15px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-text-fill: " + ThemeManager.text() + ";"
                );

                Label date = mutedLabel(
                    "Exam date: " + exam.getExamDate()
                );

                Label countdownLabel = new Label(countdown);
                countdownLabel.setTextFill(
                    Color.web(ThemeManager.accent())
                );

                examBox.getChildren().add(
                    new VBox(6, name, date, countdownLabel)
                );
            }
        }

        content.getChildren().addAll(
            welcome,
            overview,
            subjectBox,
            examBox
        );

        return content;
    }

    private VBox createCard(String title, int value, String description) {

        VBox card = new VBox(12);
        card.setPadding(new Insets(20));
        card.setPrefWidth(220);
        card.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(card, Priority.ALWAYS);

        card.setStyle(cardStyle());

        Label cardTitle = new Label(title);
        cardTitle.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        cardTitle.setTextFill(Color.web(ThemeManager.mutedText()));

        Label cardValue = new Label(String.valueOf(value));
        cardValue.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        cardValue.setTextFill(Color.web(ThemeManager.text()));

        Label cardDescription = mutedLabel(description);

        card.getChildren().addAll(
            cardTitle,
            cardValue,
            cardDescription
        );

        return card;
    }

    private VBox createSectionBox(String title) {

        VBox box = new VBox(15);
        box.setPadding(new Insets(22));
        box.setStyle(cardStyle());

        Label heading = new Label(title);
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 19));
        heading.setTextFill(Color.web(ThemeManager.text()));

        box.getChildren().add(heading);

        return box;
    }

    private String cardStyle() {

        return
            "-fx-background-color: " + ThemeManager.cardBackground() + ";" +
            "-fx-background-radius: 14;" +
            "-fx-border-color: " + ThemeManager.border() + ";" +
            "-fx-border-radius: 14;";
    }

    private Label mutedLabel(String text) {

        Label label = new Label(text);
        label.setTextFill(Color.web(ThemeManager.mutedText()));
        label.setWrapText(true);

        return label;
    }

    private ScrollPane createScrollPane(VBox content) {

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
            "-fx-background: " + ThemeManager.background() + ";" +
            "-fx-background-color: " + ThemeManager.background() + ";"
        );

        return scrollPane;
    }

    private Button navButton(String name) {

        Button button = new Button(name);

        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setPadding(new Insets(12, 14, 12, 14));

        return button;
    }

    private void updateNavigation() {

        styleNavButton(dashboardButton, currentPage.equals("Dashboard"));
        styleNavButton(subjectsButton, currentPage.equals("My Subjects"));
        styleNavButton(examsButton, currentPage.equals("Exams"));
        styleNavButton(timetableButton, currentPage.equals("Study Timetable"));
        styleNavButton(progressButton, currentPage.equals("Progress Tracker"));
        styleNavButton(settingsButton, currentPage.equals("Settings"));
    }

    private void styleNavButton(Button button, boolean active) {

        boolean dark = ThemeManager.isDarkMode();

        String background = active
            ? ThemeManager.accent()
            : ThemeManager.sidebarBackground();

        String textColor;

        if (active) {
            textColor = dark ? "#202522" : "#3B302A";
        } else {
            textColor = dark ? "#F5F1EB" : "#3B302A";
        }

        button.setStyle(
            "-fx-background-color: " + background + ";" +
            "-fx-text-fill: " + textColor + ";" +
            "-fx-background-radius: 9;" +
            "-fx-font-size: 13px;" +
            "-fx-cursor: hand;"
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
