
package com.revisemate.repository;

import com.revisemate.database.DatabaseManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class SettingsRepository {

    public static int getDailyStudyHours() {

        String sql = """
            SELECT setting_value
            FROM app_settings
            WHERE setting_key = 'daily_study_hours'
        """;

        try (
            Connection connection = DatabaseManager.getConnection();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql)
        ) {
            if (result.next()) {
                return Integer.parseInt(result.getString("setting_value"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return 3;
    }

    public static boolean saveDailyStudyHours(int hours) {

        String sql = """
            INSERT OR REPLACE INTO app_settings
            (setting_key, setting_value)
            VALUES ('daily_study_hours', ?)
        """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, String.valueOf(hours));
            statement.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get saved Dark Mode preference
    public static boolean getDarkMode() {

        String sql = """
            SELECT setting_value
            FROM app_settings
            WHERE setting_key = 'dark_mode'
        """;

        try (
            Connection connection = DatabaseManager.getConnection();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql)
        ) {
            if (result.next()) {
                return Boolean.parseBoolean(
                    result.getString("setting_value")
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Save Dark Mode preference
    public static boolean saveDarkMode(boolean enabled) {

        String sql = """
            INSERT OR REPLACE INTO app_settings
            (setting_key, setting_value)
            VALUES ('dark_mode', ?)
        """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, String.valueOf(enabled));
            statement.executeUpdate();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Clear study data without deleting application settings
    public static boolean clearAllData() {

        try (
            Connection connection = DatabaseManager.getConnection();
            Statement statement = connection.createStatement()
        ) {
            connection.setAutoCommit(false);

            statement.execute("PRAGMA foreign_keys = ON");

            statement.executeUpdate("DELETE FROM timetable");
            statement.executeUpdate("DELETE FROM exams");
            statement.executeUpdate("DELETE FROM topics");
            statement.executeUpdate("DELETE FROM subjects");

            connection.commit();

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
