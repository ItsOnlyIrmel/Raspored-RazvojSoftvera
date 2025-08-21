package mapper;

import dto.PredmetDTO;
import model.Predmet;

import java.util.List;
import java.util.stream.Collectors;

public class PredmetMapper {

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

    public static Predmet fromDTO(PredmetDTO dto) {
        Predmet p = new Predmet();
        p.setId(dto.getId());
        p.setNaziv(dto.getNaziv());
        p.setSemestar(dto.getSemestar());
        return p;
    }
}
