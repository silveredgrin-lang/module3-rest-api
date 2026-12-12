package edu.example.campusideas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

@Service
public class IdeaStore {
    private final String jdbcUrl;

    public IdeaStore(@Value("${app.db.path}") String databasePath) {
        Path path = Path.of(databasePath).toAbsolutePath().normalize();
        jdbcUrl = "jdbc:sqlite:" + path;

        try {
            Files.createDirectories(path.getParent());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not create the database directory", exception);
        }
        initializeSchema("schema.sql");
    }

    void initializeSchema(String resource) {
        try (var schema = new ClassPathResource(resource).getInputStream();
             var connection = openConnection();
             var statement = connection.createStatement()) {
            statement.execute(new String(schema.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException | SQLException exception) {
            throw new IllegalStateException("Could not initialize schema " + resource, exception);
        }
    }

    public List<Idea> findAll() {
        String sql = "SELECT id, title, category FROM ideas ORDER BY id";
        List<Idea> ideas = new ArrayList<>();

        try (var connection = openConnection();
             var statement = connection.prepareStatement(sql);
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                ideas.add(readIdea(rows));
            }
            return ideas;
        } catch (SQLException exception) {
            throw new StorageException("Could not read ideas", exception);
        }
    }

    public Idea add(IdeaRequest request) {
        String sql = """
                INSERT INTO ideas (title, category) VALUES (?, ?)
                RETURNING id, title, category
                """;

        try (var connection = openConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, request.title().trim());
            statement.setString(2, request.category().trim());

            try (var rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new SQLException("SQLite did not return the new idea");
                }
                return readIdea(rows);
            }
        } catch (SQLException exception) {
            throw new StorageException("Could not save the idea", exception);
        }
    }

    Connection openConnection() throws SQLException {
        return DriverManager.getConnection(jdbcUrl);
    }

    private static Idea readIdea(ResultSet row) throws SQLException {
        return new Idea(row.getLong("id"), row.getString("title"), row.getString("category"));
    }
}
