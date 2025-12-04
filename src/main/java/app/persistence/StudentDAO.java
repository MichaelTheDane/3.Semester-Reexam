package app.persistence;

import app.config.HibernateConfig;
import app.dto.StudentDTO;
import app.entities.Item;
import app.entities.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import app.dto.StudentSummaryDTO;

import java.util.List;
import java.util.stream.Collectors;

public class StudentDAO implements IDAO<StudentDTO, Long> {

    private final EntityManagerFactory emf;

    public StudentDAO() {
        this.emf = HibernateConfig.getEntityManagerFactory();
    }

    @Override
    public StudentDTO create(StudentDTO dto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Student student = new Student(
                    dto.getName(),
                    dto.getEmail(),
                    dto.getPhone(),
                    dto.getEnrollmentDate()
            );

            em.persist(student);
            em.getTransaction().commit();

            return toDTO(student);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public StudentDTO findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Student student = em.find(Student.class, id);
            return student != null ? toDTO(student) : null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<StudentDTO> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Student> query = em.createQuery("SELECT s FROM Student s", Student.class);
            List<Student> students = query.getResultList();
            return students.stream().map(this::toDTO).collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    @Override
    public StudentDTO update(StudentDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Cannot update Student without id");
        }

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Student student = em.find(Student.class, dto.getId());
            if (student == null) {
                em.getTransaction().commit();
                return null;
            }

            student.setName(dto.getName());
            student.setEmail(dto.getEmail());
            student.setPhone(dto.getPhone());
            student.setEnrollmentDate(dto.getEnrollmentDate());

            // We could manipulate borrowings here based on dto.getBorrowedItemIds(),
            // but to keep responsibilities clear we handle borrow/unborrow in ItemDAO.

            em.getTransaction().commit();
            return toDTO(student);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public boolean delete(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Student student = em.find(Student.class, id);
            if (student == null) {
                em.getTransaction().commit();
                return false;
            }

            // Unassign all items from this student
            for (Item item : student.getBorrowedItems()) {
                item.setBorrower(null); // or student.removeBorrowedItem(item) in a safe copy
            }
            student.getBorrowedItems().clear();

            em.remove(student);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ------ Optional convenience borrowing methods on Student side ------

    /**
     * Convenience: assign an item to this student by IDs.
     * Internally just delegates to ItemDAO, so the logic lives in one place.
     */
    public StudentDTO assignItem(Long studentId, Long itemId, ItemDAO itemDAO) {
        itemDAO.assignToStudent(itemId, studentId);
        // Reload and return updated student
        return findById(studentId);
    }

    public StudentDTO unassignItem(Long studentId, Long itemId, ItemDAO itemDAO) {
        itemDAO.unassignFromStudent(itemId);
        return findById(studentId);
    }

    // ------ Mapping helper ------

    private StudentDTO toDTO(Student student) {
        List<Long> borrowedItemIds = student.getBorrowedItems().stream()
                .map(Item::getId)
                .collect(Collectors.toList());

        return new StudentDTO(
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getPhone(),
                student.getEnrollmentDate(),
                borrowedItemIds
        );
    }

    public List<StudentSummaryDTO> getStudentItemSummaries() {
        EntityManager em = emf.createEntityManager();
        try {
            // SUM and COUNT with LEFT JOIN so students with no items are included
            String jpql = "SELECT s.id, s.name, COALESCE(SUM(i.purchasePrice), 0), COUNT(i) " +
                    "FROM Student s LEFT JOIN s.borrowedItems i " +
                    "GROUP BY s.id, s.name";

            TypedQuery<Object[]> query = em.createQuery(jpql, Object[].class);
            List<Object[]> results = query.getResultList();

            return results.stream()
                    .map(row -> new StudentSummaryDTO(
                            (Long) row[0],
                            (String) row[1],
                            row[2] != null ? ((Number) row[2]).doubleValue() : 0.0,
                            ((Number) row[3]).intValue()
                    ))
                    .collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

}
