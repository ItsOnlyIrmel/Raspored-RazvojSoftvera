package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import model.Predmet;
import java.util.List;

public class PredmetDAO {
    private EntityManager em;

    public PredmetDAO(EntityManager em){
        this.em=em;
    }

    public void insert(Predmet predmet){
        em.persist(predmet); //insert u bazu
    }

    public Predmet findId(Long id){
        return em.find(Predmet.class,id);
    }

    public Predmet update(Predmet predmet){
        return em.merge(predmet);
    }

    public void delete(Predmet predmet){
        Predmet managed = em.find(Predmet.class, predmet.getId());
        if (managed != null) {
            em.remove(managed);
        } else {
            System.out.println("Predmet ne postoji u bazi.");
        }
    }

    public List<Predmet> findAll(){
        TypedQuery<Predmet> query = em.createQuery("SELECT p FROM Predmet p", Predmet.class);
        return query.getResultList(); //JPQL -> SQL sa getResultList -svaki red u bazi-> jedan objekat Predmet
    }
}
