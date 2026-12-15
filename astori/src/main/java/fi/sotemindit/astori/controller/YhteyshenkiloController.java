package fi.sotemindit.astori.controller;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Palveluyksikko;
import fi.sotemindit.astori.model.Yhteyshenkilo;
import fi.sotemindit.astori.repository.AsiakasRepository;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.PalveluyksikkoRepository;
import fi.sotemindit.astori.repository.YhteyshenkiloRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class YhteyshenkiloController {

	@Autowired
	private YhteyshenkiloRepository yhteyshenkiloRepository;

	@Autowired
	private AsiakasRepository asiakasRepository;

	@Autowired
	private PalveluyksikkoRepository palveluyksikkoRepository;

	@Autowired
	private LokiRepository lokiRepository;

	// Siirretty AsiakasControllerista: Yleisen yhteyshenkilön lisäys
	@PostMapping("/asiakas/{asiakasId}/lisaa-yhteyshenkilo")
	@Transactional
	public String lisaaYhteyshenkilo(HttpSession session, @PathVariable Long asiakasId,
			@RequestParam String nimi, @RequestParam String rooli, @RequestParam String sahkoposti,
			@RequestParam String puhelin,
			@RequestParam(value = "palveluyksikkoId", required = false) String palveluyksikkoValinta) {

		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}
		Asiakas asiakas = asiakasRepository.findById(asiakasId)
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löytynyt"));

		boolean organisaationPaayhteyshenkilo =
				"ORGANISAATION_PAAYHTEYSHENKILO".equals(palveluyksikkoValinta);
		Yhteyshenkilo uusiHenkilo;
		if (organisaationPaayhteyshenkilo) {
			uusiHenkilo = new Yhteyshenkilo(nimi, rooli, sahkoposti, puhelin, asiakas);
			List<Yhteyshenkilo> asiakkaanYhteyshenkilot = yhteyshenkiloRepository.findByAsiakasId(asiakasId);
			asiakkaanYhteyshenkilot.forEach(henkilo -> henkilo.setOrganisaationPaayhteyshenkilo(false));
			yhteyshenkiloRepository.saveAll(asiakkaanYhteyshenkilot);
			uusiHenkilo.setOrganisaationPaayhteyshenkilo(true);
		} else if (palveluyksikkoValinta != null && !palveluyksikkoValinta.trim().isEmpty()) {
			Long palveluyksikkoId = Long.valueOf(palveluyksikkoValinta);
			Palveluyksikko py = palveluyksikkoRepository.findById(palveluyksikkoId)
					.orElseThrow(() -> new IllegalArgumentException("Palveluyksikköä ei löytynyt ID:llä: " + palveluyksikkoId));
			uusiHenkilo = new Yhteyshenkilo(nimi, rooli, sahkoposti, puhelin, asiakas, py);
		} else {
			uusiHenkilo = new Yhteyshenkilo(nimi, rooli, sahkoposti, puhelin, asiakas);
		}
		yhteyshenkiloRepository.save(uusiHenkilo);
		
		String lokiKuvaus = organisaationPaayhteyshenkilo
				? "Lisätty organisaation pääyhteyshenkilö: " + nimi + " asiakkaalle: " + asiakas.getNimi()
				: "Lisätty yhteyshenkilö: " + nimi + " asiakkaalle: " + asiakas.getNimi();
		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS", lokiKuvaus));

		return "redirect:/asiakas/" + asiakasId;
	}

	// 🔌 KORJATTU REITTI: Päivittää tiedot JA kytkee dynaamisen palveluyksikkömuutoksen
	@PostMapping("/yhteyshenkilo/muokkaa/{id}")
	@Transactional
	public String muokkaaYhteyshenkilo(@PathVariable Long id, @RequestParam String nimi, @RequestParam String rooli,
			@RequestParam String sahkoposti, @RequestParam String puhelin, @RequestParam Long asiakasId,
			@RequestParam(value = "palveluyksikkoId", required = false) String palveluyksikkoValinta,
			HttpSession session) {

		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Yhteyshenkilo yh = yhteyshenkiloRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Yhteyshenkilöä ei löytynyt ID-numerolla: " + id));
		Asiakas asiakas = asiakasRepository.findById(asiakasId)
				.filter(asiakasTietue -> asiakasTietue.getKayttaja() != null
						&& istuntoTunnus.equals(asiakasTietue.getKayttaja().getKayttajatunnus()))
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löytynyt."));
		if (yh.getAsiakas() == null || !asiakasId.equals(yh.getAsiakas().getId())) {
			throw new IllegalArgumentException("Yhteyshenkilö ei kuulu asiakkaalle.");
		}
		boolean organisaationPaayhteyshenkilo =
				"ORGANISAATION_PAAYHTEYSHENKILO".equals(palveluyksikkoValinta);

		yh.setNimi(nimi);
		yh.setRooli(rooli);
		yh.setSahkoposti(sahkoposti);
		yh.setPuhelin(puhelin);

		// 🔌 Päivitetään palveluyksikkörelaatio lomakevalinnan perusteella
		if (organisaationPaayhteyshenkilo) {
			yh.setPalveluyksikko(null);
		} else if (palveluyksikkoValinta != null && !palveluyksikkoValinta.trim().isEmpty()) {
			Long palveluyksikkoId = Long.valueOf(palveluyksikkoValinta);
			Palveluyksikko py = palveluyksikkoRepository.findById(palveluyksikkoId)
					.orElseThrow(() -> new IllegalArgumentException("Palveluyksikköä ei löytynyt ID:llä: " + palveluyksikkoId));
			yh.setPalveluyksikko(py);
		} else {
			yh.setPalveluyksikko(null); // Valittiin tyhjä -> katkaistaan suhde yksikköön, siirtyy organisaatiotasolle
		}

		List<Yhteyshenkilo> asiakkaanYhteyshenkilot = yhteyshenkiloRepository.findByAsiakasId(asiakasId);
		if (asiakkaanYhteyshenkilot.stream()
				.noneMatch(henkilo -> Boolean.TRUE.equals(henkilo.getOrganisaationPaayhteyshenkilo()))) {
			asiakkaanYhteyshenkilot.stream()
					.filter(henkilo -> henkilo.getOrganisaationPaayhteyshenkilo() == null
							&& henkilo.getPalveluyksikko() == null)
					.findFirst()
					.ifPresent(henkilo -> henkilo.setOrganisaationPaayhteyshenkilo(true));
		}
		asiakkaanYhteyshenkilot.forEach(henkilo -> {
			if (henkilo.getOrganisaationPaayhteyshenkilo() == null) {
				henkilo.setOrganisaationPaayhteyshenkilo(false);
			}
		});
		if (organisaationPaayhteyshenkilo) {
			asiakkaanYhteyshenkilot.forEach(henkilo -> henkilo.setOrganisaationPaayhteyshenkilo(false));
			yh.setPalveluyksikko(null);
		}
		yh.setOrganisaationPaayhteyshenkilo(organisaationPaayhteyshenkilo);
		yhteyshenkiloRepository.saveAll(asiakkaanYhteyshenkilot);

		String lokiKuvaus = organisaationPaayhteyshenkilo
				? "Asetettu organisaation pääyhteyshenkilöksi: " + nimi + " (ID: " + id
						+ ") asiakkaalle: " + asiakas.getNimi() + "."
				: "Muokattu yhteyshenkilön tietoja ja toimipistesidosta: " + nimi + " (ID: " + id
						+ ") asiakkaalle ID: " + asiakasId;
		lokiRepository.save(new Loki(istuntoTunnus, "MUOKKAUS", lokiKuvaus));

		return "redirect:/asiakas/" + asiakasId;
	}

	@PostMapping("/yhteyshenkilo/{id}/poista")
	@Transactional
	public String poistaYhteyshenkilo(@PathVariable Long id, HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Yhteyshenkilo yhteyshenkilo = yhteyshenkiloRepository.findById(id)
				.filter(henkilo -> henkilo.getAsiakas() != null
						&& henkilo.getAsiakas().getKayttaja() != null
						&& istuntoTunnus.equals(henkilo.getAsiakas().getKayttaja().getKayttajatunnus()))
				.orElseThrow(() -> new IllegalArgumentException("Yhteyshenkilöä ei löytynyt."));

		Asiakas asiakas = yhteyshenkilo.getAsiakas();
		lokiRepository.save(new Loki(istuntoTunnus, "POISTO",
				"Poistettu yhteyshenkilö: " + yhteyshenkilo.getNimi() + " asiakkaalta: " + asiakas.getNimi()));
		yhteyshenkiloRepository.delete(yhteyshenkilo);
		return "redirect:/asiakas/" + asiakas.getId();
	}

}
