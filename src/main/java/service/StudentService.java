package service;

import dao.RasporedDAO;
import dto.GrupaDTO;
import dto.NastavnikDTO;
import dto.PredmetDTO;
import dto.RasporedDTO;
import jakarta.persistence.*;
import mapper.RasporedMapper;
import model.*;
import util.JPAUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class StudentService {
   // private EntityManagerFactory emf = Persistence.createEntityManagerFactory();
    public List<Raspored> filtrirajRaspored(String godina, String usmjerenje, String predmet, String nastavnik, String dan, String tipCasa) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder queryStr = new StringBuilder("SELECT r FROM Raspored r WHERE 1=1");

            if (godina != null && !godina.isEmpty()) {
                queryStr.append(" AND r.grupa.godina = :godina");
            }
            if (usmjerenje != null && !usmjerenje.isEmpty()) {
                queryStr.append(" AND r.grupa.usmjerenje.naziv = :usmjerenje");
            }
            if (predmet != null && !predmet.isEmpty()) {
                queryStr.append(" AND r.predmet.naziv = :predmet");
            }
            if (nastavnik != null && !nastavnik.isEmpty()) {
                queryStr.append(" AND CONCAT(r.nastavnik.ime, ' ', r.nastavnik.prezime) = :nastavnik");
            }
            if (dan != null && !dan.isEmpty()) {
                queryStr.append(" AND r.dan = :dan");
            }
            if (tipCasa != null && !tipCasa.isEmpty()) {
                queryStr.append(" AND r.tipCasa = :tipCasa");
            }

            TypedQuery<Raspored> query = em.createQuery(queryStr.toString(), Raspored.class);

            if (godina != null && !godina.isEmpty()) query.setParameter("godina", godina);
            if (usmjerenje != null && !usmjerenje.isEmpty()) query.setParameter("usmjerenje", usmjerenje);
            if (predmet != null && !predmet.isEmpty()) query.setParameter("predmet", predmet);
            if (nastavnik != null && !nastavnik.isEmpty()) query.setParameter("nastavnik", nastavnik);
            if (dan != null && !dan.isEmpty()) query.setParameter("dan", dan);
            if (tipCasa != null && !tipCasa.isEmpty()) query.setParameter("tipCasa", model.TipGrupe.valueOf(tipCasa));

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public List<PredmetDTO> getSviPredmetiDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Predmet> predmeti = em.createQuery("SELECT p FROM Predmet p", Predmet.class).getResultList();
        List<PredmetDTO> dtoList = new ArrayList<>();
        for (Predmet p : predmeti) {
            PredmetDTO dto = new PredmetDTO();
            dto.setId(p.getId());
            dto.setNaziv(p.getNaziv());
            // Ostala polja ako treba
            dtoList.add(dto);
        }
        return dtoList;
    }

    public List<NastavnikDTO> getSviNastavniciDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Nastavnik> nastavnici = em.createQuery("SELECT n FROM Nastavnik n", Nastavnik.class).getResultList();
        List<NastavnikDTO> dtoList = new ArrayList<>();
        for (Nastavnik n : nastavnici) {
            NastavnikDTO dto = new NastavnikDTO();
            dto.setId(n.getId());
            dto.setUsername(n.getUsername()); // ili getUsername ako želiš
            dtoList.add(dto);
        }
        return dtoList;
    }

    public List<GrupaDTO> getSveGrupeDTO() {
        EntityManager em = JPAUtil.getEntityManager();
        List<Grupa> grupe = em.createQuery("SELECT g FROM Grupa g JOIN FETCH g.semestar JOIN FETCH g.predmet JOIN FETCH g.nastavnik", Grupa.class).getResultList();
        List<GrupaDTO> dtoList = new ArrayList<>();
        for (Grupa g : grupe) {
            GrupaDTO dto = new GrupaDTO();
            dto.setId(g.getId());
            dto.setOznaka(g.getOznaka());
            dto.setTip(g.getTip());
            //dto.setPredmet(g.getPredmet());
            dto.setSemestar(g.getSemestar());
            //dto.setNastavnik(g.getNastavnik());
            dtoList.add(dto);
        }
        return dtoList;
    }


    public List<RasporedDTO> filtrirajRaspored1(
            List<Integer> predmetIds,
            List<Integer> nastavnikIds,
            List<Integer> salaIds,
            List<Integer> grupaIds,
            List<TipGrupe> tipoviCasa,
            List<Integer> semestarGodine,
            List<Integer> usmjerenjeIds,
            List<String> dani
    ) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder hql = new StringBuilder("SELECT r FROM Raspored r WHERE 1=1");

            if (predmetIds != null && !predmetIds.isEmpty()) {
                hql.append(" AND r.predmet.id IN :predmetIds");
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                hql.append(" AND r.nastavnik.id IN :nastavnikIds");
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                hql.append(" AND r.sala.id IN :salaIds");
            }
            if (grupaIds != null && !grupaIds.isEmpty()) {
                hql.append(" AND r.grupa.id IN :grupaIds");
            }
            if (tipoviCasa != null && !tipoviCasa.isEmpty()) {
                hql.append(" AND r.tipCasa IN :tipoviCasa");
            }
            if (semestarGodine != null && !semestarGodine.isEmpty()) {
                hql.append(" AND r.grupa.semestar.akademskaGodina IN :semestarGodine");
            }
            if (usmjerenjeIds != null && !usmjerenjeIds.isEmpty()) {
                hql.append(" AND r.predmet.usmjerenje.id IN :usmjerenjeIds");
            }
            if (dani != null && !dani.isEmpty()) {
                hql.append(" AND r.dan IN :dani");
            }

            TypedQuery<Raspored> query = em.createQuery(hql.toString(), Raspored.class);

            if (predmetIds != null && !predmetIds.isEmpty()) {
                query.setParameter("predmetIds", predmetIds);
            }
            if (nastavnikIds != null && !nastavnikIds.isEmpty()) {
                query.setParameter("nastavnikIds", nastavnikIds);
            }
            if (salaIds != null && !salaIds.isEmpty()) {
                query.setParameter("salaIds", salaIds);
            }
            if (grupaIds != null && !grupaIds.isEmpty()) {
                query.setParameter("grupaIds", grupaIds);
            }
            if (tipoviCasa != null && !tipoviCasa.isEmpty()) {
                query.setParameter("tipoviCasa", tipoviCasa);
            }
            if (semestarGodine != null && !semestarGodine.isEmpty()) {
                query.setParameter("semestarGodine", semestarGodine);
            }
            if (usmjerenjeIds != null && !usmjerenjeIds.isEmpty()) {
                query.setParameter("usmjerenjeIds", usmjerenjeIds);
            }
            if (dani != null && !dani.isEmpty()) {
                query.setParameter("dani", dani);
            }

            List<Raspored> rez = query.getResultList();
            return rez.stream()
                    .map(RasporedMapper::toDTO)
                    .collect(Collectors.toList());
        } finally {
            em.close();
        }
    }

    public List<RasporedDTO> filtrirajRasporedDTO(
            String godinaStr,
            String usmjerenjeNaziv,
            String predmetNaziv,
            String nastavnikImePrezime,
            String dan,
            TipGrupe tipCasa
    ) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            List<Integer> godine = new ArrayList<>();
            if (godinaStr != null && !godinaStr.isEmpty()) {
                try {
                    godine.add(Integer.parseInt(godinaStr));
                } catch (NumberFormatException ignored) {}
            }

            List<Integer> usmjerenjeIds = new ArrayList<>();
            if (usmjerenjeNaziv != null && !usmjerenjeNaziv.isEmpty()) {
                Integer id = em.createQuery(
                                "SELECT u.id FROM Usmjerenje u WHERE u.naziv = :naziv", Integer.class)
                        .setParameter("naziv", usmjerenjeNaziv)
                        .getSingleResult();
                usmjerenjeIds.add(id);
            }

            List<Integer> predmetIds = new ArrayList<>();
            if (predmetNaziv != null && !predmetNaziv.isEmpty()) {
                Integer id = em.createQuery(
                                "SELECT p.id FROM Predmet p WHERE p.naziv = :naziv", Integer.class)
                        .setParameter("naziv", predmetNaziv)
                        .getSingleResult();
                predmetIds.add(id);
            }

            List<Integer> nastavnikIds = new ArrayList<>();
            if (nastavnikImePrezime != null && !nastavnikImePrezime.isEmpty()) {
                String[] dijelovi = nastavnikImePrezime.split(" ");
                if (dijelovi.length >= 2) {
                    String ime = dijelovi[0];
                    String prezime = dijelovi[1];
                    Integer id = em.createQuery(
                                    "SELECT n.id FROM Nastavnik n WHERE n.username = :username", Integer.class)
                            .getSingleResult();
                    nastavnikIds.add(id);
                }
            }

            List<String> dani = (dan != null && !dan.isEmpty()) ? List.of(dan) : new ArrayList<>();
            List<TipGrupe> tipoviCasa = (tipCasa != null) ?
                    List.of(TipGrupe.valueOf(tipCasa.toString())) : new ArrayList<>();


            return filtrirajRaspored1(
                    predmetIds,
                    nastavnikIds,
                    null, // salaIds
                    null, // grupaIds
                    tipoviCasa,
                    godine,
                    usmjerenjeIds,
                    dani
            );

        } catch (NoResultException e) {
            return new ArrayList<>(); // nijedan rezultat
        } finally {
            em.close();
        }
    }


}
