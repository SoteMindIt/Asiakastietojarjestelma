package fi.sotemindit.astori.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.AsiakkaanTila;

@Service
public class AsiakasTulostePdfPalvelu {

	private static final String[] OTSIKOT = {
			"Asiakkaan nimi", "Postitoimipaikka", "Y-tunnus", "Puhelinnumero", "Sähköposti", "Tila", "Yritystyyppi"
	};

	public byte[] luoPdf(List<Asiakas> asiakkaat) throws IOException, DocumentException {
		List<Asiakas> jarjestetytAsiakkaat = new ArrayList<>(asiakkaat);
		Collator suomalainenAakkosjarjestys = Collator.getInstance(Locale.forLanguageTag("fi-FI"));
		jarjestetytAsiakkaat.sort(Comparator.comparing(Asiakas::getNimi, suomalainenAakkosjarjestys));

		try (ByteArrayOutputStream tuloste = new ByteArrayOutputStream()) {
			Document dokumentti = new Document(PageSize.A4.rotate(), 28, 28, 32, 32);
			PdfWriter.getInstance(dokumentti, tuloste);
			dokumentti.open();

			BaseFont perusfontti = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI,
					BaseFont.NOT_EMBEDDED);
			Font otsikkofontti = new Font(perusfontti, 8, Font.BOLD, Color.WHITE);
			Font tekstifontti = new Font(perusfontti, 8);

			PdfPTable taulukko = new PdfPTable(new float[] { 2.2f, 1.3f, 1.0f, 1.3f, 2.0f, 1.6f, 1.6f });
			taulukko.setWidthPercentage(100);
			taulukko.setHeaderRows(1);
			taulukko.setSplitLate(false);
			for (String otsikko : OTSIKOT) {
				PdfPCell solu = new PdfPCell(new Phrase(otsikko, otsikkofontti));
				solu.setBackgroundColor(new Color(52, 58, 64));
				solu.setPadding(5);
				taulukko.addCell(solu);
			}

			for (Asiakas asiakas : jarjestetytAsiakkaat) {
				lisaaSolu(taulukko, asiakas.getNimi(), tekstifontti);
				lisaaSolu(taulukko, asiakas.getPostitoimipaikka(), tekstifontti);
				lisaaSolu(taulukko, asiakas.getyTunnus(), tekstifontti);
				lisaaSolu(taulukko, asiakas.getPuhelin(), tekstifontti);
				lisaaSolu(taulukko, asiakas.getSahkoposti(), tekstifontti);
				lisaaSolu(taulukko, asiakkuudenTila(asiakas.getTila()), tekstifontti);
				lisaaSolu(taulukko, yritystyypit(asiakas), tekstifontti);
			}

			dokumentti.add(taulukko);
			dokumentti.close();
			return tuloste.toByteArray();
		}
	}

	private void lisaaSolu(PdfPTable taulukko, String arvo, Font fontti) {
		PdfPCell solu = new PdfPCell(new Phrase(arvo == null || arvo.isBlank() ? "-" : arvo, fontti));
		solu.setPadding(4);
		taulukko.addCell(solu);
	}

	private String asiakkuudenTila(AsiakkaanTila tila) {
		if (tila == null) {
			return null;
		}
		return switch (tila) {
		case PROSPEKTI -> "Prospekti";
		case KONTAKTOITU -> "Kontaktoitu";
		case TARJOUS_JATETTY -> "Tarjous jätetty";
		case AKTIIVINEN -> "Aktiivinen";
		case PAATTYNYT -> "Päättynyt";
		};
	}

	private String yritystyypit(Asiakas asiakas) {
		List<String> tyypit = new ArrayList<>();
		if (asiakas.isKotihoitoyritys()) {
			tyypit.add("Kotihoitoyritys");
		}
		if (asiakas.isAsumispalveluyritys()) {
			tyypit.add("Asumispalveluyritys");
		}
		return tyypit.isEmpty() ? null : String.join(", ", tyypit);
	}
}
