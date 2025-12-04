package app.controllers;

import app.dto.StudentDTO;
import app.services.AuthService;
import app.services.StudentService;
import io.javalin.Javalin;
import io.javalin.http.Context;
import app.dto.StudentSummaryDTO;

import java.util.List;
import java.util.Map;

public class StudentController {

    private final StudentService studentService;
    private final AuthService authService;

    public StudentController(StudentService studentService, AuthService authService) {
        this.studentService = studentService;
        this.authService = authService;
    }

    public void registerRoutes(Javalin app) {
        app.get("/students", this::getAllStudents);
        app.get("/students/{id}", this::getStudentById);
        app.post("/students", this::createStudent);
        app.put("/students/{id}", this::updateStudent);
        app.delete("/students/{id}", this::deleteStudent);

        app.get("/students/summary", this::getStudentSummaries);
    }


    // GET /students
    private void getAllStudents(Context ctx) {
        List<StudentDTO> students = studentService.getAllStudents();
        ctx.json(students);
    }

    // GET /students/{id}
    private void getStudentById(Context ctx) {
        Long id = ctx.pathParamAsClass("id", Long.class).get();
        StudentDTO student = studentService.getStudentById(id);
        if (student == null) {
            ctx.status(404).json(Map.of("message", "Student not found"));
        } else {
            ctx.json(student); // includes borrowedItemIds
        }
    }

    // POST /students
    private void createStudent(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        try {
            StudentDTO dto = ctx.bodyAsClass(StudentDTO.class);
            StudentDTO created = studentService.createStudent(dto);
            ctx.status(201).json(created);
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }

    // PUT /students/{id}
    private void updateStudent(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        Long id = ctx.pathParamAsClass("id", Long.class).get();
        try {
            StudentDTO dto = ctx.bodyAsClass(StudentDTO.class);
            StudentDTO updated = studentService.updateStudent(id, dto);
            if (updated == null) {
                ctx.status(404).json(Map.of("message", "Student not found"));
            } else {
                ctx.json(updated);
            }
        } catch (IllegalArgumentException e) {
            ctx.status(400).json(Map.of("message", e.getMessage()));
        }
    }

    // DELETE /students/{id}
    private void deleteStudent(Context ctx) {
        if (!authService.ensureAdmin(ctx)) return;

        Long id = ctx.pathParamAsClass("id", Long.class).get();
        boolean deleted = studentService.deleteStudent(id);
        if (deleted) {
            ctx.status(204);
        } else {
            ctx.status(404).json(Map.of("message", "Student not found"));
        }
    }

    // GET /students/summary
    private void getStudentSummaries(Context ctx) {
        List<StudentSummaryDTO> summaries = studentService.getStudentSummaries();
        ctx.json(summaries);
    }
}
