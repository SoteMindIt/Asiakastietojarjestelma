package fi.sotemindit.astori.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import fi.sotemindit.astori.model.Muistiinpano;
import fi.sotemindit.astori.repository.MuistiinpanoRepository;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
public class MuistiinpanoController {

	@Autowired
	private MuistiinpanoRepository muistiinpanoRepository;

	// 🔌 UUSI: Ottaa vastaan etusivun pikalomakkeen yleisen muistiinpanon ja tallentaa sen
	@PostMapping("/lisaa-muistiinpano")
	public String lisaaMuistiinpano(@RequestParam("teksti") String teksti,
			@RequestParam(value = "paivamaara", required = false) LocalDate paivamaara,
			HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		if (teksti != null && !teksti.trim().isEmpty()) {
			Muistiinpano mp = new Muistiinpano(teksti.trim(), istuntoTunnus);
			if (paivamaara != null) {
				mp.setLuontiaika(paivamaara.atStartOfDay());
			}
			muistiinpanoRepository.save(mp);
		}

		return "redirect:/"; // Palautetaan käyttäjä suoraan takaisin etusivulle
	}

	@Transactional
	@PostMapping("/muistiinpano/{id}/muokkaa")
	public String muokkaaMuistiinpanoa(@PathVariable Long id,
			@RequestParam("teksti") String teksti,
			@RequestParam("paivamaara") LocalDate paivamaara,
			HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Muistiinpano muistiinpano = muistiinpanoRepository.findById(id)
				.filter(mp -> istuntoTunnus.equals(mp.getKayttajatunnus()))
				.orElseThrow(() -> new IllegalArgumentException("Muistiinpanoa ei löytynyt."));

		if (teksti == null || teksti.trim().isEmpty()) {
			return "redirect:/";
		}

		muistiinpano.setTeksti(teksti.trim());
		muistiinpano.setLuontiaika(paivamaara.atTime(LocalTime.MIDNIGHT));
		muistiinpanoRepository.save(muistiinpano);
		return "redirect:/";
	}

	@Transactional
	@PostMapping("/muistiinpano/{id}/poista")
	public String poistaMuistiinpano(@PathVariable Long id, HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Muistiinpano muistiinpano = muistiinpanoRepository.findById(id)
				.filter(mp -> istuntoTunnus.equals(mp.getKayttajatunnus()))
				.orElseThrow(() -> new IllegalArgumentException("Muistiinpanoa ei löytynyt."));
		muistiinpanoRepository.delete(muistiinpano);
		return "redirect:/";
	}
}
