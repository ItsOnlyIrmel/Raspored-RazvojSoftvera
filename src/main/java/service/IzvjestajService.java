package service;

import model.Nastavnik;
import model.Raspored;
import model.Rezervacija;

import java.util.List;

public class IzvjestajService {

    private final NastavnikService nastavnikService;

    public IzvjestajService(NastavnikService nastavnikService) {
        this.nastavnikService = nastavnikService;
    }

    public boolean generisiMjesečniIzvjestaj(Nastavnik nastavnik, int mjesec, int godina, String putanja) {
        try {
            List<Raspored> rasporedi = nastavnikService.getRasporedZaMjesec(nastavnik.getId(), mjesec, godina);
            List<Rezervacija> rezervacije = nastavnikService.getRezervacijeZaMjesec(nastavnik.getId(), mjesec, godina);

            IzvjestajGenerator.generisiIzvjestajPDF(rasporedi, rezervacije, putanja, String.valueOf(mjesec), godina);
            return true;
        } catch (Exception e) {
            e.printStackTrace(); // ili logovanje
            return false;
        }
    }
}
