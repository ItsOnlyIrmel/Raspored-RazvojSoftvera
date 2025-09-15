package service;

import dao.NastavnikDAO;
import dao.RasporedDAO;
import dao.RezervacijaDAO;
import dao.SalaDAO;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.TypedQuery;
import mapper.RezervacijaMapper;
import model.*;
import util.JPAUtil;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class NastavnikService {
    private final EntityManager em;
    private final RezervacijaDAO rezervacijaDAO;
    private final RasporedDAO rasporedDAO;
    private final SalaDAO salaDAO;
    private final NastavnikDAO nastavnikDAO;

    public NastavnikService() {
        this.em = JPAUtil.getEntityManager();
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.rasporedDAO = new RasporedDAO(em);
        this.salaDAO = new SalaDAO(em);
        this.nastavnikDAO = new NastavnikDAO(em);
    }

    public NastavnikService(Nastavnik nastavnik) {
        this.em = JPAUtil.getEntityManager();
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.rasporedDAO = new RasporedDAO(em);
        this.salaDAO = new SalaDAO(em);
        this.nastavnikDAO = new NastavnikDAO(em);
    }

    public boolean dodajRezervaciju(RezervacijaDTO dto) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Nastavnik nastavnik = nastavnikDAO.findById(dto.getNastavnikId());
            Sala sala = salaDAO.findById(dto.getSalaId());

            if (nastavnik == null) {
                System.err.println("Greska: Nastavnik sa ID " + dto.getNastavnikId() + " nije pronađen.");
                transaction.rollback();
                return false;
            }

            if (sala == null) {
                System.err.println("Greska: Sala sa ID " + dto.getSalaId() + " nije pronađena.");
                transaction.rollback();
                return false;
            }

            if (postojiKonfliktKodDodavanja(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), sala.getId(), nastavnik.getId(), dto.getId())) {
                System.err.println("Greska: Vremenski slot je zauzet.");
                transaction.rollback();
                return false;
            }

            Rezervacija novaRezervacija = RezervacijaMapper.fromDTO(dto, nastavnik, sala);
            rezervacijaDAO.insert(novaRezervacija);

            transaction.commit();
            return true;
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }


    public boolean obrisiRezervaciju(Integer id) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Rezervacija rezervacija = rezervacijaDAO.findById(id);
            if (rezervacija != null) {
                rezervacijaDAO.delete(rezervacija);
                transaction.commit();
                return true;
            } else {
                transaction.rollback();
                return false;
            }
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            return false;
        }
    }

    public void izmijeniRezervaciju(RezervacijaDTO dto) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            Rezervacija r = em.find(Rezervacija.class, dto.getId());

            if (r == null) {
                throw new RuntimeException("Rezervacija sa ID-om " + dto.getId() + " ne postoji.");
            }

            postojiKonflikt(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), dto.getSalaId(), dto.getNastavnikId(), dto.getId());

            Sala novaSala = em.find(Sala.class, dto.getSalaId());
            if (novaSala == null) throw new RuntimeException("Odabrana sala ne postoji.");

            r.setDatum(dto.getDatum());
            r.setVrijemePocetka(dto.getVrijemePocetka());
            r.setVrijemeKraja(dto.getVrijemeKraja());
            r.setSvrha(dto.getSvrha());
            r.setSala(novaSala);

            em.merge(r);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
                throw e;
            }
            throw new RuntimeException("Greška prilikom izmjene rezervacije: " + e.getMessage(), e);
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /*
        public boolean postojiKonflikt(LocalDate datum, LocalTime pocetak, LocalTime kraj, Integer salaId, Integer nastavnikId) {
            boolean rasporedKonflikt = rasporedDAO.isTimeSlotOccupied(datum, pocetak, kraj, salaId, nastavnikId);
            boolean rezervacijaKonflikt = rezervacijaDAO.postojiKonflikt(datum, pocetak, kraj, salaId, nastavnikId);
            return rasporedKonflikt || rezervacijaKonflikt;
        }
    */
    public void postojiKonflikt(LocalDate datum, LocalTime vrijemePocetka, LocalTime vrijemeKraja, Integer salaId, Integer nastavnikId, Integer idRezervacijeZaIzuzeti) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpqlRezervacijeBuilder = new StringBuilder(
                    "SELECT COUNT(r) FROM Rezervacija r WHERE r.datum = :datum " +
                            "AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRezervacijeBuilder.append("r.sala.id = :salaId");
            if (nastavnikId != null) {
                jpqlRezervacijeBuilder.append(" OR r.nastavnik.id = :nastavnikId");
            }
            jpqlRezervacijeBuilder.append(")");

            if (idRezervacijeZaIzuzeti != null) {
                jpqlRezervacijeBuilder.append(" AND r.id != :rezervacijaId");
            }

            TypedQuery<Long> queryRezervacije = em.createQuery(jpqlRezervacijeBuilder.toString(), Long.class);
            queryRezervacije.setParameter("datum", datum);
            queryRezervacije.setParameter("salaId", salaId);
            queryRezervacije.setParameter("pocetak", vrijemePocetka);
            queryRezervacije.setParameter("kraj", vrijemeKraja);
            if (nastavnikId != null) {
                queryRezervacije.setParameter("nastavnikId", nastavnikId);
            }
            if (idRezervacijeZaIzuzeti != null) {
                queryRezervacije.setParameter("rezervacijaId", idRezervacijeZaIzuzeti);
            }

            if (queryRezervacije.getSingleResult() > 0) {
                throw new RuntimeException("Konflikt pronađen: Sala ili nastavnik su već zauzeti drugom rezervacijom u to vrijeme.");
            }


            DayOfWeek danOfWeek = datum.getDayOfWeek();
            String danUSedmiciString = mapirajDan(danOfWeek);
            if (danUSedmiciString == null) return;

            StringBuilder jpqlRasporedBuilder = new StringBuilder(
                    "SELECT rasp FROM Raspored rasp WHERE rasp.dan = :dan " +
                            "AND NOT (rasp.vrijeme_kraja <= :pocetak OR rasp.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRasporedBuilder.append("rasp.sala.id = :salaId");
            if (nastavnikId != null) {
                jpqlRasporedBuilder.append(" OR rasp.nastavnik.id = :nastavnikId");
            }
            jpqlRasporedBuilder.append(")");

            TypedQuery<Raspored> queryRaspored = em.createQuery(jpqlRasporedBuilder.toString(), Raspored.class);
            queryRaspored.setParameter("dan", danUSedmiciString);
            queryRaspored.setParameter("salaId", salaId);
            queryRaspored.setParameter("pocetak", vrijemePocetka);
            queryRaspored.setParameter("kraj", vrijemeKraja);
            if (nastavnikId != null) {
                queryRaspored.setParameter("nastavnikId", nastavnikId);
            }

            List<Raspored> potencijalniKonflikti = queryRaspored.getResultList();

            if (potencijalniKonflikti.isEmpty()) {
            }

            for (Raspored pravilo : potencijalniKonflikti) {
                LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());

                if (!datum.isBefore(graniceSemestra[0]) && !datum.isAfter(graniceSemestra[1])) {
                    throw new RuntimeException("Konflikt pronađen: Sala ili nastavnik su već zauzeti drugim terminom u to vrijeme.");
                }
            }
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public boolean postojiKonfliktKodDodavanja(LocalDate datum, LocalTime vrijemePocetka, LocalTime vrijemeKraja, Integer salaId, Integer nastavnikId, Integer idRezervacijeZaIzuzeti) {
        EntityManager em = JPAUtil.getEntityManager();

        try {
            StringBuilder jpqlRezervacijeBuilder = new StringBuilder(
                    "SELECT COUNT(r) FROM Rezervacija r WHERE r.datum = :datum " +
                            "AND NOT (r.vrijeme_kraja <= :pocetak OR r.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRezervacijeBuilder.append("r.sala.id = :salaId");

            if (nastavnikId != null) {
                jpqlRezervacijeBuilder.append(" OR r.nastavnik.id = :nastavnikId");
            }
            jpqlRezervacijeBuilder.append(")");

            if (idRezervacijeZaIzuzeti != null) {
                jpqlRezervacijeBuilder.append(" AND r.id != :rezervacijaId");
            }

            TypedQuery<Long> queryRezervacije = em.createQuery(jpqlRezervacijeBuilder.toString(), Long.class);
            queryRezervacije.setParameter("datum", datum);
            queryRezervacije.setParameter("salaId", salaId);
            queryRezervacije.setParameter("pocetak", vrijemePocetka);
            queryRezervacije.setParameter("kraj", vrijemeKraja);

            if (nastavnikId != null) {
                queryRezervacije.setParameter("nastavnikId", nastavnikId);
            }

            if (idRezervacijeZaIzuzeti != null) {
                queryRezervacije.setParameter("rezervacijaId", idRezervacijeZaIzuzeti);
            }

            if (queryRezervacije.getSingleResult() > 0) {
                throw new RuntimeException("Konflikt pronađen: Sala ili nastavnik su već zauzeti drugom rezervacijom u to vrijeme.");
            }

            DayOfWeek danOfWeek = datum.getDayOfWeek();
            String danUSedmiciString = mapirajDan(danOfWeek);
            if (danUSedmiciString == null) return false;

            StringBuilder jpqlRasporedBuilder = new StringBuilder(
                    "SELECT rasp FROM Raspored rasp WHERE rasp.dan = :dan " +
                            "AND NOT (rasp.vrijeme_kraja <= :pocetak OR rasp.vrijeme_pocetka >= :kraj) " +
                            "AND ("
            );
            jpqlRasporedBuilder.append("rasp.sala.id = :salaId");

            if (nastavnikId != null) {
                jpqlRasporedBuilder.append(" OR rasp.nastavnik.id = :nastavnikId");
            }
            jpqlRasporedBuilder.append(")");

            TypedQuery<Raspored> queryRaspored = em.createQuery(jpqlRasporedBuilder.toString(), Raspored.class);
            queryRaspored.setParameter("dan", danUSedmiciString);
            queryRaspored.setParameter("salaId", salaId);
            queryRaspored.setParameter("pocetak", vrijemePocetka);
            queryRaspored.setParameter("kraj", vrijemeKraja);

            if (nastavnikId != null) {
                queryRaspored.setParameter("nastavnikId", nastavnikId);
            }

            List<Raspored> potencijalniKonflikti = queryRaspored.getResultList();
            if (potencijalniKonflikti.isEmpty()) {
                return false;
            }

            for (Raspored pravilo : potencijalniKonflikti) {
                LocalDate[] graniceSemestra = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());
                if (!datum.isBefore(graniceSemestra[0]) && !datum.isAfter(graniceSemestra[1])) {
                    System.err.println("Konflikt pronađen: Termin se poklapa sa stavkom iz stalnog rasporeda koja je aktivna na taj datum.");
                    return true;
                }
            }
            return false;

        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    public Rezervacija findRezervacijaById(Integer id) {
        return rezervacijaDAO.findById(id);
    }

    public List<Raspored> getRasporedZaNastavnika(int nastavnikId) {
        return rasporedDAO.findByNastavnik(nastavnikId);
    }

    public List<Rezervacija> getMojeRezervacije(Integer nastavnikId) {
        Nastavnik n = nastavnikDAO.findById(nastavnikId);
        if (n != null) {
            return rezervacijaDAO.findByNastavnik(n);
        }
        return List.of();
    }

    public List<Rezervacija> getSveRezervacije() {
        return rezervacijaDAO.findAll();
    }

    public List<Sala> getSveSale() {
        return salaDAO.findAll();
    }

    public Sala getSalaByNaziv(String naziv) {
        return salaDAO.findByNaziv(naziv);
    }

    private String mapirajDan(DayOfWeek dan) {
        return switch (dan) {
            case MONDAY -> "PONEDJELJAK";
            case TUESDAY -> "UTORAK";
            case WEDNESDAY -> "SRIJEDA";
            case THURSDAY -> "ČETVRTAK";
            case FRIDAY -> "PETAK";
            case SATURDAY -> "SUBOTA";
            case SUNDAY -> "NEDJELJA";
        };
    }

    public Set<String> getDayNamesForMonth(int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);
        return ym.atDay(1).datesUntil(ym.atEndOfMonth().plusDays(1))
                .map(LocalDate::getDayOfWeek)
                .map(this::mapirajDan)
                .collect(Collectors.toSet());
    }

    private LocalDate[] getGraniceSemestra(int akademskaGodina, Semestar semestar) {
        LocalDate pocetak, kraj;
        if (semestar.getNaziv().equalsIgnoreCase("Zimski")) {
            // Zimski semestar počinje 1. oktobra
            pocetak = LocalDate.of(akademskaGodina, 10, 1);
            // a završava 31. januara
            kraj = LocalDate.of(akademskaGodina + 1, 1, 31);
        } else {
            // Ljetni semestar počinje 15. februara sljedeće kalendarske godine
            pocetak = LocalDate.of(akademskaGodina + 1, 2, 15);
            // a završava 31. maja te godine
            kraj = LocalDate.of(akademskaGodina + 1, 5, 31);
        }
        return new LocalDate[]{pocetak, kraj};
    }

    private DayOfWeek konvertujDan(String dan) {
        return switch (dan) {
            case "PONEDJELJAK" -> DayOfWeek.MONDAY;
            case "UTORAK" -> DayOfWeek.TUESDAY;
            case "SRIJEDA" -> DayOfWeek.WEDNESDAY;
            case "ČETVRTAK" -> DayOfWeek.THURSDAY;
            case "PETAK" -> DayOfWeek.FRIDAY;
            case "SUBOTA" -> DayOfWeek.SATURDAY;
            default -> throw new IllegalArgumentException("Nepoznat dan.");
        };
    }

    public List<Raspored> getRasporedZaMjesece(Integer nastavnikId, int mjesec, int godina) {
        RasporedDAO rasporedDAO = new RasporedDAO(em);
        List<Raspored> pravila = rasporedDAO.findByNastavnik(nastavnikId);
        List<Raspored> rezultat = new ArrayList<>();

        LocalDate prviDanMjeseca = LocalDate.of(godina, mjesec, 1);
        LocalDate zadnjiDanMjeseca = prviDanMjeseca.withDayOfMonth(prviDanMjeseca.lengthOfMonth());

        for (Raspored pravilo : pravila) {
            LocalDate[] granice = getGraniceSemestra(pravilo.getAkademskaGodina(), pravilo.getGrupa().getSemestar());

            if (granice[1].isBefore(prviDanMjeseca) || granice[0].isAfter(zadnjiDanMjeseca))
                continue;

            LocalDate dan = prviDanMjeseca.with(java.time.temporal.TemporalAdjusters.firstInMonth(konvertujDan(pravilo.getDan())));
            while (!dan.isAfter(zadnjiDanMjeseca)) {
                if (!dan.isBefore(granice[0]) && !dan.isAfter(granice[1])) {
                    Raspored kopija = new Raspored();
                    kopija.setDan(pravilo.getDan());
                    kopija.setVrijemePocetka(pravilo.getVrijemePocetka());
                    kopija.setVrijemeKraja(pravilo.getVrijemeKraja());
                    kopija.setTipCasa(pravilo.getTipCasa());
                    kopija.setGrupa(pravilo.getGrupa());
                    kopija.setSala(pravilo.getSala());
                    kopija.setNastavnik(pravilo.getNastavnik());
                    kopija.setPredmet(pravilo.getPredmet());
                    kopija.setAkademskaGodina(pravilo.getAkademskaGodina());
                    kopija.setDatum(dan);
                    rezultat.add(kopija);
                }
                dan = dan.plusWeeks(1);
            }
        }
        return rezultat;
    }


    // Unutar NastavnikService.java
    public List<Raspored> getRasporedZaMjesece(int nastavnikId, int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);

        // Prvo, dohvatite sve stalne rasporede za tog nastavnika
        List<Raspored> stalniRasporedi = em.createQuery("""
                        SELECT r FROM Raspored r
                        WHERE r.nastavnik.id = :nastavnikId
                        """, Raspored.class)
                .setParameter("nastavnikId", nastavnikId)
                .getResultList();

        List<Raspored> terminiUMjesecu = new ArrayList<>();
        LocalDate prviDanUMjesecu = ym.atDay(1);
        LocalDate zadnjiDanUMjesecu = ym.atEndOfMonth();

        // Iterirajte kroz svaki dan u mjesecu
        for (LocalDate datum = prviDanUMjesecu; !datum.isAfter(zadnjiDanUMjesecu); datum = datum.plusDays(1)) {
            // Pronađite ispravan dan u sedmici
            String danUSedmici = mapirajDan(datum.getDayOfWeek());

            // Pronađite raspored koji odgovara tom danu
            for (Raspored pravilo : stalniRasporedi) {
                if (pravilo.getDan().equals(danUSedmici)) {
                    // Kreirajte "virtuelni" raspored za ovaj datum
                    Raspored virtuelniTermin = new Raspored();
                    virtuelniTermin.setId(pravilo.getId()); // Opcionalno, ali korisno za identifikaciju
                    virtuelniTermin.setDan(pravilo.getDan());
                    virtuelniTermin.setVrijemePocetka(pravilo.getVrijemePocetka());
                    virtuelniTermin.setVrijemeKraja(pravilo.getVrijemeKraja());
                    virtuelniTermin.setTipCasa(pravilo.getTipCasa());
                    virtuelniTermin.setGrupa(pravilo.getGrupa());
                    virtuelniTermin.setSala(pravilo.getSala());
                    virtuelniTermin.setNastavnik(pravilo.getNastavnik());
                    virtuelniTermin.setPredmet(pravilo.getPredmet());
                    virtuelniTermin.setAkademskaGodina(pravilo.getAkademskaGodina());

                    // Ključno: postavite datum
                    virtuelniTermin.setDatum(datum);

                    terminiUMjesecu.add(virtuelniTermin);
                }
            }
        }

        // Vratite listu sa svim instancama rasporeda za svaki dan u mjesecu
        return terminiUMjesecu;
    }

    public List<Rezervacija> getRezervacijeZaMjesec(int nastavnikId, int mjesec, int godina) {
        EntityManager em = JPAUtil.getEntityManager();
        YearMonth ym = YearMonth.of(godina, mjesec);
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        return em.createQuery("""
                        SELECT r FROM Rezervacija r
                        WHERE r.nastavnik.id = :nastavnikId
                        AND r.datum >= :start AND r.datum <= :end
                        ORDER BY r.datum, r.vrijeme_pocetka
                        """, Rezervacija.class)
                .setParameter("nastavnikId", nastavnikId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getResultList();
    }

    public void obrisiSveRezervacijeZaNastavnika(Integer nastavnikId) {
        EntityTransaction transaction = em.getTransaction();
        try {
            transaction.begin();
            em.createQuery("DELETE FROM Rezervacija r WHERE r.nastavnik.id = :nastavnikId")
                    .setParameter("nastavnikId", nastavnikId)
                    .executeUpdate();
            transaction.commit();
        } catch (Exception e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
            throw new RuntimeException("Greška prilikom brisanja rezervacija.");
        }
    }
}