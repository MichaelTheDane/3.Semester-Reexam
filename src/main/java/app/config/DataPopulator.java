package app.config;

import app.entities.Item;
import app.entities.ItemCategory;
import app.entities.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;

import java.time.LocalDate;

public class DataPopulator {

    public static void populate() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // Avoid inserting duplicates if called multiple times
            TypedQuery<Long> countQuery =
                    em.createQuery("SELECT COUNT(s) FROM Student s", Long.class);
            Long studentCount = countQuery.getSingleResult();
            if (studentCount > 0) {
                em.getTransaction().commit();
                return;
            }

            // --- Create Students ---
            Student emma = new Student(
                    "Emma Nielsen",
                    "emma@example.com",
                    "12345678",
                    LocalDate.of(2023, 9, 1)
            );

            Student jonas = new Student(
                    "Jonas Madsen",
                    "jonas@example.com",
                    "87654321",
                    LocalDate.of(2022, 8, 15)
            );

            Student freja = new Student(
                    "Freja Lund",
                    "freja@example.com",
                    "11223344",
                    LocalDate.of(2023, 1, 20)
            );

            // --- Create Items ---
            Item dslr = new Item(
                    "DSLR Camera",
                    5000,
                    ItemCategory.VIDEO,
                    LocalDate.of(2022, 1, 10),
                    "High-quality DSLR camera"
            );

            Item vrHeadset = new Item(
                    "VR Headset",
                    4000,
                    ItemCategory.VR,
                    LocalDate.of(2022, 3, 5),
                    "Complete VR headset kit"
            );

            Item micKit = new Item(
                    "Microphone Kit",
                    1500,
                    ItemCategory.SOUND,
                    LocalDate.of(2022, 2, 12),
                    "Studio microphone kit"
            );

            // --- Wire up relationships ---
            // Example: Emma borrows DSLR + VR, Jonas borrows mic, Freja none
            emma.addBorrowedItem(dslr);
            emma.addBorrowedItem(vrHeadset);
            jonas.addBorrowedItem(micKit);

            // Persist students; items will cascade
            em.persist(emma);
            em.persist(jonas);
            em.persist(freja);

            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
