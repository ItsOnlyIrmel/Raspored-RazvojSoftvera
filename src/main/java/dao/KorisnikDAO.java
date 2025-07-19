package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import model.Korisnik;
import util.JPAUtil;

public class KorisnikDAO {

    public static Korisnik login(String username, String password) {
        Korisnik korisnik = findByUsername(username);
        if (korisnik != null) {
            if (korisnik.getPassword().equals(password)) {  // Case-sensitive poređenje
                return korisnik;
            } else {
                return null; // Pogresna sifra
            }
        }
        return null;
    }


    public static Korisnik findByUsername(String username) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT k FROM Korisnik k WHERE k.username = :username";
            TypedQuery<Korisnik> query = em.createQuery(jpql, Korisnik.class);
            query.setParameter("username", username);
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }


}
