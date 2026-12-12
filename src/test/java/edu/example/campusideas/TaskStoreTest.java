package edu.example.campusideas;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaskStoreTest {
    @Test
    void taskSurvivesReopeningDatabase(@TempDir Path directory) {
        String path = directory.resolve("test.db").toString();
        var original = new TaskStore(new IdeaStore(path));
        var saved = original.add(new TaskRequest("  Check Lisa's test  ", "high"));

        var reopened = new TaskStore(new IdeaStore(path));
        assertEquals(List.of(new Task(saved.id(), "Check Lisa's test", "high", false)),
                reopened.findAll());
    }
}
