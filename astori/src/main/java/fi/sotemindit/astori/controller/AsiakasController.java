package fi.sotemindit.astori.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.multipart.MultipartFile;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.AsiakasTuote;
import fi.sotemindit.astori.model.AsiakkaanTila;
import fi.sotemindit.astori.model.Hyvinvointialue;
import fi.sotemindit.astori.model.Kirjaus;
import fi.sotemindit.astori.model.Kayttaja;
import fi.sotemindit.astori.model.Liitetiedosto;
import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Potilastietojarjestelma;
import fi.sotemindit.astori.model.Tarjous;
import fi.sotemindit.astori.model.Tuote;
import fi.sotemindit.astori.model.Yhteyshenkilo;
import fi.sotemindit.astori.model.Yritystiedot;
import fi.sotemindit.astori.model.Tehtava;
import fi.sotemindit.astori.repository.AsiakasRepository;
import fi.sotemindit.astori.repository.AsiakasTuoteRepository;
import fi.sotemindit.astori.repository.KayttajaRepository;
import fi.sotemindit.astori.repository.KirjausRepository;
import fi.sotemindit.astori.repository.LiitetiedostoRepository;
import fi.sotemindit.astori.repository.TarjousRepository;
import fi.sotemindit.astori.repository.TuoteRepository;
import fi.sotemindit.astori.repository.YhteyshenkiloRepository;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.YritystiedotRepository;
import fi.sotemindit.astori.repository.TehtavaRepository;
import fi.sotemindit.astori.service.SopimusPdfPalvelu;
import fi.sotemindit.astori.service.AsiakasTulostePdfPalvelu;

import com.lowagie.text.DocumentException;

@Controller
public class AsiakasController {

	private static final long ASIAKASLIITTEEN_ENIMMAISKOKO = 50L * 1024 * 1024;

	@Autowired
	private AsiakasRepository asiakasRepository;

	@Autowired
	private YhteyshenkiloRepository yhteyshenkiloRepository;

	@Autowired
	private KirjausRepository kirjausRepository;

	@Autowired
	private KayttajaRepository kayttajaRepository;

	@Autowired
	private TuoteRepository tuoteRepository;

	@Autowired
	private AsiakasTuoteRepository asiakasTuoteRepository;

	@Autowired
	private LiitetiedostoRepository liitetiedostoRepository;

	@Autowired
	private TarjousRepository tarjousRepository;

	@Autowired
	private LokiRepository lokiRepository;

	@Autowired
	private YritystiedotRepository yritystiedotRepository;

	@Autowired
	private SopimusPdfPalvelu sopimusPdfPalvelu;

	@Autowired
	private AsiakasTulostePdfPalvelu asiakasTulostePdfPalvelu;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Autowired
	private fi.sotemindit.astori.repository.KirjaustyyppiRepository kirjaustyyppiRepository;

	@Autowired
	private TehtavaRepository tehtavaRepository;

	// 1b. Asiakaslista: haku, sivutus sekä hyvinvointialue- ja tilasuodatus
		@GetMapping("/asiakkaat")
		public String listaaAsiakkaat(jakarta.servlet.http.HttpSession session, @RequestParam(defaultValue = "0") int page,
				@RequestParam(value = "haku", required = false) String haku,
				@RequestParam(value = "alue", required = false) String alue,
				@RequestParam(value = "tila", required = false) String tila,
				@RequestParam(value = "jarjestelma", required = false) String jarjestelma,
				@RequestParam(value = "kotihoito", defaultValue = "false") boolean kotihoito,
				@RequestParam(value = "asumispalvelu", defaultValue = "false") boolean asumispalvelu,
				Model model) {

			String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
			if (istuntoTunnus == null) {
				return "redirect:/login";
			}

			// Luodaan sivutuspyyntö: 10 alkiota per sivu, järjestetty nimen mukaan nousevasti
			Pageable pageable = org.springframework.data.domain.PageRequest.of(page, 10,
					org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "nimi"));
			Page<Asiakas> asiakasSivu;

			String hakusana = siistiHakusana(haku);
			Hyvinvointialue valittuAlue = valittuHyvinvointialue(alue);
			AsiakkaanTila valittuTila = valittuAsiakkaanTila(tila);
			Potilastietojarjestelma valittuJarjestelma = valittuPotilastietojarjestelma(jarjestelma);

			asiakasSivu = asiakasRepository.haeSuodattimilla(istuntoTunnus, valittuTila, valittuAlue,
					valittuJarjestelma, kotihoito, asumispalvelu, hakusana != null ? hakusana : "", pageable);

			// Viedään tiedot asiakkaat.jsp-sivulle
			model.addAttribute("asiakkaat", asiakasSivu.getContent());
			model.addAttribute("currentPage", page);
			model.addAttribute("totalPages", asiakasSivu.getTotalPages());
			model.addAttribute("tilat", AsiakkaanTila.values());
			model.addAttribute("haku", hakusana != null ? hakusana : "");
			model.addAttribute("valittuAlue", valittuAlue != null ? valittuAlue.name() : "");
			model.addAttribute("valittuTila", valittuTila != null ? valittuTila.name() : "");
			model.addAttribute("valittuJarjestelma", valittuJarjestelma != null ? valittuJarjestelma.name() : "");
			model.addAttribute("valittuKotihoito", kotihoito);
			model.addAttribute("valittuAsumispalvelu", asumispalvelu);

			model.addAttribute("hyvinvointialueet", fi.sotemindit.astori.model.Hyvinvointialue.values());
			model.addAttribute("potilastietojarjestelmat",
					fi.sotemindit.astori.model.Potilastietojarjestelma.values());

			return "asiakkaat";
		}

	private String asiakaslistanHakuehtojenQuery(int page, String haku, String alue, String tila,
			String jarjestelma, boolean kotihoito, boolean asumispalvelu) {
		return "returnPage=" + Math.max(0, page)
				+ "&amp;haku=" + URLEncoder.encode(haku == null ? "" : haku, StandardCharsets.UTF_8)
				+ "&amp;alue=" + URLEncoder.encode(alue == null ? "" : alue, StandardCharsets.UTF_8)
				+ "&amp;tila=" + URLEncoder.encode(tila == null ? "" : tila, StandardCharsets.UTF_8)
				+ "&amp;jarjestelma=" + URLEncoder.encode(jarjestelma == null ? "" : jarjestelma, StandardCharsets.UTF_8)
				+ "&amp;kotihoito=" + kotihoito
				+ "&amp;asumispalvelu=" + asumispalvelu;
	}

	@GetMapping("/asiakkaat/tulosta")
	public ResponseEntity<byte[]> tulostaAsiakkaat(jakarta.servlet.http.HttpSession session,
			@RequestParam(value = "haku", required = false) String haku,
			@RequestParam(value = "alue", required = false) String alue,
			@RequestParam(value = "tila", required = false) String tila,
			@RequestParam(value = "jarjestelma", required = false) String jarjestelma,
			@RequestParam(value = "kotihoito", defaultValue = "false") boolean kotihoito,
			@RequestParam(value = "asumispalvelu", defaultValue = "false") boolean asumispalvelu)
			throws IOException, DocumentException {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		String hakusana = siistiHakusana(haku);
		Potilastietojarjestelma valittuJarjestelma = valittuPotilastietojarjestelma(jarjestelma);
		Page<Asiakas> asiakasTulos = asiakasRepository.haeSuodattimilla(
				istuntoTunnus, valittuAsiakkaanTila(tila), valittuHyvinvointialue(alue),
				valittuJarjestelma, kotihoito,
				asumispalvelu, hakusana == null ? "" : hakusana, Pageable.unpaged());
		List<Asiakas> asiakkaat = asiakasTulos.getContent().stream()
				.filter(asiakas -> valittuJarjestelma == null
						|| asiakas.getPotilastietojarjestelmat().contains(valittuJarjestelma))
				.toList();
		byte[] pdf = asiakasTulostePdfPalvelu.luoPdf(asiakkaat);
		HttpHeaders otsakkeet = new HttpHeaders();
		otsakkeet.setContentType(MediaType.APPLICATION_PDF);
		otsakkeet.setContentDisposition(ContentDisposition.attachment().filename("asiakkaat.pdf").build());
		otsakkeet.setContentLength(pdf.length);
		otsakkeet.setCacheControl("no-store, no-cache, must-revalidate");
		otsakkeet.setPragma("no-cache");
		otsakkeet.setExpires(0);
		return new ResponseEntity<>(pdf, otsakkeet, HttpStatus.OK);
	}

	private String siistiHakusana(String haku) {
		return haku != null && !haku.trim().isEmpty() ? haku.trim() : null;
	}

	private Hyvinvointialue valittuHyvinvointialue(String alue) {
		if (alue == null || alue.trim().isEmpty()) {
			return null;
		}
		try {
			return Hyvinvointialue.valueOf(alue.trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private AsiakkaanTila valittuAsiakkaanTila(String tila) {
		if (tila == null || tila.trim().isEmpty()) {
			return null;
		}
		try {
			return AsiakkaanTila.valueOf(tila.trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private Potilastietojarjestelma valittuPotilastietojarjestelma(String jarjestelma) {
		if (jarjestelma == null || jarjestelma.trim().isEmpty()) {
			return null;
		}
		try {
			return Potilastietojarjestelma.valueOf(jarjestelma.trim());
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	// 2. ASIAKKAAN LISÄYS: Tallentaa uuden asiakkaan tiedot osoitteineen ja
	// kotisivuineen
	@PostMapping("/lisaa-asiakas")
	public String lisaaAsiakas(jakarta.servlet.http.HttpSession session, @RequestParam String nimi,
			@RequestParam(value = "yTunnus") String yTunnus,
			@RequestParam(value = "potilastietojarjestelmat", required = false)
					List<fi.sotemindit.astori.model.Potilastietojarjestelma> potilastietojarjestelmat,
			@RequestParam(required = false) String kuvaus, @RequestParam(required = false) String sahkoposti,
			@RequestParam(required = false) String puhelin, @RequestParam AsiakkaanTila tila,
			@RequestParam(value = "kotihoitoyritys", defaultValue = "false") boolean kotihoitoyritys,
			@RequestParam(value = "asumispalveluyritys", defaultValue = "false") boolean asumispalveluyritys,
			@RequestParam(required = false) String katuosoite, @RequestParam(required = false) String postinumero,
			@RequestParam(required = false) String postitoimipaikka, @RequestParam(required = false) String kotisivu,
			@RequestParam(value = "hyvinvointialueet", required = false) List<Hyvinvointialue> hyvinvointialueet,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		fi.sotemindit.astori.model.Kayttaja nykyinenKayttaja = kayttajaRepository.findByKayttajatunnus(istuntoTunnus)
				.orElseThrow(() -> new IllegalArgumentException("Käyttäjää ei löydy"));

		boolean samanniminenAsiakas = asiakasRepository.existsByNimiIgnoreCase(nimi.trim());
		boolean samaYTunnus = yTunnus != null && !yTunnus.trim().isEmpty()
				&& asiakasRepository.existsByyTunnusIgnoreCase(yTunnus.trim());

		// Luodaan uusi asiakas
		Asiakas uusiAsiakas = new Asiakas(nimi, puhelin, sahkoposti, katuosoite, postinumero, postitoimipaikka,
				kotisivu, tila, yTunnus, kuvaus, null);
		uusiAsiakas.setPotilastietojarjestelmat(potilastietojarjestelmat);
		uusiAsiakas.setHyvinvointialueet(hyvinvointialueet);
		uusiAsiakas.setKotihoitoyritys(kotihoitoyritys);
		uusiAsiakas.setAsumispalveluyritys(asumispalveluyritys);

		uusiAsiakas.setKayttaja(nykyinenKayttaja);
		asiakasRepository.save(uusiAsiakas);

		if (samanniminenAsiakas || samaYTunnus) {
			java.util.List<String> varoitukset = new java.util.ArrayList<>();
			if (samanniminenAsiakas) {
				varoitukset.add("asiakkaan nimi '" + nimi.trim() + "' on jo järjestelmässä");
			}
			if (samaYTunnus) {
				varoitukset.add("Y-tunnus '" + yTunnus.trim() + "' on jo järjestelmässä");
			}
			redirectAttributes.addFlashAttribute("varoitus",
					"Asiakas tallennettiin, mutta " + String.join(" ja ", varoitukset) + ".");
		}

		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS",
				"Luotu uusi asiakasorganisaatio: " + uusiAsiakas.getNimi() + " (ID: " + uusiAsiakas.getId() + ")"));

		return "redirect:/asiakkaat";
	}

	// ❌ UUSI: Poistaa asiakkaan ja kaikki siihen liittyvät tiedot järjestelmästä
	@Transactional
	@PostMapping("/asiakas/{id}/poista")
	public String poistaAsiakas(@PathVariable Long id, jakarta.servlet.http.HttpSession session,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {

		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		// 1. Haetaan asiakas tietokannasta
		java.util.Optional<Asiakas> asiakasOpt = asiakasRepository.findById(id);

		if (asiakasOpt.isPresent()) {
			Asiakas asiakas = asiakasOpt.get();
			String asiakkaanNimi = asiakas.getNimi();

			// 2. Poistetaan asiakas (JPA hoitaa cascade-siivoukset)
			asiakasRepository.delete(asiakas);

			// 3. KÄYTTÖLOKITUS: Audit Trail -merkintä
			String lokiViesti = "POISTETTU ASIAKAS: '" + asiakkaanNimi + "' (ID: " + id
					+ ") ja kaikki sen liittyvät tiedot.";
			lokiRepository.save(new Loki(istuntoTunnus, "POISTO", lokiViesti));

			redirectAttributes.addFlashAttribute("viesti", "Asiakas " + asiakkaanNimi + " poistettu onnistuneesti.");
			return "redirect:/asiakkaat"; // Palataan onnistuneen poiston jälkeen yleiseen listaukseen
		}

		redirectAttributes.addFlashAttribute("virhe", "Asiakkaan poisto epäonnistui. Asiakasta ei löytynyt.");
		return "redirect:/asiakkaat";
	}

	// 3. ASIAKASPROFIILI: Näyttää yhden asiakkaan tarkemmat tiedot, yhteyshenkilöt,
	// kirjaukset ja tarjoukset
	@Transactional
	@GetMapping("/asiakas/{id}")
	public String naytaAsiakas(@PathVariable Long id, jakarta.servlet.http.HttpSession session, Model model,
			@RequestParam(value = "returnPage", defaultValue = "0") int returnPage,
			@RequestParam(value = "haku", required = false) String haku,
			@RequestParam(value = "alue", required = false) String alue,
			@RequestParam(value = "tila", required = false) String tila,
			@RequestParam(value = "jarjestelma", required = false) String jarjestelma,
			@RequestParam(value = "kotihoito", defaultValue = "false") boolean kotihoito,
			@RequestParam(value = "asumispalvelu", defaultValue = "false") boolean asumispalvelu) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = asiakasRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löytynyt ID-numerolla: " + id));

		// KÄYTTÖLOKITUS: Tallennetaan tieto tietokantaan, että profiilia on katseltu
		String kuvaus = "Katseltu asiakkaan '" + asiakas.getNimi() + "' (ID: " + id + ") tietoja.";
		lokiRepository.save(new Loki(istuntoTunnus, "KATSELU", kuvaus));

		List<Liitetiedosto> liitteet = liitetiedostoRepository.findByAsiakasIdOrderByLatausaikaDesc(id);
		List<Liitetiedosto> sopimukset = liitteet.stream()
				.filter(liite -> "PALVELUSOPIMUS".equals(liite.getKuvaus()))
				.toList();
		List<Liitetiedosto> asiakasliitteet = liitteet.stream()
				.filter(liite -> "ASIAKASLIITE".equals(liite.getKuvaus()))
				.toList();
		List<Yhteyshenkilo> yhteyshenkilot = yhteyshenkiloRepository.findByAsiakasId(id);
		Yhteyshenkilo organisaationPaayhteyshenkilo = yhteyshenkilot.stream()
				.filter(henkilo -> Boolean.TRUE.equals(henkilo.getOrganisaationPaayhteyshenkilo()))
				.findFirst()
				.orElseGet(() -> yhteyshenkilot.stream()
						.filter(henkilo -> henkilo.getOrganisaationPaayhteyshenkilo() == null
								&& henkilo.getPalveluyksikko() == null)
						.findFirst()
						.orElse(null));
		List<Kirjaus> kirjaukset = kirjausRepository.findByAsiakasIdOrderByLuontiaikaDesc(id);
		List<Tehtava> tehtavat = tehtavaRepository.findByAsiakasIdOrderByValmisAscMaarapaivaAscLuontipaivamaaraDesc(id);

		List<Tuote> tuoteLista = tuoteRepository.findAll();
		List<AsiakasTuote> ostetutTuotteet = asiakasTuoteRepository.findByAsiakasId(id);
		List<Tarjous> tarjoukset = tarjousRepository.findByAsiakasId(id);

		model.addAttribute("asiakas", asiakas);
		model.addAttribute("asiakaslistanPaluusivu", Math.max(0, returnPage));
		model.addAttribute("asiakaslistaHaku", haku == null ? "" : haku);
		model.addAttribute("asiakaslistaAlue", alue == null ? "" : alue);
		model.addAttribute("asiakaslistaTila", tila == null ? "" : tila);
		model.addAttribute("asiakaslistaJarjestelma", jarjestelma == null ? "" : jarjestelma);
		model.addAttribute("asiakaslistaKotihoito", kotihoito);
		model.addAttribute("asiakaslistaAsumispalvelu", asumispalvelu);
		model.addAttribute("liitteet", liitteet);
		model.addAttribute("asiakasliitteet", asiakasliitteet);
		model.addAttribute("sopimukset", sopimukset);
		model.addAttribute("yhteyshenkilot", yhteyshenkilot);
		model.addAttribute("organisaationPaayhteyshenkilo", organisaationPaayhteyshenkilo);
		model.addAttribute("kirjaukset", kirjaukset);
		model.addAttribute("tehtavat", tehtavat);
		model.addAttribute("ostetutTuotteet", ostetutTuotteet);
		model.addAttribute("kaikkiTuotteet", tuoteLista);
		model.addAttribute("tarjoukset", tarjoukset);
		model.addAttribute("tarjouksetMaara", tarjoukset != null ? tarjoukset.size() : 0);
		model.addAttribute("hyvinvointialueet", Hyvinvointialue.values());
		model.addAttribute("potilastietojarjestelmat",
				fi.sotemindit.astori.model.Potilastietojarjestelma.values());
		// Viedään myyntiputken tilat profiilisivulle muokkausta varten
		model.addAttribute("tilat", AsiakkaanTila.values());

		// Haetaan kaikki järjestelmän merkinnät linkitys-alasvetovalikkoa varten
		List<Kirjaus> kaikkiUusimmat = kirjausRepository.findAll();
		model.addAttribute("kaikkiViimeisymmatKirjaukset", kaikkiUusimmat);
		//Haetaan kirjaustyypit profiilisivulle
		model.addAttribute("kirjaustyypit", kirjaustyyppiRepository.findAll());
		model.addAttribute("yritystiedot",
				yritystiedotRepository.findById(1L).orElseGet(Yritystiedot::new));
		Kayttaja kirjautunutKayttaja = kayttajaRepository.findByKayttajatunnus(istuntoTunnus).orElse(null);
		model.addAttribute("palveluntarjoajanEdustaja",
				muodostaKayttajanNimi(kirjautunutKayttaja, istuntoTunnus));
		model.addAttribute("sopimusPaivamaara", LocalDate.now());
		model.addAttribute("kirjauksenPaivamaara", LocalDate.now());
		model.addAttribute("tehtavanLuontipaivamaara", LocalDate.now());

		return "asiakasprofiili";
	}

	@Transactional
	@PostMapping("/asiakas/{asiakasId}/liite")
	public String lisaaAsiakasliite(@PathVariable Long asiakasId,
			@RequestParam(value = "selite", required = false, defaultValue = "") String selite,
			@RequestParam(value = "tiedosto", required = false) MultipartFile tiedosto,
			jakarta.servlet.http.HttpSession session,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) throws IOException {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		if (tiedosto == null || tiedosto.isEmpty()) {
			redirectAttributes.addFlashAttribute("virhe", "Valitse liitetiedosto ennen tallentamista.");
			return "redirect:/asiakas/" + asiakasId;
		}
		if (tiedosto.getSize() > ASIAKASLIITTEEN_ENIMMAISKOKO) {
			redirectAttributes.addFlashAttribute("virhe", "Liitetiedoston enimmäiskoko on 50 Mt.");
			return "redirect:/asiakas/" + asiakasId;
		}

		String tiedostonNimi = turvallinenLiitetiedostonNimi(tiedosto.getOriginalFilename());
		if (tiedostonNimi == null) {
			redirectAttributes.addFlashAttribute("virhe", "Liitetiedoston nimi ei ole kelvollinen.");
			return "redirect:/asiakas/" + asiakasId;
		}

		Liitetiedosto liite = new Liitetiedosto(tiedostonNimi, "ASIAKASLIITE", tiedosto.getBytes(), asiakas);
		liite.setSelite(selite.isBlank() ? null : selite.trim());
		liitetiedostoRepository.save(liite);
		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS",
				"Lisätty liitetiedosto '" + tiedostonNimi + "' asiakkaalle '" + asiakas.getNimi()
						+ "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Liitetiedosto lisätty asiakkaalle.");
		return "redirect:/asiakas/" + asiakasId;
	}

	@Transactional
	@PostMapping("/asiakas/{asiakasId}/sopimus")
	public String luoSopimus(@PathVariable Long asiakasId, jakarta.servlet.http.HttpSession session,
			@RequestParam String palveluntarjoajanNimi, @RequestParam String palveluntarjoajanYTunnus,
			@RequestParam String palveluntarjoajanOsoite, @RequestParam String sopimuksenKohdeJaSisalto,
			@RequestParam String hintaJaMaksuehdot,
			@RequestParam LocalDate aloituspaiva, @RequestParam String palveluntarjoajanEdustaja,
			@RequestParam String asiakkaanEdustaja, @RequestParam String allekirjoitustapa,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes)
			throws IOException, DocumentException {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		if (asiakas.getTila() != AsiakkaanTila.AKTIIVINEN) {
			redirectAttributes.addFlashAttribute("virhe",
					"Sopimuksen voi luoda vain aktiiviselle asiakkaalle.");
			return "redirect:/asiakas/" + asiakasId;
		}
		String validointivirhe = tarkistaSopimustiedot(palveluntarjoajanNimi, palveluntarjoajanYTunnus,
				palveluntarjoajanOsoite, asiakas.getNimi(), asiakas.getyTunnus(),
				muodostaAsiakkaanOsoite(asiakas), sopimuksenKohdeJaSisalto, hintaJaMaksuehdot,
				palveluntarjoajanEdustaja, asiakkaanEdustaja, allekirjoitustapa);
		if (validointivirhe != null) {
			redirectAttributes.addFlashAttribute("virhe", validointivirhe);
			redirectAttributes.addFlashAttribute("avaaSopimuslomake", true);
			redirectAttributes.addFlashAttribute("sopimusLomake",
					java.util.Map.of(
							"palveluntarjoajanNimi", palveluntarjoajanNimi,
							"palveluntarjoajanYTunnus", palveluntarjoajanYTunnus,
							"palveluntarjoajanOsoite", palveluntarjoajanOsoite,
							"sopimuksenKohdeJaSisalto", sopimuksenKohdeJaSisalto,
							"hintaJaMaksuehdot", hintaJaMaksuehdot,
							"aloituspaiva", aloituspaiva.toString(),
							"palveluntarjoajanEdustaja", palveluntarjoajanEdustaja,
							"asiakkaanEdustaja", asiakkaanEdustaja,
							"allekirjoitustapa", allekirjoitustapa));
			return "redirect:/asiakas/" + asiakasId;
		}

		String asiakkaanOsoite = muodostaAsiakkaanOsoite(asiakas);
		SopimusPdfPalvelu.SopimusTiedot sopimustiedot = new SopimusPdfPalvelu.SopimusTiedot(
				palveluntarjoajanNimi.trim(), palveluntarjoajanYTunnus.trim(), palveluntarjoajanOsoite.trim(),
				asiakas.getNimi(), asiakas.getyTunnus(), asiakkaanOsoite, sopimuksenKohdeJaSisalto.trim(),
				hintaJaMaksuehdot.trim(), aloituspaiva,
				palveluntarjoajanEdustaja.trim(), asiakkaanEdustaja.trim(), "sahkoinen".equals(allekirjoitustapa));
		byte[] pdf = sopimusPdfPalvelu.luoSopimusPdf(sopimustiedot);
		String tiedostonNimi = muodostaSopimuksenTiedostonNimi(asiakas.getNimi(), LocalDateTime.now());
		Liitetiedosto sopimus = new Liitetiedosto(tiedostonNimi, "PALVELUSOPIMUS", pdf, asiakas);
		tallennaSopimusTiedot(sopimus, sopimustiedot);
		liitetiedostoRepository.save(sopimus);
		lokiRepository.save(new Loki(istuntoTunnus, "LISÄYS",
				"Luotu palvelusopimus asiakkaalle '" + asiakas.getNimi() + "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Palvelusopimus luotu ja tallennettu asiakkaalle.");
		return "redirect:/asiakas/" + asiakasId;
	}

	@GetMapping("/asiakas/{asiakasId}/sopimus/{sopimusId}/muokkaa")
	@Transactional
	public String muokkaaSopimus(@PathVariable Long asiakasId, @PathVariable Long sopimusId,
			jakarta.servlet.http.HttpSession session, Model model) throws IOException {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto sopimus = haeOmistettuSopimus(asiakasId, sopimusId);
		SopimusPdfPalvelu.SopimusTiedot tiedot;
		boolean vanhaSopimusIlmanTietoja = !sopimus.hasSopimustiedot() && sopimus.getSopimusTiedot() == null;
		if (sopimus.hasSopimustiedot()) {
			tiedot = lueSopimusTiedot(sopimus);
		} else if (sopimus.getSopimusTiedot() != null) {
			tiedot = lueSopimusTiedot(sopimus.getSopimusTiedot());
		} else {
			Yritystiedot yritys = yritystiedotRepository.findById(1L).orElseGet(Yritystiedot::new);
			Kayttaja kayttaja = kayttajaRepository.findByKayttajatunnus(istuntoTunnus).orElse(null);
			tiedot = new SopimusPdfPalvelu.SopimusTiedot(
					arvoTaiTyhja(yritys.getNimi()), arvoTaiTyhja(yritys.getyTunnus()), arvoTaiTyhja(yritys.getOsoite()),
					asiakas.getNimi(), asiakas.getyTunnus(), muodostaAsiakkaanOsoite(asiakas),
					"", "",
					sopimus.getLatausaika() != null ? sopimus.getLatausaika().toLocalDate() : LocalDate.now(),
					muodostaKayttajanNimi(kayttaja, istuntoTunnus),
					"", false);
		}

		model.addAttribute("asiakas", asiakas);
		model.addAttribute("sopimus", sopimus);
		model.addAttribute("sopimustiedot", tiedot);
		model.addAttribute("vanhaSopimusIlmanTietoja", vanhaSopimusIlmanTietoja);
		return "sopimus-muokkaa";
	}

	@Transactional
	@PostMapping("/asiakas/{asiakasId}/sopimus/{sopimusId}/muokkaa")
	public String tallennaMuokattuSopimus(@PathVariable Long asiakasId, @PathVariable Long sopimusId,
			jakarta.servlet.http.HttpSession session, @RequestParam String palveluntarjoajanNimi,
			@RequestParam String palveluntarjoajanYTunnus, @RequestParam String palveluntarjoajanOsoite,
			@RequestParam(required = false, defaultValue = "") String asiakkaanNimi,
			@RequestParam(required = false, defaultValue = "") String asiakkaanYTunnus,
			@RequestParam(required = false, defaultValue = "") String asiakkaanOsoite,
			@RequestParam String sopimuksenKohdeJaSisalto, @RequestParam String hintaJaMaksuehdot,
			@RequestParam LocalDate aloituspaiva, @RequestParam String palveluntarjoajanEdustaja,
			@RequestParam String asiakkaanEdustaja, @RequestParam String allekirjoitustapa,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes)
			throws IOException, DocumentException {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto sopimus = haeOmistettuSopimus(asiakasId, sopimusId);
		String validointivirhe = tarkistaSopimustiedot(palveluntarjoajanNimi, palveluntarjoajanYTunnus,
				palveluntarjoajanOsoite, asiakkaanNimi, asiakkaanYTunnus, asiakkaanOsoite,
				sopimuksenKohdeJaSisalto, hintaJaMaksuehdot,
				palveluntarjoajanEdustaja, asiakkaanEdustaja, allekirjoitustapa);
		if (validointivirhe != null) {
			redirectAttributes.addFlashAttribute("virhe", validointivirhe);
			return "redirect:/asiakas/" + asiakasId + "/sopimus/" + sopimusId + "/muokkaa";
		}

		SopimusPdfPalvelu.SopimusTiedot tiedot = new SopimusPdfPalvelu.SopimusTiedot(
				palveluntarjoajanNimi.trim(), palveluntarjoajanYTunnus.trim(), palveluntarjoajanOsoite.trim(),
				asiakkaanNimi.trim(), asiakkaanYTunnus.trim(), asiakkaanOsoite.trim(),
				sopimuksenKohdeJaSisalto.trim(), hintaJaMaksuehdot.trim(), aloituspaiva,
				palveluntarjoajanEdustaja.trim(), asiakkaanEdustaja.trim(), "sahkoinen".equals(allekirjoitustapa));
		sopimus.setData(sopimusPdfPalvelu.luoSopimusPdf(tiedot));
		tallennaSopimusTiedot(sopimus, tiedot);
		sopimus.setSopimusTiedot(null);
		liitetiedostoRepository.save(sopimus);
		lokiRepository.save(new Loki(istuntoTunnus, "MUOKKAUS",
				"Muokattu palvelusopimusta '" + sopimus.getTiedostonNimi() + "' asiakkaalla '"
						+ asiakas.getNimi() + "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Sopimuksen tiedot ja PDF päivitetty.");
		return "redirect:/asiakas/" + asiakasId;
	}

	@GetMapping("/asiakas/{asiakasId}/sopimus/{sopimusId}/lataa")
	public ResponseEntity<byte[]> lataaSopimus(@PathVariable Long asiakasId, @PathVariable Long sopimusId,
			jakarta.servlet.http.HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto sopimus = liitetiedostoRepository.findById(sopimusId)
				.filter(liite -> liite.getAsiakas().getId().equals(asiakasId)
						&& "PALVELUSOPIMUS".equals(liite.getKuvaus()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sopimusta ei löytynyt."));

		HttpHeaders otsakkeet = new HttpHeaders();
		otsakkeet.setContentType(MediaType.APPLICATION_PDF);
		otsakkeet.setContentDisposition(ContentDisposition.attachment()
				.filename(sopimus.getTiedostonNimi(), StandardCharsets.UTF_8).build());
		otsakkeet.setContentLength(sopimus.getData().length);
		return new ResponseEntity<>(sopimus.getData(), otsakkeet, HttpStatus.OK);
	}

	@GetMapping("/asiakas/{asiakasId}/liite/{liiteId}/lataa")
	public ResponseEntity<byte[]> lataaAsiakasliite(@PathVariable Long asiakasId, @PathVariable Long liiteId,
			jakarta.servlet.http.HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}

		haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto liite = haeOmistettuAsiakasliite(asiakasId, liiteId);
		HttpHeaders otsakkeet = new HttpHeaders();
		otsakkeet.setContentType(MediaType.APPLICATION_OCTET_STREAM);
		otsakkeet.setContentDisposition(ContentDisposition.attachment()
				.filename(liite.getTiedostonNimi(), StandardCharsets.UTF_8).build());
		otsakkeet.setContentLength(liite.getData().length);
		otsakkeet.set("X-Content-Type-Options", "nosniff");
		return new ResponseEntity<>(liite.getData(), otsakkeet, HttpStatus.OK);
	}

	@Transactional
	@PostMapping("/asiakas/{asiakasId}/liite/{liiteId}/poista")
	public String poistaAsiakasliite(@PathVariable Long asiakasId, @PathVariable Long liiteId,
			jakarta.servlet.http.HttpSession session,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto liite = haeOmistettuAsiakasliite(asiakasId, liiteId);
		liitetiedostoRepository.delete(liite);
		lokiRepository.save(new Loki(istuntoTunnus, "POISTO",
				"Poistettu liitetiedosto '" + liite.getTiedostonNimi() + "' asiakkaalta '" + asiakas.getNimi()
						+ "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Liitetiedosto poistettu.");
		return "redirect:/asiakas/" + asiakasId;
	}

	private Liitetiedosto haeOmistettuSopimus(Long asiakasId, Long sopimusId) {
		return liitetiedostoRepository.findById(sopimusId)
				.filter(liite -> liite.getAsiakas().getId().equals(asiakasId)
						&& "PALVELUSOPIMUS".equals(liite.getKuvaus()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sopimusta ei löytynyt."));
	}

	private Liitetiedosto haeOmistettuAsiakasliite(Long asiakasId, Long liiteId) {
		return liitetiedostoRepository.findById(liiteId)
				.filter(liite -> liite.getAsiakas().getId().equals(asiakasId)
						&& "ASIAKASLIITE".equals(liite.getKuvaus()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Liitetiedostoa ei löytynyt."));
	}

	private String turvallinenLiitetiedostonNimi(String alkuperainenNimi) {
		if (alkuperainenNimi == null) {
			return null;
		}
		String tiedostonNimi = alkuperainenNimi.replace('\\', '/');
		tiedostonNimi = tiedostonNimi.substring(tiedostonNimi.lastIndexOf('/') + 1)
				.replaceAll("[\\p{Cntrl}]", "").trim();
		return tiedostonNimi.isEmpty() || tiedostonNimi.length() > 255 ? null : tiedostonNimi;
	}

	private String tarkistaSopimustiedot(String palveluntarjoajanNimi, String palveluntarjoajanYTunnus,
			String palveluntarjoajanOsoite, String asiakkaanNimi, String asiakkaanYTunnus, String asiakkaanOsoite,
			String sopimuksenKohdeJaSisalto, String hintaJaMaksuehdot,
			String palveluntarjoajanEdustaja, String asiakkaanEdustaja, String allekirjoitustapa) {
		if (!onKelvollinenTeksti(palveluntarjoajanNimi, 150)) {
			return "Tarkista palveluntarjoajan nimi.";
		}
		if (!onKelvollinenTeksti(palveluntarjoajanOsoite, 250)) {
			return "Tarkista palveluntarjoajan osoite.";
		}
		if (!onKelvollinenValinnainenTeksti(asiakkaanNimi, 150)) {
			return "Asiakkaan nimi on liian pitkä.";
		}
		if (!onKelvollinenValinnainenTeksti(asiakkaanYTunnus, 20)) {
			return "Asiakkaan Y-tunnus on liian pitkä.";
		}
		if (!onKelvollinenValinnainenTeksti(asiakkaanOsoite, 250)) {
			return "Asiakkaan osoite on liian pitkä.";
		}
		if (!onKelvollinenTeksti(sopimuksenKohdeJaSisalto, 5000)) {
			return "Täytä sopimuksen kohde ja sisältö.";
		}
		if (!onKelvollinenTeksti(hintaJaMaksuehdot, 5000)) {
			return "Täytä palvelun hinta ja maksuehdot.";
		}
		if (!onKelvollinenTeksti(palveluntarjoajanEdustaja, 150)) {
			return "Täytä palveluntarjoajan edustaja.";
		}
		if (!onKelvollinenTeksti(asiakkaanEdustaja, 150)) {
			return "Täytä asiakkaan edustaja.";
		}
		if (!Set.of("paperinen", "sahkoinen").contains(allekirjoitustapa)) {
			return "Valitse sopimuksen allekirjoitustapa.";
		}
		return null;
	}

	private String arvoTaiTyhja(String arvo) {
		return arvo == null ? "" : arvo;
	}

	private boolean onKelvollinenValinnainenTeksti(String arvo, int enimmainspituus) {
		return arvo == null || arvo.length() <= enimmainspituus;
	}

	private void tallennaSopimusTiedot(Liitetiedosto sopimus, SopimusPdfPalvelu.SopimusTiedot tiedot) {
		sopimus.setPalveluntarjoajanNimi(tiedot.palveluntarjoajanNimi());
		sopimus.setPalveluntarjoajanYTunnus(tiedot.palveluntarjoajanYTunnus());
		sopimus.setPalveluntarjoajanOsoite(tiedot.palveluntarjoajanOsoite());
		sopimus.setAsiakkaanNimi(tiedot.asiakkaanNimi());
		sopimus.setAsiakkaanYTunnus(tiedot.asiakkaanYTunnus());
		sopimus.setAsiakkaanOsoite(tiedot.asiakkaanOsoite());
		sopimus.setSopimuksenKohdeJaSisalto(tiedot.sopimuksenKohdeJaSisalto());
		sopimus.setHintaJaMaksuehdot(tiedot.hintaJaMaksuehdot());
		sopimus.setSopimuksenAloituspaiva(tiedot.aloituspaiva());
		sopimus.setPalveluntarjoajanEdustaja(tiedot.palveluntarjoajanEdustaja());
		sopimus.setAsiakkaanEdustaja(tiedot.asiakkaanEdustaja());
		sopimus.setSahkoinenAllekirjoitus(tiedot.sahkoinenAllekirjoitus());
	}

	private SopimusPdfPalvelu.SopimusTiedot lueSopimusTiedot(Liitetiedosto sopimus) {
		return new SopimusPdfPalvelu.SopimusTiedot(
				sopimus.getPalveluntarjoajanNimi(), sopimus.getPalveluntarjoajanYTunnus(),
				sopimus.getPalveluntarjoajanOsoite(), sopimus.getAsiakkaanNimi(), sopimus.getAsiakkaanYTunnus(),
				sopimus.getAsiakkaanOsoite(), sopimus.getSopimuksenKohdeJaSisalto(),
				sopimus.getHintaJaMaksuehdot(), sopimus.getSopimuksenAloituspaiva(),
				sopimus.getPalveluntarjoajanEdustaja(), sopimus.getAsiakkaanEdustaja(),
				Boolean.TRUE.equals(sopimus.getSahkoinenAllekirjoitus()));
	}

	private SopimusPdfPalvelu.SopimusTiedot lueSopimusTiedot(String json) throws IOException {
		Map<String, String> arvot = objectMapper.readValue(json, new TypeReference<>() {});
		return new SopimusPdfPalvelu.SopimusTiedot(
				arvot.get("palveluntarjoajanNimi"), arvot.get("palveluntarjoajanYTunnus"),
				arvot.get("palveluntarjoajanOsoite"), arvot.get("asiakkaanNimi"),
				arvot.get("asiakkaanYTunnus"), arvot.get("asiakkaanOsoite"),
				arvot.get("sopimuksenKohdeJaSisalto"), arvot.get("hintaJaMaksuehdot"),
				LocalDate.parse(arvot.get("aloituspaiva")), arvot.get("palveluntarjoajanEdustaja"),
				arvot.get("asiakkaanEdustaja"), Boolean.parseBoolean(arvot.get("sahkoinenAllekirjoitus")));
	}

	@Transactional
	@PostMapping("/asiakas/{asiakasId}/sopimus/{sopimusId}/poista")
	public String poistaSopimus(@PathVariable Long asiakasId, @PathVariable Long sopimusId,
			jakarta.servlet.http.HttpSession session,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = haeOmistettuAsiakas(asiakasId, istuntoTunnus);
		Liitetiedosto sopimus = liitetiedostoRepository.findById(sopimusId)
				.filter(liite -> liite.getAsiakas().getId().equals(asiakasId)
						&& "PALVELUSOPIMUS".equals(liite.getKuvaus()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sopimusta ei löytynyt."));

		liitetiedostoRepository.delete(sopimus);
		lokiRepository.save(new Loki(istuntoTunnus, "POISTO",
				"Poistettu palvelusopimus '" + sopimus.getTiedostonNimi() + "' asiakkaalta '"
						+ asiakas.getNimi() + "' (ID: " + asiakasId + ")."));
		redirectAttributes.addFlashAttribute("viesti", "Palvelusopimus poistettu.");
		return "redirect:/asiakas/" + asiakasId;
	}

	private Asiakas haeOmistettuAsiakas(Long asiakasId, String istuntoTunnus) {
		Asiakas asiakas = asiakasRepository.findById(asiakasId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asiakasta ei löytynyt."));
		if (asiakas.getKayttaja() == null
				|| !istuntoTunnus.equals(asiakas.getKayttaja().getKayttajatunnus())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Asiakasta ei löytynyt.");
		}
		return asiakas;
	}

	private boolean onKelvollinenTeksti(String arvo, int enimmainspituus) {
		return arvo != null && !arvo.isBlank() && arvo.length() <= enimmainspituus;
	}

	private String muodostaKayttajanNimi(Kayttaja kayttaja, String kayttajatunnus) {
		if (kayttaja == null) {
			return kayttajatunnus;
		}
		String nimi = ((kayttaja.getEtunimi() == null ? "" : kayttaja.getEtunimi().trim()) + " "
				+ (kayttaja.getSukunimi() == null ? "" : kayttaja.getSukunimi().trim())).trim();
		return nimi.isEmpty() ? kayttajatunnus : nimi;
	}

	private String muodostaAsiakkaanOsoite(Asiakas asiakas) {
		StringBuilder osoite = new StringBuilder();
		if (asiakas.getKatuosoite() != null && !asiakas.getKatuosoite().isBlank()) {
			osoite.append(asiakas.getKatuosoite().trim());
		}
		String postiosoite = ((asiakas.getPostinumero() == null ? "" : asiakas.getPostinumero().trim()) + " "
				+ (asiakas.getPostitoimipaikka() == null ? "" : asiakas.getPostitoimipaikka().trim())).trim();
		if (!postiosoite.isEmpty()) {
			if (!osoite.isEmpty()) {
				osoite.append(", ");
			}
			osoite.append(postiosoite);
		}
		return osoite.toString();
	}

	private String muodostaSopimuksenTiedostonNimi(String asiakkaanNimi, LocalDateTime luontiaika) {
		String turvallinenNimi = Normalizer.normalize(asiakkaanNimi, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "")
				.replaceAll("[^A-Za-z0-9._-]+", "_");
		if (turvallinenNimi.isBlank()) {
			turvallinenNimi = "asiakas";
		}
		String aikaleima = luontiaika.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
		return "Palvelusopimus_" + turvallinenNimi + "_" + aikaleima + ".pdf";
	}

	// 6. TUOTTEEN LISAAMINEN ASIAKKAALLE
	@PostMapping("/asiakas/{asiakasId}/lisaa-tuote")
	public String kirjaaMyynti(@PathVariable Long asiakasId, @RequestParam Long tuoteId,
			@RequestParam java.math.BigDecimal maara, @RequestParam java.math.BigDecimal myyntihinta,
			jakarta.servlet.http.HttpSession session, @RequestParam(required = false) String ostopaivamaara,
			org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = asiakasRepository.findById(asiakasId)
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löytynyt"));
		if (asiakas.getTila() != AsiakkaanTila.AKTIIVINEN) {
			redirectAttributes.addFlashAttribute("virhe",
					"Tuotteita tai palveluja voi lisätä vain aktiiviselle asiakkaalle.");
			return "redirect:/asiakas/" + asiakasId;
		}
		Tuote tuote = tuoteRepository.findById(tuoteId)
				.orElseThrow(() -> new IllegalArgumentException("Tuotetta ei löytynyt"));

		fi.sotemindit.astori.model.AsiakasTuote uusiMyynti = new fi.sotemindit.astori.model.AsiakasTuote(asiakas, tuote,
				myyntihinta, maara);

		if (ostopaivamaara != null && !ostopaivamaara.trim().isEmpty()) {
			uusiMyynti.setOstopaivamaara(java.time.LocalDate.parse(ostopaivamaara));
		} else {
			uusiMyynti.setOstopaivamaara(java.time.LocalDate.now()); // Oletus: tämä päivä
		}

		asiakasTuoteRepository.save(uusiMyynti);

		return "redirect:/asiakas/" + asiakasId;
	}

	// 7. ASIAKKAAN MUOKKAUS: Päivittää asiakkaan perustiedot, tilan, osoitteet,
	// kotisivun ja Y-TUNNUKSEN
	// 💡 KORJATTU: Mukana nyt dynaaminen kuvaus-parametrin vastaanotto ja tallennus
	// muokkauksessa
	@PostMapping("/asiakas/{id}/muokkaa")
	public String muokkaaAsiakasta(@PathVariable Long id, @RequestParam String nimi,
			@RequestParam(value = "yTunnus", required = false) String yTunnus,
			@RequestParam(value = "potilastietojarjestelmat", required = false)
					List<fi.sotemindit.astori.model.Potilastietojarjestelma> potilastietojarjestelmat,
			@RequestParam(required = false) String kuvaus, // 💡 LISÄTTY: Vastaanotetaan laaja kuvausteksti lomakkeelta
			@RequestParam(required = false) String sahkoposti, @RequestParam(required = false) String puhelin,
			@RequestParam AsiakkaanTila tila, @RequestParam(required = false) String katuosoite,
			@RequestParam(required = false) String postinumero, @RequestParam(required = false) String postitoimipaikka,
			@RequestParam(required = false) String kotisivu,
			@RequestParam(value = "hyvinvointialueet", required = false) List<Hyvinvointialue> hyvinvointialueet,
			@RequestParam(value = "kotihoitoyritys", defaultValue = "false") boolean kotihoitoyritys,
			@RequestParam(value = "asumispalveluyritys", defaultValue = "false") boolean asumispalveluyritys,
			@RequestParam(value = "returnPage", defaultValue = "0") int returnPage,
			jakarta.servlet.http.HttpSession session) {

		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		Asiakas asiakas = asiakasRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Asiakasta ei löydy ID:llä: " + id));

		// Päivitetään kaikki arvot standardinmukaisesti, mukana nyt laaja kuvaus
		asiakas.setNimi(nimi);
		asiakas.setyTunnus(yTunnus);
		asiakas.setPotilastietojarjestelmat(potilastietojarjestelmat);
		asiakas.setKuvaus(kuvaus); // 💡 LISÄTTY: Asetetaan uusi teksti oliolle
		asiakas.setSahkoposti(sahkoposti);
		asiakas.setPuhelin(puhelin);
		asiakas.setTila(tila);
		asiakas.setKatuosoite(katuosoite);
		asiakas.setPostinumero(postinumero);
		asiakas.setPostitoimipaikka(postitoimipaikka);
		asiakas.setKotisivu(kotisivu);
		asiakas.setHyvinvointialueet(hyvinvointialueet);
		asiakas.setKotihoitoyritys(kotihoitoyritys);
		asiakas.setAsumispalveluyritys(asumispalveluyritys);

		asiakasRepository.save(asiakas);

		return "redirect:/asiakas/" + id + "?returnPage=" + Math.max(0, returnPage);
	}

	// 💡 LISÄTTY: Täydellinen Live Search, joka palauttaa pelkät valmiit
	// taulukkorivit koko kannasta
	@org.springframework.web.bind.annotation.GetMapping("/asiakkaat/live-haku")
	@org.springframework.web.bind.annotation.ResponseBody
	public String liveHaku(jakarta.servlet.http.HttpSession session,
			@org.springframework.web.bind.annotation.RequestParam(value = "haku", required = false, defaultValue = "") String haku,
			@org.springframework.web.bind.annotation.RequestParam(value = "alue", required = false) String alue,
			@org.springframework.web.bind.annotation.RequestParam(value = "tila", required = false) String tila,
			@org.springframework.web.bind.annotation.RequestParam(value = "jarjestelma", required = false) String jarjestelma,
			@org.springframework.web.bind.annotation.RequestParam(value = "kotihoito", defaultValue = "false") boolean kotihoito,
			@org.springframework.web.bind.annotation.RequestParam(value = "asumispalvelu", defaultValue = "false") boolean asumispalvelu,
			@org.springframework.web.bind.annotation.RequestParam(value = "returnPage", defaultValue = "0") int returnPage) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "";
		}

		Hyvinvointialue valittuAlue = null;
		if (alue != null && !alue.isBlank()) {
			try {
				valittuAlue = Hyvinvointialue.valueOf(alue.trim());
			} catch (IllegalArgumentException ignored) {
			}
		}

		AsiakkaanTila valittuTila = null;
		if (tila != null && !tila.isBlank()) {
			try {
				valittuTila = AsiakkaanTila.valueOf(tila.trim());
			} catch (IllegalArgumentException ignored) {
			}
		}
		Potilastietojarjestelma valittuJarjestelma = valittuPotilastietojarjestelma(jarjestelma);

		// Haetaan max 50 osumaa aakkosjärjestyksessä koko tietokannasta yli
		// sivutusrajojen
		org.springframework.data.domain.Pageable maxOsumat = org.springframework.data.domain.PageRequest.of(0, 50,
				org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "nimi"));

		org.springframework.data.domain.Page<fi.sotemindit.astori.model.Asiakas> tulokset = asiakasRepository.haeSuodattimilla(
				istuntoTunnus, valittuTila, valittuAlue, valittuJarjestelma,
				kotihoito, asumispalvelu, haku.trim(), maxOsumat);

		// Rakennetaan dynaamiset taulukkorivit puhtaaksi tekstiksi ilman erillistä
		// JSP-tiedostoa
		StringBuilder html = new StringBuilder();
		String contextPath = session.getServletContext().getContextPath();
		int asiakaslistanPaluusivu = Math.max(0, returnPage);
		String paluulinkinHakuehdot = asiakaslistanHakuehtojenQuery(asiakaslistanPaluusivu, haku, alue, tila,
				jarjestelma, kotihoito, asumispalvelu);

		for (fi.sotemindit.astori.model.Asiakas a : tulokset.getContent()) {
			html.append("<tr>");
			html.append("<td><strong><a href=\"").append(contextPath).append("/asiakas/").append(a.getId())
					.append("?").append(paluulinkinHakuehdot)
					.append("\" class=\"text-decoration-none text-dark\">").append(a.getNimi())
					.append("</a></strong></td>");
			html.append("<td>").append(a.getPostitoimipaikka() != null ? a.getPostitoimipaikka() : "")
					.append("</td>");
			html.append("<td>").append(a.getyTunnus() != null ? a.getyTunnus() : "").append("</td>");
			html.append("<td>").append(a.getPuhelin() != null ? a.getPuhelin() : "").append("</td>");
			html.append("<td>").append(a.getSahkoposti() != null ? a.getSahkoposti() : "").append("</td>");
			html.append("<td><span class=\"badge bg-primary\">").append(a.getTila()).append("</span></td>");
			html.append("<td>");
			if (a.isKotihoitoyritys()) {
				html.append("<span class=\"badge bg-info text-dark me-1\">Kotihoito</span>");
			}
			if (a.isAsumispalveluyritys()) {
				html.append("<span class=\"badge bg-warning text-dark\">Asumispalvelut</span>");
			}
			html.append("</td>");
			html.append("<td class=\"text-end\"><a href=\"").append(contextPath).append("/asiakas/").append(a.getId())
					.append("?").append(paluulinkinHakuehdot)
					.append("\" class=\"btn btn-sm btn-outline-primary fw-bold\">Avaa profiili</a></td>");
			html.append("</tr>");
		}

		if (tulokset.getContent().isEmpty()) {
			html.append(
					"<tr><td colspan=\"8\" class=\"text-center py-4 text-muted\">Hakuehdolla ei löytynyt yhtään asiakasta koko tietokannasta.</td></tr>");
		}

		return html.toString();
	}

	@Transactional
	@PostMapping("/palvelu/muokkaa/{id}")
	public String muokkaaMyytyaPalvelua(@PathVariable Long id, @RequestParam java.math.BigDecimal maara,
			@RequestParam java.math.BigDecimal myyntihinta, @RequestParam String ostopaivamaara,
			@RequestParam Long asiakasId, jakarta.servlet.http.HttpSession session) {
		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		fi.sotemindit.astori.model.AsiakasTuote palvelu = asiakasTuoteRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Myytyä palvelua ei löytynyt ID-numerolla: " + id));

		// Päivitetään muuttuneet kentät
		palvelu.setMaara(maara);
		palvelu.setMyyntihinta(myyntihinta);
		palvelu.setOstopaivamaara(java.time.LocalDate.parse(ostopaivamaara));

		asiakasTuoteRepository.save(palvelu);

		// Palataan siististi takaisin asiakkaan profiiliin
		return "redirect:/asiakas/" + asiakasId;
	}

	// 2. REITTI: Poistaa tuotteen / palvelun asiakkaan kortilta kokonaan
	@PostMapping("/palvelu/poista/{id}")
	public String poistaAsiakasTuote(jakarta.servlet.http.HttpSession session, @PathVariable Long id) {

		String istuntoTunnus = (String) session.getAttribute("kirjautunutKayttaja");
		if (istuntoTunnus == null) {
			return "redirect:/login";
		}

		AsiakasTuote poistettava = asiakasTuoteRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Poistettavaa riviä ei löytynyt ID-numerolla: " + id));

		Long asiakasId = poistettava.getAsiakas().getId();

		// Poistetaan tietokantarivi
		asiakasTuoteRepository.delete(poistettava);

		return "redirect:/asiakas/" + asiakasId + "?success=service_deleted";
	}

}
