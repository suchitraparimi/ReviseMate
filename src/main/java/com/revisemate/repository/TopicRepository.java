
package com.revisemate.repository;

import com.revisemate.database.DatabaseManager;
import com.revisemate.model.Topic;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class TopicRepository {

    // Add a new topic
    public void addTopic(Topic topic) {

        String sql = """
            INSERT INTO topics
            (subject_id, topic_name, difficulty, importance, study_hours, status)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, topic.getSubjectId());
            statement.setString(2, topic.getTopicName());
            statement.setString(3, topic.getDifficulty());
            statement.setString(4, topic.getImportance());
            statement.setDouble(5, topic.getStudyHours());
            statement.setString(6, topic.getStatus());

            statement.executeUpdate();

            System.out.println("Topic saved successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get topics belonging to a subject
    public List<Topic> getTopicsBySubject(int subjectId) {

        List<Topic> topics = new ArrayList<>();

        String sql = "SELECT * FROM topics WHERE subject_id = ? ORDER BY id";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, subjectId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Topic topic = new Topic(
                        result.getInt("id"),
                        result.getInt("subject_id"),
                        result.getString("topic_name"),
                        result.getString("difficulty"),
                        result.getString("importance"),
                        result.getDouble("study_hours"),
                        result.getString("status")
                    );

                    topics.add(topic);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return topics;
    }

    // Retrieve a single topic by ID
    public Topic getTopicById(int id) {

        String sql = "SELECT * FROM topics WHERE id = ?";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new Topic(
                        result.getInt("id"),
                        result.getInt("subject_id"),
                        result.getString("topic_name"),
                        result.getString("difficulty"),
                        result.getString("importance"),
                        result.getDouble("study_hours"),
                        result.getString("status")
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Update all editable fields of a topic
    public boolean updateTopic(Topic topic) {

        String sql = """
            UPDATE topics
            SET topic_name = ?,
                difficulty = ?,
                importance = ?,
                study_hours = ?,
                status = ?
            WHERE id = ?
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, topic.getTopicName());
            statement.setString(2, topic.getDifficulty());
            statement.setString(3, topic.getImportance());
            statement.setDouble(4, topic.getStudyHours());
            statement.setString(5, topic.getStatus());
            statement.setInt(6, topic.getId());

            int rowsUpdated = statement.executeUpdate();
            return rowsUpdated > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Delete a topic
    public void deleteTopic(int id) {

        String sql = "DELETE FROM topics WHERE id = ?";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);
            statement.executeUpdate();

            System.out.println("Topic deleted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Update topic completion status
    public void updateTopicStatus(int id, String status) {

        String sql = "UPDATE topics SET status = ? WHERE id = ?";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, status);
            statement.setInt(2, id);

            statement.executeUpdate();

            System.out.println("Topic status updated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
