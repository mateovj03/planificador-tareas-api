package com.tasks.tasks_api.repository;

import com.tasks.tasks_api.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
