CREATE TABLE IF NOT EXISTS tasks (
    id INTEGER PRIMARY KEY,
    title TEXT NOT NULL CHECK(length(trim(title)) BETWEEN 1 AND 80),
    priority TEXT NOT NULL CHECK(priority IN ('low', 'medium', 'high'))
);
