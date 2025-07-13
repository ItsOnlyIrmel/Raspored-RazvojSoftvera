package mapper;

import dto.RezervacijaDTO;
import model.Rezervacija;
import model.Nastavnik;
import model.Sala;

public class RezervacijaMapper {
    public static Rezervacija fromDTO(RezervacijaDTO dto, Nastavnik nastavnik, Sala sala) {
        Rezervacija r = new Rezervacija();
        r.setDatum(dto.getDatum());
        r.setVrijemePocetka(dto.getVrijemePocetka());
        r.setVrijemeKraja(dto.getVrijemeKraja());
        r.setSvrha(dto.getSvrha());
        r.setNastavnik(nastavnik);
        r.setSala(sala);
        return r;
    }

    public static RezervacijaDTO toDTO(Rezervacija r) {
        RezervacijaDTO dto = new RezervacijaDTO();
        dto.setId(r.getId());
        dto.setDatum(r.getDatum());
        dto.setVrijemePocetka(r.getVrijemePocetka());
        dto.setVrijemeKraja(r.getVrijemeKraja());
        dto.setSvrha(r.getSvrha());
        dto.setNastavnikId(r.getNastavnik().getId());
        dto.setSalaId(r.getSala().getId());
        return dto;
    }
}
