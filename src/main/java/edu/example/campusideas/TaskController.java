package edu.example.campusideas;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskStore store;
    public TaskController(TaskStore store) { this.store = store; }
    @GetMapping
    public List<Task> getTasks() { return store.findAll(); }
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(store.add(request));
    }
}
