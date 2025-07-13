package service;

import dao.RezervacijaDAO;
import dao.SalaDAO;
import dto.RezervacijaDTO;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import mapper.RezervacijaMapper;
import model.Nastavnik;
import model.Rezervacija;
import model.Sala;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class NastavnikService {
    private final EntityManager em;
    private final Nastavnik nastavnik;
    private final RezervacijaDAO rezervacijaDAO;
    private final SalaDAO salaDAO;

    public NastavnikService(EntityManager em, Nastavnik nastavnik) {
        this.em = em;
        this.nastavnik = nastavnik;
        this.rezervacijaDAO = new RezervacijaDAO(em);
        this.salaDAO = new SalaDAO(em);
    }

    public boolean dodajRezervaciju(dto.RezervacijaDTO dto) {
        Sala sala = salaDAO.findById(dto.getSalaId());
        if (sala == null) return false;

        if (rezervacijaDAO.postojiKonflikt(dto.getDatum(), dto.getVrijemePocetka(), dto.getVrijemeKraja(), sala)) {
            return false;
        }

        Rezervacija r = RezervacijaMapper.fromDTO(dto, nastavnik, sala);
        System.out.println(">>> DTO: " + dto.getDatum() + " " + dto.getVrijemePocetka() + " " + dto.getVrijemeKraja() + " " + dto.getSvrha() + " salaId=" + dto.getSalaId());
        try {
            em.getTransaction().begin();
            rezervacijaDAO.insert(r);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace(); // ← OVDE vidiš šta ne valja
        }

        return true;
    }

    public boolean obrisiRezervaciju(Integer id) {
        Rezervacija r = rezervacijaDAO.findById(id);
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            rezervacijaDAO.delete(r);
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public boolean izmijeniRezervaciju(RezervacijaDTO dto) {
        Rezervacija r = rezervacijaDAO.findById(dto.getId());
        if (r != null && r.getNastavnik().getId().equals(nastavnik.getId())) {
            em.getTransaction().begin();
            r.setDatum(dto.getDatum());
            r.setVrijemePocetka(dto.getVrijemePocetka());
            r.setVrijemeKraja(dto.getVrijemeKraja());
            r.setSvrha(dto.getSvrha());
            em.getTransaction().commit();
            return true;
        }
        return false;
    }

    public List<RezervacijaDTO> getMojeRezervacije() {
        return rezervacijaDAO.findByNastavnik(nastavnik)
                .stream()
                .map(RezervacijaMapper::toDTO)
                .toList();
    }

    public List<RezervacijaDTO> getSveRezervacije(){
        return rezervacijaDAO.findAll()
                .stream()
                .map(RezervacijaMapper::toDTO)
                .toList();
    }

    public List<Sala> getSveSale() {
        return salaDAO.findAll();
    }
}
