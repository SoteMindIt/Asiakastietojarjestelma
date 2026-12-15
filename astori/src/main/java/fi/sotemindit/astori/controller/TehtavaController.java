package fi.sotemindit.astori.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Tehtava;
import fi.sotemindit.astori.repository.AsiakasRepository;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.TehtavaRepository;
import jakarta.servlet.http.HttpSession;

@Controller
public class TehtavaController {

	@Autowired
	private TehtavaRepository tehtavaRepository;

	@Autowired
	private AsiakasRepository asiakasRepository;

	@Autowired
	private LokiRepository lokiRepository;

	@PostMapping("/asiakas/{asiakasId}/tehtava/lisaa")
	@Transactional
	public String lisaaTehtava(@PathVariable Long asiakasId,
			@RequestParam String otsikko,
			@RequestParam String kuvaus,
			@RequestParam(required = false) LocalDate luontipaivamaara,
			@RequestParam LocalDate maarapaiva,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		String kayttaja = haeKirjautunutKayttaja(session);
		if (kayttaja == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, kayttaja);
		LocalDate luonti = luontipaivamaara != null ? luontipaivamaara : LocalDate.now();
		if (otsikko == null || otsikko.trim().isEmpty() || kuvaus == null || kuvaus.trim().isEmpty()) {
			redirectAttributes.addFlashAttribute("virhe", "Tehtävän otsikko ja kuvaus ovat pakollisia.");
			return "redirect:/asiakas/" + asiakasId;
		}
		if (maarapaiva.isBefore(luonti)) {
			redirectAttributes.addFlashAttribute("virhe", "Määräpäivä ei voi olla ennen tehtävän luontipäivää.");
			return "redirect:/asiakas/" + asiakasId;
		}

		Tehtava tehtava = new Tehtava(otsikko.trim(), kuvaus.trim(), luonti, maarapaiva, asiakas);
		tehtava.setLuojaKayttaja(kayttaja);
		tehtavaRepository.save(tehtava);
		lokiRepository.save(new Loki(kayttaja, "LISÄYS",
				"Lisätty tehtävä '" + otsikko.trim() + "' asiakkaalle '" + asiakas.getNimi()
						+ "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Tehtävä lisätty.");
		return "redirect:/asiakas/" + asiakasId;
	}

	@PostMapping("/tehtava/{tehtavaId}/muokkaa")
	@Transactional
	public String muokkaaTehtavaa(@PathVariable Long tehtavaId,
			@RequestParam Long asiakasId,
			@RequestParam String otsikko,
			@RequestParam String kuvaus,
			@RequestParam LocalDate luontipaivamaara,
			@RequestParam LocalDate maarapaiva,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		String kayttaja = haeKirjautunutKayttaja(session);
		if (kayttaja == null) {
			return "redirect:/login";
		}

		Tehtava tehtava = haeOmistettuTehtava(tehtavaId, asiakasId, kayttaja);
		if (otsikko == null || otsikko.trim().isEmpty() || kuvaus == null || kuvaus.trim().isEmpty()) {
			redirectAttributes.addFlashAttribute("virhe", "Tehtävän otsikko ja kuvaus ovat pakollisia.");
			return "redirect:/asiakas/" + asiakasId;
		}
		if (maarapaiva.isBefore(luontipaivamaara)) {
			redirectAttributes.addFlashAttribute("virhe", "Määräpäivä ei voi olla ennen tehtävän luontipäivää.");
			return "redirect:/asiakas/" + asiakasId;
		}

		tehtava.setOtsikko(otsikko.trim());
		tehtava.setKuvaus(kuvaus.trim());
		tehtava.setLuontipaivamaara(luontipaivamaara);
		tehtava.setMaarapaiva(maarapaiva);
		tehtavaRepository.save(tehtava);
		lokiRepository.save(new Loki(kayttaja, "MUOKKAUS",
				"Muokattu tehtävää '" + otsikko.trim() + "' asiakkaalla (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Tehtävä päivitetty.");
		return "redirect:/asiakas/" + asiakasId;
	}

	@PostMapping("/tehtava/{tehtavaId}/valmis")
	@Transactional
	public String muutaTehtavanTila(@PathVariable Long tehtavaId,
			@RequestParam Long asiakasId,
			@RequestParam(defaultValue = "false") boolean valmis,
			@RequestParam(required = false) String lahde,
			HttpSession session) {
		return muutaTehtavanTila(tehtavaId, asiakasId, valmis, lahde, null, null, session);
	}

	public String muutaTehtavanTila(@PathVariable Long tehtavaId,
			@RequestParam Long asiakasId,
			@RequestParam(defaultValue = "false") boolean valmis,
			@RequestParam(required = false) String lahde,
			@RequestParam(required = false) LocalDate tehtavaAlku,
			@RequestParam(required = false) LocalDate tehtavaLoppu,
			HttpSession session) {
		String kayttaja = haeKirjautunutKayttaja(session);
		if (kayttaja == null) {
			return "redirect:/login";
		}

		Tehtava tehtava = haeOmistettuTehtava(tehtavaId, asiakasId, kayttaja);
		tehtava.setValmis(valmis);
		tehtavaRepository.save(tehtava);
		lokiRepository.save(new Loki(kayttaja, "MUOKKAUS",
				"Merkitty tehtävä '" + tehtava.getOtsikko() + "' " + (valmis ? "valmiiksi" : "kesken")
						+ " asiakkaalla (ID: " + asiakasId + ")."));
		if ("etusivu".equals(lahde)) {
			if (tehtavaAlku != null && tehtavaLoppu != null) {
				return "redirect:/?tehtavaAlku=" + tehtavaAlku + "&tehtavaLoppu=" + tehtavaLoppu;
			}
			return "redirect:/";
		}
		return "redirect:/asiakas/" + asiakasId;
	}

	@PostMapping("/tehtava/{tehtavaId}/poista")
	@Transactional
	public String poistaTehtava(@PathVariable Long tehtavaId,
			@RequestParam Long asiakasId,
			HttpSession session) {
		String kayttaja = haeKirjautunutKayttaja(session);
		if (kayttaja == null) {
			return "redirect:/login";
		}

		Tehtava tehtava = haeOmistettuTehtava(tehtavaId, asiakasId, kayttaja);
		lokiRepository.save(new Loki(kayttaja, "POISTO",
				"Poistettu tehtävä '" + tehtava.getOtsikko() + "' asiakkaalta (ID: " + asiakasId + ")."));
		tehtavaRepository.delete(tehtava);
		return "redirect:/asiakas/" + asiakasId;
	}

	private String haeKirjautunutKayttaja(HttpSession session) {
		return (String) session.getAttribute("kirjautunutKayttaja");
	}

	private Asiakas haeOmistettuAsiakas(Long asiakasId, String kayttaja) {
		return asiakasRepository.findById(asiakasId)
				.filter(asiakas -> asiakas.getKayttaja() != null
						&& kayttaja.equals(asiakas.getKayttaja().getKayttajatunnus()))
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löytynyt."));
	}

	private Tehtava haeOmistettuTehtava(Long tehtavaId, Long asiakasId, String kayttaja) {
		haeOmistettuAsiakas(asiakasId, kayttaja);
		return tehtavaRepository.findById(tehtavaId)
				.filter(tehtava -> tehtava.getAsiakas().getId().equals(asiakasId))
				.orElseThrow(() -> new IllegalArgumentException("Tehtävää ei löytynyt."));
	}
}
