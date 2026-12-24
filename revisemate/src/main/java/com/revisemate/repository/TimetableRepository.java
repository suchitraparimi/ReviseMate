
package com.revisemate.repository;

import com.revisemate.database.DatabaseManager;
import com.revisemate.model.TimetableEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TimetableRepository {

    public void addEntry(TimetableEntry entry) {

        String sql = """
            INSERT INTO timetable
            (topic_id, subject_name, topic_name,
             study_date, study_hours, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, entry.getTopicId());
            statement.setString(2, entry.getSubjectName());
            statement.setString(3, entry.getTopicName());
            statement.setString(4, entry.getStudyDate().toString());
            statement.setDouble(5, entry.getStudyHours());
            statement.setString(6, entry.getStatus());

            statement.executeUpdate();

            System.out.println("Timetable entry saved!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<TimetableEntry> getAllEntries() {

        List<TimetableEntry> entries = new ArrayList<>();

        String sql = """
            SELECT * FROM timetable
            ORDER BY study_date
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                TimetableEntry entry = new TimetableEntry(
                    result.getInt("id"),
                    result.getInt("topic_id"),
                    result.getString("subject_name"),
                    result.getString("topic_name"),
                    java.time.LocalDate.parse(
                        result.getString("study_date")
                    ),
                    result.getDouble("study_hours"),
                    result.getString("status")
                );

                entries.add(entry);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return entries;
    }

    public void deleteAllEntries() {

        String sql = "DELETE FROM timetable";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.executeUpdate();

            System.out.println("Old timetable cleared!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Returns true only when a database row is actually updated.
    public boolean updateEntryStatus(int id, String status) {

        String sql = """
            UPDATE timetable
            SET status = ?
            WHERE id = ?
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status);
            statement.setInt(2, id);

            int rowsUpdated = statement.executeUpdate();

            System.out.println("Session ID: " + id);
            System.out.println("Rows updated: " + rowsUpdated);

            return rowsUpdated > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
