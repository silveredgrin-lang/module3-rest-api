package edu.example.campusideas;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class IdeaStoreTest {
    @TempDir
    Path tempDir;

    private String databasePath() {
        return tempDir.resolve("ideas.db").toString();
    }

    @Test
    void freshStoreStartsEmpty() {
        IdeaStore store = new IdeaStore(databasePath());
        assertTrue(store.findAll().isEmpty());
    }

    @Test
    void addingIdeaStoresItsTitleAndCategory() {
        IdeaStore store = new IdeaStore(databasePath());
        Idea idea = store.add(new IdeaRequest(
            "  Create a student tech lab  ", "  technology  "
        ));

        assertEquals("Create a student tech lab", idea.title());
        assertEquals("technology", idea.category());
        assertTrue(store.findAll().contains(idea));
    }

    @Test
    void twoNewIdeasReceiveDifferentIds() {
        IdeaStore store = new IdeaStore(databasePath());
        Idea first = store.add(new IdeaRequest("Start a book club", "clubs"));
        Idea second = store.add(new IdeaRequest("Build a study room", "facilities"));

        assertTrue(first.id() > 0);
        assertTrue(second.id() > 0);
        assertNotEquals(first.id(), second.id());
        assertEquals(List.of(first, second), store.findAll());
    }

    @Test
    void savedIdeaSurvivesReopeningTheStore() {
        IdeaStore original = new IdeaStore(databasePath());
        Idea saved = original.add(new IdeaRequest("Start a coding club", "clubs"));

        IdeaStore reopened = new IdeaStore(databasePath());
        assertEquals(List.of(saved), reopened.findAll());
    }
}
