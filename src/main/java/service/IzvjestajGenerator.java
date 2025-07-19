package service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import model.Predmet;
import model.Raspored;
import model.Rezervacija;

import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class IzvjestajGenerator {
    public static void generisiIzvjestajPDF(List<Raspored> rasporedi, List<Rezervacija> rezervacije, String putanja, String mjesec, int godina) throws Exception {
        Document doc = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(doc, new FileOutputStream(putanja));
        doc.open();

        Font naslovFont = new Font(Font.HELVETICA, 14, Font.BOLD);
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        Font cellFont = new Font(Font.HELVETICA, 10);

        Paragraph naslov = new Paragraph("IZVJEŠTAJ O ODRŽANOJ NASTAVI/VJEŽBAMA", naslovFont);
        naslov.setAlignment(Element.ALIGN_CENTER);
        doc.add(naslov);

        Paragraph podnaslov = new Paragraph(String.format("za mjesec %s     zimski/ljetni semestar ak. %d/%d godine\n\n", mjesec, godina, godina + 1), cellFont);
        podnaslov.setAlignment(Element.ALIGN_CENTER);
        doc.add(podnaslov);

        // Sad tabela sa 6 kolona: predmet, datum, mjesto/vrijeme, grupa, broj P, broj V
        PdfPTable tabela = new PdfPTable(6);
        tabela.setWidthPercentage(100);
        tabela.setWidths(new float[]{20, 10, 30, 20, 10, 10});

        tabela.addCell(new PdfPCell(new Phrase("Nastavni predmet(i)", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Datum", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Mjesto i vrijeme održavanja predavanja/vježbi", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Grupa studenata", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Broj časova P", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase("Broj časova V", headerFont)));

        Map<Predmet, Map<String, Long>> brojCasovaPoPredmetu = rasporedi.stream()
                .filter(r -> r.getGrupa() != null && r.getGrupa().getPredmet() != null)
                .collect(Collectors.groupingBy(
                        r -> r.getGrupa().getPredmet(),
                        Collectors.groupingBy(
                                r -> r.getTipCasa().name(),
                                Collectors.counting()
                        )
                ));


        for (Raspored r : rasporedi) {
            tabela.addCell(new PdfPCell(new Phrase(r.getGrupa().getPredmet().getNaziv(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(r.getDan(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(r.getSala().getNaziv() + " " + r.getVrijemePocetka() + "-" + r.getVrijemeKraja(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(r.getGrupa() != null ? r.getGrupa().getOznaka() : "", cellFont)));

            long brojP = brojCasovaPoPredmetu.getOrDefault(r.getGrupa().getPredmet(), Map.of()).getOrDefault("PREDAVANJA", 0L);
            long brojV = brojCasovaPoPredmetu.getOrDefault(r.getGrupa().getPredmet(), Map.of()).getOrDefault("AUDITORNE", 0L);

            tabela.addCell(new PdfPCell(new Phrase(String.valueOf(brojP), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(String.valueOf(brojV), cellFont)));
        }
        /*
        for (Rezervacija rez : rezervacije) {
            tabela.addCell(new PdfPCell(new Phrase(rez.getSvrha(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(rez.getDatum().toString(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase(rez.getSala().getNaziv() + " " + rez.getVrijemePocetka() + "-" + rez.getVrijemeKraja(), cellFont)));
            tabela.addCell(new PdfPCell(new Phrase("-", cellFont)));
            tabela.addCell(new PdfPCell(new Phrase("", cellFont))); // prazno za broj P
            tabela.addCell(new PdfPCell(new Phrase("", cellFont))); // prazno za broj V
        }
        */
        int ukupnoSati = rasporedi.size();

        PdfPCell prazno = new PdfPCell(new Phrase(""));
        prazno.setColspan(4);
        prazno.setBorder(Rectangle.NO_BORDER);
        tabela.addCell(prazno);
        tabela.addCell(new PdfPCell(new Phrase("Ukupno sati:", headerFont)));
        tabela.addCell(new PdfPCell(new Phrase(String.valueOf(ukupnoSati), cellFont)));

        doc.add(tabela);

        doc.add(new Paragraph("\n\n* Spiskovi studenata nalaze se kod predmetnog nastavnika/saradnika.", cellFont));
        doc.add(new Paragraph("\n\n\nIzvršilac: ____________________________________      Prodekan za nastavu: ___________________________\n\nDekan: _______________________\n\nDatum podnošenja izvještaja: ____________________", cellFont));

        doc.close();
    }
}