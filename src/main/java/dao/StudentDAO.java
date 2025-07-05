package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Student;

import java.util.List;

public class StudentDAO {
    private final EntityManager em;

    public StudentDAO(EntityManager em) {
        this.em = em;
    }

    // CREATE
    public void insert(Student s) {
        em.persist(s);
    }

    // READ
    public Student findById(Integer id) {
        return em.find(Student.class, id);
    }

    public Student findByUsernameAndPassword(String username, String password) {
        TypedQuery<Student> query = em.createQuery(
                "SELECT s FROM Student s WHERE s.username = :username AND s.password = :password",
                Student.class
        );
        query.setParameter("username", username);
        query.setParameter("password", password);
        return query.getResultStream().findFirst().orElse(null);
    }

    public Student findByUsername(String username) {
        TypedQuery<Student> query = em.createQuery(
                "SELECT s FROM Student s WHERE s.username = :username", Student.class
        );
        query.setParameter("username", username);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Student> findAll() {
        return em.createQuery("SELECT s FROM Student s", Student.class).getResultList();
    }

    // UPDATE
    public void updateById(Integer id, String noviUsername, String noviPassword) {
        Student student = findById(id);
        if (student != null) {
            if (noviUsername != null && !noviUsername.isBlank()) {
                student.setUsername(noviUsername);
            }
            if (noviPassword != null && !noviPassword.isBlank()) {
                student.setPassword(noviPassword);
            }
            em.merge(student);
        } else {
            System.out.println("Student s ID " + id + " nije pronađen.");
        }
    }

    // DELETE
    public void deleteById(Integer id) {
        Student student = findById(id);
        if (student != null) {
            em.remove(student);
        }
    }
}