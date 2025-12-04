package app.persistence;

import app.config.HibernateConfig;
import app.dto.ItemDTO;
import app.entities.Item;
import app.entities.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.stream.Collectors;

public class ItemDAO implements IDAO<ItemDTO, Long> {

    private final EntityManagerFactory emf;

    public ItemDAO() {
        this.emf = HibernateConfig.getEntityManagerFactory();
    }

    @Override
    public ItemDTO create(ItemDTO dto) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Item item = new Item();
            item.setName(dto.getName());
            item.setPurchasePrice(dto.getPurchasePrice());
            item.setCategory(dto.getCategory());
            item.setAcquisitionDate(dto.getAcquisitionDate());
            item.setDescription(dto.getDescription());

            if (dto.getBorrowerId() != null) {
                Student borrower = em.find(Student.class, dto.getBorrowerId());
                if (borrower == null) {
                    throw new IllegalArgumentException("Student with id " + dto.getBorrowerId() + " not found");
                }
                borrower.addBorrowedItem(item); // keeps both sides in sync
            }

            em.persist(item);

            em.getTransaction().commit();
            return toDTO(item);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public ItemDTO findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            Item item = em.find(Item.class, id);
            return item != null ? toDTO(item) : null;
        } finally {
            em.close();
        }
    }

    @Override
    public List<ItemDTO> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Item> query = em.createQuery("SELECT i FROM Item i", Item.class);
            List<Item> items = query.getResultList();
            return items.stream().map(this::toDTO).collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    @Override
    public ItemDTO update(ItemDTO dto) {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Cannot update Item without id");
        }

        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Item item = em.find(Item.class, dto.getId());
            if (item == null) {
                em.getTransaction().commit(); // nothing changed
                return null;
            }

            item.setName(dto.getName());
            item.setPurchasePrice(dto.getPurchasePrice());
            item.setCategory(dto.getCategory());
            item.setAcquisitionDate(dto.getAcquisitionDate());
            item.setDescription(dto.getDescription());

            // Borrower changes: null => unassign, non-null => assign to that student
            Long newBorrowerId = dto.getBorrowerId();
            Student currentBorrower = item.getBorrower();

            if (newBorrowerId == null) {
                // Unassign if currently borrowed
                if (currentBorrower != null) {
                    currentBorrower.removeBorrowedItem(item);
                }
            } else {
                if (currentBorrower == null || !currentBorrower.getId().equals(newBorrowerId)) {
                    // Move to another student
                    if (currentBorrower != null) {
                        currentBorrower.removeBorrowedItem(item);
                    }
                    Student newBorrower = em.find(Student.class, newBorrowerId);
                    if (newBorrower == null) {
                        throw new IllegalArgumentException("Student with id " + newBorrowerId + " not found");
                    }
                    newBorrower.addBorrowedItem(item);
                }
            }

            em.getTransaction().commit();
            return toDTO(item);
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

            Item item = em.find(Item.class, id);
            if (item == null) {
                em.getTransaction().commit();
                return false;
            }

            // Ensure relationship is cleaned up on the owning Student
            if (item.getBorrower() != null) {
                item.getBorrower().removeBorrowedItem(item);
            }

            em.remove(item);
            em.getTransaction().commit();
            return true;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ------ Borrowing methods (assign/unassign) ------

    /**
     * Assign item to a student (borrow).
     */
    public ItemDTO assignToStudent(Long itemId, Long studentId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Item item = em.find(Item.class, itemId);
            if (item == null) {
                throw new IllegalArgumentException("Item with id " + itemId + " not found");
            }

            Student student = em.find(Student.class, studentId);
            if (student == null) {
                throw new IllegalArgumentException("Student with id " + studentId + " not found");
            }

            // If currently borrowed by someone else, remove from that student first
            if (item.getBorrower() != null && !item.getBorrower().getId().equals(studentId)) {
                item.getBorrower().removeBorrowedItem(item);
            }

            student.addBorrowedItem(item);

            em.getTransaction().commit();
            return toDTO(item);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    /**
     * Unassign item from whichever student currently has it.
     */
    public ItemDTO unassignFromStudent(Long itemId) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();

            Item item = em.find(Item.class, itemId);
            if (item == null) {
                throw new IllegalArgumentException("Item with id " + itemId + " not found");
            }

            if (item.getBorrower() != null) {
                item.getBorrower().removeBorrowedItem(item);
            }

            em.getTransaction().commit();
            return toDTO(item);
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // ------ Mapping helpers ------

    private ItemDTO toDTO(Item item) {
        Long borrowerId = item.getBorrower() != null ? item.getBorrower().getId() : null;

        return new ItemDTO(
                item.getId(),
                item.getName(),
                item.getPurchasePrice(),
                item.getCategory(),
                item.getAcquisitionDate(),
                item.getDescription(),
                borrowerId
        );
    }

    public List<ItemDTO> findByCategory(app.entities.ItemCategory category) {
        EntityManager em = emf.createEntityManager();
        try {
            TypedQuery<Item> query = em.createQuery(
                    "SELECT i FROM Item i WHERE i.category = :category",
                    Item.class
            );
            query.setParameter("category", category);
            List<Item> items = query.getResultList();
            return items.stream().map(this::toDTO).collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

}
