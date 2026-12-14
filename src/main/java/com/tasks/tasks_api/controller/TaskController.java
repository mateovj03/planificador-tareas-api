package com.tasks.tasks_api.controller;

import com.tasks.tasks_api.model.Task;
import com.tasks.tasks_api.repository.TaskRepository;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

	private final TaskRepository taskRepository;

	public TaskController(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	@GetMapping
	public List<Task> listar() {
		List<Task> tareas = new ArrayList<>();
		for (Task task : taskRepository.findAll()) {
			tareas.add(task);
		}
		return tareas;
	}

	@PostMapping
	public ResponseEntity<Task> crear(@Valid @RequestBody Task task) {
		task.setId(null);
		Task creada = taskRepository.save(task);
		return ResponseEntity.status(HttpStatus.CREATED).body(creada);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Task> actualizar(@PathVariable Long id, @Valid @RequestBody Task cambios) {
		return taskRepository.findById(id)
				.map(task -> {
					task.setName(cambios.getName());
					task.setDescription(cambios.getDescription());
					task.setDueDate(cambios.getDueDate());
					task.setStatus(cambios.getStatus());
					return ResponseEntity.ok(taskRepository.save(task));
				})
				.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		if (!taskRepository.existsById(id)) {
			return ResponseEntity.notFound().build();
		}

		taskRepository.deleteById(id);
		return ResponseEntity.noContent().build();
	}
}
