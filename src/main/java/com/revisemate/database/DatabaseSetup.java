
package com.revisemate.database;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseSetup {

    public static void createTables() {

        String subjectsTable = """
            CREATE TABLE IF NOT EXISTS subjects (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject_name TEXT NOT NULL
            );
            """;

        String topicsTable = """
            CREATE TABLE IF NOT EXISTS topics (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject_id INTEGER NOT NULL,
                topic_name TEXT NOT NULL,
                difficulty TEXT DEFAULT 'Medium',
                importance TEXT DEFAULT 'Medium',
                study_hours REAL DEFAULT 1.0,
                status TEXT DEFAULT 'Not Started',
                FOREIGN KEY (subject_id) REFERENCES subjects(id)
                    ON DELETE CASCADE
            );
            """;

        String examsTable = """
            CREATE TABLE IF NOT EXISTS exams (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                subject_id INTEGER NOT NULL,
                exam_name TEXT NOT NULL,
                exam_date TEXT NOT NULL,
                FOREIGN KEY (subject_id) REFERENCES subjects(id)
                    ON DELETE CASCADE
            );
            """;

        String timetableTable = """
            CREATE TABLE IF NOT EXISTS timetable (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                topic_id INTEGER NOT NULL,
                subject_name TEXT NOT NULL,
                topic_name TEXT NOT NULL,
                study_date TEXT NOT NULL,
                study_hours REAL NOT NULL,
                status TEXT DEFAULT 'Not Started'
            );
            """;

        // Application settings table
        String settingsTable = """
            CREATE TABLE IF NOT EXISTS app_settings (
                setting_key TEXT PRIMARY KEY,
                setting_value TEXT NOT NULL
            );
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            Statement statement = connection.createStatement()
        ) {

            statement.execute("PRAGMA foreign_keys = ON");

            statement.execute(subjectsTable);
            statement.execute(topicsTable);
            statement.execute(examsTable);
            statement.execute(timetableTable);
            statement.execute(settingsTable);

            // Default daily study hours
            statement.execute("""
                INSERT OR IGNORE INTO app_settings
                (setting_key, setting_value)
                VALUES ('daily_study_hours', '3')
                """);

            System.out.println("Database tables created successfully!");

        } catch (Exception e) {

            System.out.println("Database setup failed!");
            e.printStackTrace();

        }
    }
}
