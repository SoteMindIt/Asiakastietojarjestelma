package fi.sotemindit.astori.controller;

import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Yhteistyotaho;
import fi.sotemindit.astori.model.YhteistyotahoKirjaus;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.YhteistyotahoRepository;
import fi.sotemindit.astori.repository.YhteistyotahoKirjausRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Controller
public class YhteistyotahoController {

	@Autowired
	private YhteistyotahoRepository yhteistyotahoRepository;

	@Autowired
	private LokiRepository lokiRepository;

	@Autowired
	private YhteistyotahoKirjausRepository yhteistyotahoKirjausRepository;

	@GetMapping("/yhteistyotahot")
	public String listaaYhteistyotahot(HttpSession session, Model model) {
		if (session.getAttribute("kirjautunutKayttaja") == null) {
			return "redirect:/login";
		}

		List<Yhteistyotaho> yhteistyotahot = yhteistyotahoRepository.findAllByOrderByNimiAsc();
		Map<Long, List<YhteistyotahoKirjaus>> kirjaukset = new LinkedHashMap<>();
		for (Yhteistyotaho yhteistyotaho : yhteistyotahot) {
			kirjaukset.put(yhteistyotaho.getId(),
					yhteistyotahoKirjausRepository.findByYhteistyotahoIdOrderByLuontiaikaDesc(yhteistyotaho.getId()));
		}
		model.addAttribute("yhteistyotahot", yhteistyotahot);
		model.addAttribute("yhteistyotahoKirjaukset", kirjaukset);
		return "yhteistyotahot";
	}

	@PostMapping("/yhteistyotahot/{id}/kirjaus")
	public String lisaaKirjaus(@PathVariable Long id,
			@RequestParam String teksti,
			HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}
		if (teksti == null || teksti.isBlank()) {
			return "redirect:/yhteistyotahot?error=kirjaus";
		}

		Yhteistyotaho yhteistyotaho = haeYhteistyotaho(id);
		YhteistyotahoKirjaus kirjaus = new YhteistyotahoKirjaus(
				yhteistyotaho, teksti.trim(), istuntoTunnus);
		yhteistyotahoKirjausRepository.save(kirjaus);
		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS",
				"Lisätty kirjaus yhteistyötaholle '" + yhteistyotaho.getNimi()
						+ "' (ID: " + id + ")."));
		return "redirect:/yhteistyotahot?success=kirjaus";
	}

	@PostMapping("/yhteistyotahot/lisaa")
	public String lisaaYhteistyotaho(@RequestParam String nimi,
			@RequestParam(required = false, defaultValue = "") String puhelin,
			@RequestParam(required = false, defaultValue = "") String sahkoposti,
			@RequestParam(required = false, defaultValue = "") String rooli,
			@RequestParam(required = false, defaultValue = "") String yritys,
			@RequestParam(required = false, defaultValue = "") String selite,
			HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}
		if (nimi == null || nimi.isBlank()) {
			return "redirect:/yhteistyotahot?error=nimi";
		}

		Yhteistyotaho yhteistyotaho = new Yhteistyotaho();
		yhteistyotaho.setNimi(nimi.trim());
		yhteistyotaho.setPuhelin(normalisoiValinnainen(puhelin));
		yhteistyotaho.setSahkoposti(normalisoiValinnainen(sahkoposti));
		yhteistyotaho.setRooli(normalisoiValinnainen(rooli));
		yhteistyotaho.setYritys(normalisoiYritys(yritys));
		yhteistyotaho.setSelite(normalisoiValinnainen(selite));
		yhteistyotahoRepository.save(yhteistyotaho);
		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS",
				"Lisätty yhteistyötaho '" + yhteistyotaho.getNimi() + "'."));

		return "redirect:/yhteistyotahot?success=created";
	}

	@Transactional
	@PostMapping("/yhteistyotahot/{id}/muokkaa")
	public String muokkaaYhteistyotaho(@PathVariable Long id, @RequestParam String nimi,
			@RequestParam(required = false, defaultValue = "") String puhelin,
			@RequestParam(required = false, defaultValue = "") String sahkoposti,
			@RequestParam(required = false, defaultValue = "") String rooli,
			@RequestParam(required = false, defaultValue = "") String yritys,
			@RequestParam(required = false, defaultValue = "") String selite,
			HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}
		if (nimi == null || nimi.isBlank()) {
			return "redirect:/yhteistyotahot?error=nimi";
		}

		Yhteistyotaho yhteistyotaho = haeYhteistyotaho(id);
		yhteistyotaho.setNimi(nimi.trim());
		yhteistyotaho.setPuhelin(normalisoiValinnainen(puhelin));
		yhteistyotaho.setSahkoposti(normalisoiValinnainen(sahkoposti));
		yhteistyotaho.setRooli(normalisoiValinnainen(rooli));
		yhteistyotaho.setYritys(normalisoiYritys(yritys));
		yhteistyotaho.setSelite(normalisoiValinnainen(selite));
		yhteistyotahoRepository.save(yhteistyotaho);
		lokiRepository.save(new Loki(istuntoTunnus, "MUOKKAUS",
				"Muokattu yhteistyötahoa '" + yhteistyotaho.getNimi() + "' (ID: " + id + ")."));

		return "redirect:/yhteistyotahot?success=updated";
	}

	@Transactional
	@PostMapping("/yhteistyotahot/{id}/poista")
	public String poistaYhteistyotaho(@PathVariable Long id, HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Yhteistyotaho yhteistyotaho = haeYhteistyotaho(id);
		yhteistyotahoRepository.delete(yhteistyotaho);
		lokiRepository.save(new Loki(istuntoTunnus, "POISTO",
				"Poistettu yhteistyötaho '" + yhteistyotaho.getNimi() + "' (ID: " + id + ")."));
		return "redirect:/yhteistyotahot?success=deleted";
	}

	private Yhteistyotaho haeYhteistyotaho(Long id) {
		return yhteistyotahoRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Yhteistyötahoa ei löytynyt."));
	}

	private String normalisoiValinnainen(String arvo) {
		return arvo == null || arvo.isBlank() ? null : arvo.trim();
	}

	private String normalisoiYritys(String arvo) {
		String normalisoitu = normalisoiValinnainen(arvo);
		if (normalisoitu == null) {
			return null;
		}
		return normalisoitu.length() <= 256 ? normalisoitu : normalisoitu.substring(0, 256);
	}
}
