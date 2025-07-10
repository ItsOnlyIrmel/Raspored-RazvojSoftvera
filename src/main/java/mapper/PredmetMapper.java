package mapper;

import dto.PredmetDTO;
import model.Predmet;

import java.util.List;
import java.util.stream.Collectors;

public class PredmetMapper {

    // Mapiranje iz entiteta u DTO
    public static PredmetDTO toDTO(Predmet p) {
        List<String> usmjerenjaNazivi = p.getUsmjerenja()
                .stream()
                .map(u -> u.getNaziv())
                .collect(Collectors.toList());

        return new PredmetDTO(
                p.getId(),
                p.getNaziv(),
                p.getSemestar(),
                usmjerenjaNazivi
        );
    }

    // Mapiranje iz DTO u entitet (bez usmjerenja, jer se ono ručno dodaje kasnije)
    public static Predmet fromDTO(PredmetDTO dto) {
        Predmet p = new Predmet();
        p.setId(dto.getId());
        p.setNaziv(dto.getNaziv());
        p.setSemestar(dto.getSemestar());
        // p.setUsmjerenja(...) ne postavljamo ovdje jer se to rješava u service sloju
        return p;
    }
}
