
package com.revisemate.repository;

import com.revisemate.database.DatabaseManager;
import com.revisemate.model.Exam;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ExamRepository {

    // Add a new exam
    public void addExam(Exam exam) {

        String sql = """
            INSERT INTO exams (subject_id, exam_name, exam_date)
            VALUES (?, ?, ?)
            """;

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, exam.getSubjectId());
            statement.setString(2, exam.getExamName());
            statement.setString(3, exam.getExamDate().toString());

            statement.executeUpdate();

            System.out.println("Exam saved successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Retrieve all exams
    public List<Exam> getAllExams() {

        List<Exam> exams = new ArrayList<>();

        String sql = "SELECT * FROM exams ORDER BY exam_date";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()
        ) {

            while (result.next()) {

                Exam exam = new Exam(
                    result.getInt("id"),
                    result.getInt("subject_id"),
                    result.getString("exam_name"),
                    java.time.LocalDate.parse(
                        result.getString("exam_date")
                    )
                );

                exams.add(exam);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return exams;
    }

    // Delete an exam
    public void deleteExam(int id) {

        String sql = "DELETE FROM exams WHERE id = ?";

        try (
            Connection connection = DatabaseManager.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, id);
            statement.executeUpdate();

            System.out.println("Exam deleted successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
