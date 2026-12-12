package edu.example.campusideas;

import java.sql.SQLException;

class StorageException extends RuntimeException {
    StorageException(String message, SQLException cause) {
        super(message, cause);
    }
}
