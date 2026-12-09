package fi.sotemindit.astori.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.lowagie.text.DocumentException;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.AsiakkaanTila;

class AsiakasTulostePdfPalveluTest {

	private final AsiakasTulostePdfPalvelu palvelu = new AsiakasTulostePdfPalvelu();

	@Test
	void pdfSisaltaaAsiakkaatAakkosjarjestyksessaYhteystietoineen() throws IOException, DocumentException {
		Asiakas oinen = asiakas("Öinen Oy", "info@oinen.fi");
		Asiakas aani = asiakas("Ääni Oy", "info@aani.fi");
		Asiakas aakkonen = asiakas("Aakkonen Oy", "info@aakkonen.fi");

		byte[] pdf = palvelu.luoPdf(List.of(oinen, aani, aakkonen));
		PdfReader lukija = new PdfReader(pdf);
		try {
			String teksti = new PdfTextExtractor(lukija).getTextFromPage(1);
			assertTrue(teksti.indexOf("Aakkonen Oy") < teksti.indexOf("Ääni Oy"));
			assertTrue(teksti.indexOf("Ääni Oy") < teksti.indexOf("Öinen Oy"));
			assertTrue(teksti.contains("info@oinen.fi"));
			assertTrue(teksti.contains("Helsinki"));
			assertTrue(teksti.contains("Kotihoitoyritys"));
		} finally {
			lukija.close();
		}
	}

	@Test
	void pdfSisaltaaKaikkiYliKymmenenAsiakkaanTulokset() throws IOException, DocumentException {
		List<Asiakas> asiakkaat = new ArrayList<>();
		for (int indeksi = 0; indeksi < 15; indeksi++) {
			asiakkaat.add(asiakas("Asiakas " + String.format("%02d", indeksi), null));
		}

		byte[] pdf = palvelu.luoPdf(asiakkaat);
		PdfReader lukija = new PdfReader(pdf);
		try {
			StringBuilder teksti = new StringBuilder();
			PdfTextExtractor poimija = new PdfTextExtractor(lukija);
			for (int sivu = 1; sivu <= lukija.getNumberOfPages(); sivu++) {
				teksti.append(poimija.getTextFromPage(sivu));
			}
			assertTrue(teksti.toString().contains("Asiakas 14"));
		} finally {
			lukija.close();
		}
	}

	private Asiakas asiakas(String nimi, String sahkoposti) {
		Asiakas asiakas = new Asiakas(nimi, "0401234567", sahkoposti, null, null, "Helsinki",
				null, AsiakkaanTila.AKTIIVINEN, null, null, null);
		asiakas.setKotihoitoyritys(true);
		return asiakas;
	}
}
