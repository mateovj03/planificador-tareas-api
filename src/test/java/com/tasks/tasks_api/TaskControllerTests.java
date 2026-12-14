package com.tasks.tasks_api;

import com.tasks.tasks_api.repository.TaskRepository;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TaskRepository taskRepository;

	@BeforeEach
	void clearTasks() {
		taskRepository.deleteAll();
	}

	@Test
	void taskCrudEndpointsPersistChanges() throws Exception {
		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));

		String nuevaTarea = """
				{
				  "name": "Preparar presentación",
				  "description": "Organizar las diapositivas",
				  "dueDate": "2026-12-20",
				  "status": "PENDING"
				}
				""";

		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(nuevaTarea))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.name", is("Preparar presentación")))
				.andExpect(jsonPath("$.status", is("PENDING")));

		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].name", is("Preparar presentación")));

		Long taskId = taskRepository.findAll().get(0).getId();
		String tareaActualizada = """
				{
				  "name": "Preparar presentación",
				  "description": "Diapositivas terminadas",
				  "dueDate": "2026-12-21",
				  "status": "DONE"
				}
				""";

		mockMvc.perform(put("/api/tasks/{id}", taskId)
						.contentType(MediaType.APPLICATION_JSON)
						.content(tareaActualizada))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.description", is("Diapositivas terminadas")))
				.andExpect(jsonPath("$.status", is("DONE")));

		mockMvc.perform(delete("/api/tasks/{id}", taskId))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(content().json("[]"));
	}

	@Test
	void rejectsInvalidTasksAndReturnsNotFoundForMissingIds() throws Exception {
		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": " ",
								  "description": "Sin nombre",
								  "dueDate": null,
								  "status": ""
								}
								"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(put("/api/tasks/999")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "name": "No existe",
								  "dueDate": "2026-12-20",
								  "status": "PENDING"
								}
								"""))
				.andExpect(status().isNotFound());

		mockMvc.perform(delete("/api/tasks/999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void allowsCrossOriginRequests() throws Exception {
		mockMvc.perform(get("/api/tasks").header("Origin", "http://127.0.0.1:5500"))
				.andExpect(status().isOk())
				.andExpect(header().string("Access-Control-Allow-Origin", "*"));
	}
}
