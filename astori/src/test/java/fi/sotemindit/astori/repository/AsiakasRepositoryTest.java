package fi.sotemindit.astori.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.AsiakkaanTila;
import fi.sotemindit.astori.model.Hyvinvointialue;
import fi.sotemindit.astori.model.Kayttaja;
import fi.sotemindit.astori.model.Potilastietojarjestelma;

@SpringBootTest
class AsiakasRepositoryTest {

	@Autowired
	private AsiakasRepository asiakasRepository;

	@Autowired
	private KayttajaRepository kayttajaRepository;

	@Autowired
	private EntityManager entityManager;

	@Test
	@Transactional
	void findsDuplicateCustomerNameAndBusinessIdCaseInsensitively() {
		String tunnus = "duplicate-customer-test-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));
		Asiakas asiakas = new Asiakas();
		asiakas.setNimi("Duplicate Customer");
		asiakas.setyTunnus("1234567-8");
		asiakas.setKayttaja(kayttaja);
		asiakasRepository.saveAndFlush(asiakas);

		assertEquals(true, asiakasRepository.existsByNimiIgnoreCase("duplicate customer"));
		assertEquals(true, asiakasRepository.existsByyTunnusIgnoreCase("1234567-8"));
	}

	@Test
	@Transactional
	void filtersByEitherOrBothCompanyTypes() {
		String tunnus = "company-type-test-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));

		tallennaAsiakas(kayttaja, "Ei tyyppiä", false, false);
		tallennaAsiakas(kayttaja, "Kotihoito", true, false);
		tallennaAsiakas(kayttaja, "Asumispalvelut", false, true);
		tallennaAsiakas(kayttaja, "Molemmat", true, true);

		assertEquals(Set.of("Ei tyyppiä", "Kotihoito", "Asumispalvelut", "Molemmat"),
				haeNimet(tunnus, false, false));
		assertEquals(Set.of("Kotihoito", "Molemmat"), haeNimet(tunnus, true, false));
		assertEquals(Set.of("Asumispalvelut", "Molemmat"), haeNimet(tunnus, false, true));
		assertEquals(Set.of("Kotihoito", "Asumispalvelut", "Molemmat"), haeNimet(tunnus, true, true));
	}

	@Test
	@Transactional
	void savesAndFiltersCustomerByMultipleWellbeingAreas() {
		String tunnus = "wellbeing-area-test-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));
		Asiakas asiakas = new Asiakas();
		asiakas.setNimi("Usean alueen asiakas");
		asiakas.setKayttaja(kayttaja);
		asiakas.setHyvinvointialueet(
				java.util.List.of(Hyvinvointialue.HELSINKI, Hyvinvointialue.PIRKANMAA));
		asiakasRepository.saveAndFlush(asiakas);

		assertEquals(Set.of("Usean alueen asiakas"), haeNimet(tunnus, Hyvinvointialue.HELSINKI));
		assertEquals(Set.of("Usean alueen asiakas"), haeNimet(tunnus, Hyvinvointialue.PIRKANMAA));
	}

	@Test
	@Transactional
	void savesAndReloadsMultiplePatientInformationSystems() {
		String tunnus = "patient-systems-test-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));
		Asiakas asiakas = new Asiakas();
		asiakas.setNimi("Usean järjestelmän asiakas");
		asiakas.setKayttaja(kayttaja);
		asiakas.setPotilastietojarjestelmat(List.of(
				fi.sotemindit.astori.model.Potilastietojarjestelma.HILKKA,
				fi.sotemindit.astori.model.Potilastietojarjestelma.APOTTI));
		Asiakas tallennettu = asiakasRepository.saveAndFlush(asiakas);
		Long asiakasId = tallennettu.getId();

		entityManager.clear();

		assertEquals(List.of(
				fi.sotemindit.astori.model.Potilastietojarjestelma.HILKKA,
				fi.sotemindit.astori.model.Potilastietojarjestelma.APOTTI),
				asiakasRepository.findById(asiakasId).orElseThrow().getPotilastietojarjestelmat());
	}

	@Test
	@Transactional
	void filtersCustomersByPatientInformationSystemWithoutDuplicates() {
		String tunnus = "patient-system-filter-test-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));
		Asiakas useanJarjestelmanAsiakas = new Asiakas();
		useanJarjestelmanAsiakas.setNimi("Usean järjestelmän asiakas");
		useanJarjestelmanAsiakas.setKayttaja(kayttaja);
		useanJarjestelmanAsiakas.setPotilastietojarjestelmat(
				List.of(Potilastietojarjestelma.HILKKA, Potilastietojarjestelma.APOTTI));
		asiakasRepository.save(useanJarjestelmanAsiakas);

		Asiakas eriJarjestelmanAsiakas = new Asiakas();
		eriJarjestelmanAsiakas.setNimi("Toisen järjestelmän asiakas");
		eriJarjestelmanAsiakas.setKayttaja(kayttaja);
		eriJarjestelmanAsiakas.setPotilastietojarjestelmat(List.of(Potilastietojarjestelma.LIFECARE));
		asiakasRepository.saveAndFlush(eriJarjestelmanAsiakas);

		assertEquals(Set.of("Usean järjestelmän asiakas"),
				haeNimet(tunnus, Potilastietojarjestelma.HILKKA));
		assertEquals(Set.of("Usean järjestelmän asiakas"),
				haeNimet(tunnus, Potilastietojarjestelma.APOTTI));
	}

	@Test
	@Transactional
	void unpagedSearchReturnsEveryMatchingCustomer() {
		String tunnus = "unpaged-customer-print-" + UUID.randomUUID();
		Kayttaja kayttaja = kayttajaRepository.save(new Kayttaja(tunnus, "password-hash",
				"Testi", "Käyttäjä", "test@example.com", "0401234567"));
		List<Asiakas> asiakkaat = new java.util.ArrayList<>();
		for (int indeksi = 0; indeksi < 12; indeksi++) {
			Asiakas asiakas = new Asiakas();
			asiakas.setNimi("Tuloste asiakas " + indeksi);
			asiakas.setKayttaja(kayttaja);
			asiakas.setTila(AsiakkaanTila.AKTIIVINEN);
			asiakas.setKotihoitoyritys(true);
			asiakkaat.add(asiakas);
		}
		Asiakas suodatettuPois = new Asiakas();
		suodatettuPois.setNimi("Tuloste asiakas, ei kotihoitoa");
		suodatettuPois.setKayttaja(kayttaja);
		suodatettuPois.setTila(AsiakkaanTila.AKTIIVINEN);
		asiakkaat.add(suodatettuPois);
		asiakasRepository.saveAllAndFlush(asiakkaat);

		List<Asiakas> tulokset = asiakasRepository.haeSuodattimilla(
				tunnus, AsiakkaanTila.AKTIIVINEN, null, null, true, false, "Tuloste asiakas",
				Pageable.unpaged()).getContent();

		assertEquals(12, tulokset.size());
	}

	private void tallennaAsiakas(Kayttaja kayttaja, String nimi, boolean kotihoito, boolean asumispalvelut) {
		Asiakas asiakas = new Asiakas();
		asiakas.setNimi(nimi);
		asiakas.setKayttaja(kayttaja);
		asiakas.setKotihoitoyritys(kotihoito);
		asiakas.setAsumispalveluyritys(asumispalvelut);
		asiakasRepository.save(asiakas);
	}

	private Set<String> haeNimet(String tunnus, boolean kotihoito, boolean asumispalvelut) {
		Page<Asiakas> asiakkaat = asiakasRepository.haeSuodattimilla(
				tunnus, null, null, null, kotihoito, asumispalvelut, "", PageRequest.of(0, 20));
		return asiakkaat.getContent().stream().map(Asiakas::getNimi).collect(Collectors.toSet());
	}

	private Set<String> haeNimet(String tunnus, Hyvinvointialue alue) {
		Page<Asiakas> asiakkaat = asiakasRepository.haeSuodattimilla(
				tunnus, null, alue, null, false, false, "", PageRequest.of(0, 20));
		return asiakkaat.getContent().stream().map(Asiakas::getNimi).collect(Collectors.toSet());
	}

	private Set<String> haeNimet(String tunnus, Potilastietojarjestelma jarjestelma) {
		Page<Asiakas> asiakkaat = asiakasRepository.haeSuodattimilla(
				tunnus, null, null, jarjestelma, false, false, "", PageRequest.of(0, 20));
		return asiakkaat.getContent().stream().map(Asiakas::getNimi).collect(Collectors.toSet());
	}
}
