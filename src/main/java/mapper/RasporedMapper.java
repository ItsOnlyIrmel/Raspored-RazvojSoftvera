package mapper;

import dto.RasporedDTO;
import model.*;

public class RasporedMapper {
    public static RasporedDTO toDTO(Raspored r) {
        RasporedDTO dto = new RasporedDTO();
        dto.setId(r.getId());
        dto.setDan(r.getDan());
        dto.setVrijemePocetka(r.getVrijemePocetka());
        dto.setVrijemeKraja(r.getVrijemeKraja());
        dto.setTipCasa(r.getTipCasa());
        dto.setPredmetId(r.getPredmet() != null ? r.getPredmet().getId() : null);
        dto.setSalaId(r.getSala() != null ? r.getSala().getId() : null);
        dto.setGrupaId(r.getGrupa() != null ? r.getGrupa().getId() : null);
        dto.setNastavnikId(r.getNastavnik() != null ? r.getNastavnik().getId() : null);
        dto.setGrupa(r.getGrupa() != null ? GrupaMapper.toDTO(r.getGrupa()) : null);
        return dto;
    }

    public static Raspored fromDTO(RasporedDTO dto) {
        if (dto == null) return null;

        Raspored raspored = new Raspored();
        raspored.setId(dto.getId());
        raspored.setDan(dto.getDan());
        raspored.setDatum(dto.getDatum());
        raspored.setVrijemePocetka(dto.getVrijemePocetka());
        raspored.setVrijemeKraja(dto.getVrijemeKraja());
        raspored.setTipCasa(dto.getTipCasa());

        if (dto.getPredmetId() != null) {
            Predmet predmet = new Predmet();
            predmet.setId(dto.getPredmetId());
            predmet.setNaziv(dto.getNazivPredmeta());
            raspored.setPredmet(predmet);
        }

        if (dto.getSalaId() != null) {
            Sala sala = new Sala();
            sala.setId(dto.getSalaId());
            sala.setNaziv(dto.getNazivSale());
            raspored.setSala(sala);
        }

        if (dto.getGrupaId() != null) {
            Grupa grupa = new Grupa();
            grupa.setId(dto.getGrupaId());
            grupa.setOznaka(dto.getOznakaGrupe());
            if (dto.getGrupa() != null) {
                grupa.setTip(dto.getGrupa().getTip());
            } else if (dto.getTipCasa() != null) {
                grupa.setTip(dto.getTipCasa());
            }
            raspored.setGrupa(grupa);
        }

        if (dto.getNastavnikId() != null) {
            Nastavnik nastavnik = new Nastavnik();
            nastavnik.setId(dto.getNastavnikId());
            nastavnik.setUsername(dto.getUsernameNastavnika());
            raspored.setNastavnik(nastavnik);
        }
        return raspored;
    }
}
