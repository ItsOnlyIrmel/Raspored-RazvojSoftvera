package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import model.Korisnik;
import model.Prodekan;
import util.JPAUtil;

public class KorisnikDAO {

    public static final String PRODEKAN = "prodekan";

    public static Korisnik login(String username, String password) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            // Upit direktno na tabelu korisnici
            String jpql = "SELECT k FROM Korisnik k WHERE k.username = :username AND k.password = :password";
            TypedQuery<Korisnik> query = em.createQuery(jpql, Korisnik.class);
            query.setParameter("username", username);
            query.setParameter("password", password);

            Korisnik k = query.getSingleResult();
           // System.out.println("Login: " + k.getUsername() + " (" + k.getUloga() + ")");

            return k;

        } catch (NoResultException e) {
            System.out.println("Login neuspješan: " + username);
            return null;
        } finally {
            em.close();
        }
    }
}
