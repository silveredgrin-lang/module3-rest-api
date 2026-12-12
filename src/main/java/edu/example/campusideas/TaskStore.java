package edu.example.campusideas;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TaskStore {
    private final IdeaStore database;

    public TaskStore(IdeaStore database) {
        this.database = database;
        database.initializeSchema("tasks-schema.sql");
    }

    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        try (var connection = database.openConnection();
             var statement = connection.prepareStatement(
                 "SELECT id, title, priority FROM tasks ORDER BY id");
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                tasks.add(readTask(rows));
            }
            return tasks;
        } catch (SQLException exception) {
            throw new StorageException("Could not read tasks", exception);
        }
    }

    public Task add(TaskRequest request) {
        String sql = """
                INSERT INTO tasks (title, priority) VALUES (?, ?)
                RETURNING id, title, priority
                """;
        try (var connection = database.openConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.title().strip());
            statement.setString(2, request.priority());
            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("SQLite did not return the new task");
                }
                return readTask(rows);
            }
        } catch (SQLException exception) {
            throw new StorageException("Could not save task", exception);
        }
    }

    private static Task readTask(ResultSet row) throws SQLException {
        return new Task(row.getLong("id"), row.getString("title"), row.getString("priority"), false);
    }
}
