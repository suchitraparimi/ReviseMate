
package com.revisemate.repository;

import com.revisemate.database.DatabaseManager;
import com.revisemate.model.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class SubjectRepository {

    // Save a subject
    public void addSubject(Subject subject) {

        String sql = "INSERT INTO subjects (subject_name) VALUES (?)";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, subject.getSubjectName());
            statement.executeUpdate();

            System.out.println("Subject saved successfully!");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }

    // Retrieve all subjects
    public List<Subject> getAllSubjects() {

        List<Subject> subjects = new ArrayList<>();

        String sql = "SELECT * FROM subjects";

        try (
            Connection connection = DatabaseManager.getConnection();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql)
        ) {

            while (result.next()) {

                int id = result.getInt("id");
                String name = result.getString("subject_name");

                subjects.add(new Subject(id, name));
            }

        } catch (Exception e) {

            e.printStackTrace();

        }

        return subjects;
    }

    // Delete a subject
    public void deleteSubject(int id) {

        String sql = "DELETE FROM subjects WHERE id = ?";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);
            statement.executeUpdate();

            System.out.println("Subject deleted successfully!");

        } catch (Exception e) {

            e.printStackTrace();

        }
    }
}
