package app.services;

import app.dto.StudentDTO;
import app.persistence.StudentDAO;
import app.dto.StudentSummaryDTO;

import java.util.List;

public class StudentService {

    private final StudentDAO studentDAO;

    public StudentService() {
        this.studentDAO = new StudentDAO();
    }

    // For tests / injection
    public StudentService(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }

    public List<StudentDTO> getAllStudents() {
        return studentDAO.findAll();
    }

    public StudentDTO getStudentById(Long id) {
        return studentDAO.findById(id); // may be null
    }

    public StudentDTO createStudent(StudentDTO dto) {
        return studentDAO.create(dto);
    }

    public StudentDTO updateStudent(Long id, StudentDTO dto) {
        dto.setId(id);
        return studentDAO.update(dto); // may be null if not found
    }

    public boolean deleteStudent(Long id) {
        return studentDAO.delete(id);
    }

    public List<StudentSummaryDTO> getStudentSummaries() {
        return studentDAO.getStudentItemSummaries();
    }

}
