package com.revisemate;

import com.revisemate.database.DatabaseSetup;
import com.revisemate.model.Subject;
import com.revisemate.model.Topic;
import com.revisemate.repository.SubjectRepository;
import com.revisemate.repository.TopicRepository;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.util.List;

import static org.junit.Assert.*;

public class SubjectTopicTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private SubjectRepository subjectRepository;
    private TopicRepository topicRepository;

    @Before
    public void setUp() throws Exception {
        File dbFile = tempFolder.newFile("test-revisemate.db");
        System.setProperty(
            "revisemate.db.url",
            "jdbc:sqlite:" + dbFile.getAbsolutePath()
        );
        DatabaseSetup.createTables();
        subjectRepository = new SubjectRepository();
        topicRepository = new TopicRepository();
    }

    @After
    public void tearDown() {
        System.clearProperty("revisemate.db.url");
    }

    @Test
    public void testSubjectCrudAndDuplicateCheck() {
        subjectRepository.addSubject(new Subject("Operating Systems"));
        List<Subject> subjects = subjectRepository.getAllSubjects();
        assertEquals(1, subjects.size());

        Subject os = subjects.get(0);
        assertEquals("Operating Systems", os.getSubjectName());
        assertTrue(subjectRepository.subjectExists("operating systems"));
        assertFalse(subjectRepository.subjectExists("Algorithms"));

        assertTrue(subjectRepository.updateSubject(os.getId(), "OS Systems"));
        Subject updated = subjectRepository.getSubjectById(os.getId());
        assertNotNull(updated);
        assertEquals("OS Systems", updated.getSubjectName());
    }

    @Test
    public void testTopicCrudAndCascadeDelete() {
        subjectRepository.addSubject(new Subject("Data Structures"));
        Subject ds = subjectRepository.getAllSubjects().get(0);

        topicRepository.addTopic(
            new Topic(ds.getId(), "Trees", "Medium", "High", 2.5, "Not Started")
        );
        topicRepository.addTopic(
            new Topic(ds.getId(), "Graphs", "Hard", "High", 4.0, "In Progress")
        );

        List<Topic> topics = topicRepository.getTopicsBySubject(ds.getId());
        assertEquals(2, topics.size());

        Topic trees = topics.get(0);
        trees.setTopicName("Binary Trees");
        trees.setDifficulty("Hard");
        trees.setImportance("High");
        trees.setStudyHours(3.5);
        trees.setStatus("Completed");

        assertTrue(topicRepository.updateTopic(trees));
        Topic fetched = topicRepository.getTopicById(trees.getId());
        assertNotNull(fetched);
        assertEquals("Binary Trees", fetched.getTopicName());
        assertEquals("Hard", fetched.getDifficulty());
        assertEquals(3.5, fetched.getStudyHours(), 0.001);
        assertEquals("Completed", fetched.getStatus());

        topicRepository.updateTopicStatus(topics.get(1).getId(), "Completed");
        assertEquals(
            "Completed",
            topicRepository.getTopicById(topics.get(1).getId()).getStatus()
        );

        subjectRepository.deleteSubject(ds.getId());
        assertTrue(subjectRepository.getAllSubjects().isEmpty());
        assertTrue(topicRepository.getTopicsBySubject(ds.getId()).isEmpty());
    }

    @Test
    public void testThemeManagerDarkModeToggle() {
        ThemeManager.setDarkMode(false);
        assertFalse(ThemeManager.isDarkMode());
        assertEquals("#F5F1EB", ThemeManager.background());

        ThemeManager.setDarkMode(true);
        assertTrue(ThemeManager.isDarkMode());
        assertEquals("#202522", ThemeManager.background());
    }
}
