package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import model.Nastavnik;

import java.util.List;

public class NastavnikDAO {
    private final EntityManager em;

    public NastavnikDAO(EntityManager em) {
        this.em = em;
    }

    //CREATE
    public void insert(Nastavnik n) {
        em.persist(n);
    }

    //READ
    public Nastavnik findById(Integer id){
        return em.find(Nastavnik.class,id);
    }

    public Nastavnik findByUsernameAndPassword(String username,String password){
        TypedQuery<Nastavnik> query=em.createQuery("SELECT n FROM Nastavnik n WHERE n.username= :username AND n.password= :password",Nastavnik.class);
        query.setParameter("username",username);
        query.setParameter("password",password);
        return query.getResultStream().findFirst().orElse(null);
    }

    public Nastavnik findByUsername(String username){
        TypedQuery<Nastavnik> query=em.createQuery("SELECT n FROM Nastavnik n WHERE n.username= :username", Nastavnik.class);
        query.setParameter("username",username);
        return query.getResultStream().findFirst().orElse(null);
    }

    public List<Nastavnik> findAll(){
        return em.createQuery("SELECT n FROM Nastavnik n",Nastavnik.class).getResultList();
    }
    //UPDATE
    public void updateById(Integer id,String noviUsername,String noviPassword){
        Nastavnik nastavnik=findById(id);
        if(nastavnik!=null){
            if(noviUsername!=null && !noviUsername.isBlank()){
                nastavnik.setUsername(noviUsername);
            }
            if (noviPassword != null && !noviPassword.isBlank()) {
                nastavnik.setPassword(noviPassword);
            }
            em.merge(nastavnik);
        }
        else {
            System.out.println("Nastavnik s ID " + id + " nije pronađen.");
        }
    }

    //DELETE
    public void deleteById(Integer id){
        Nastavnik nastavnik=findById(id);
        if(nastavnik!=null){
            em.remove(nastavnik);
        }
    }

    public List<Nastavnik> findNastavniciByPredmetId(Integer predmetId) {
        try {
            // JPQL upit koji koristi navigaciju kroz entitete definisanu u @ManyToMany vezi
            String jpql = "SELECT n FROM Nastavnik n JOIN n.predmeti p WHERE p.id = :predmetId";

            TypedQuery<Nastavnik> query = em.createQuery(jpql, Nastavnik.class);
            query.setParameter("predmetId", predmetId);

            return query.getResultList();
        } catch (Exception e) {
            // Logujte grešku
            e.printStackTrace();
            return List.of(); // Vrati praznu listu u slučaju greške
        }
    }
}
