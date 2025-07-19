package mapper;

import dto.RasporedDTO;
import model.Raspored;

public class RasporedMapper {
    public static RasporedDTO toDTO(Raspored r) {
        RasporedDTO dto = new RasporedDTO();
        dto.setId(r.getId());
        dto.setDan(r.getDan());
        dto.setVrijemePocetka(r.getVrijemePocetka());
        dto.setVrijemeKraja(r.getVrijemeKraja());
        dto.setTipCasa(r.getTipCasa());
        dto.setPredmetId(r.getGrupa().getPredmet() != null ? r.getGrupa().getPredmet().getId() : null);
        dto.setSalaId(r.getSala() != null ? r.getSala().getId() : null);
        dto.setGrupaId(r.getGrupa() != null ? r.getGrupa().getId() : null);
        dto.setNastavnikId(r.getGrupa().getNastavnik() != null ? r.getGrupa().getNastavnik().getId() : null);
        return dto;
    }
}
