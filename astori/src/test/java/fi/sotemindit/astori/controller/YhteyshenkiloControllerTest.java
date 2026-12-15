package fi.sotemindit.astori.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.Kayttaja;
import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Yhteyshenkilo;
import fi.sotemindit.astori.repository.AsiakasRepository;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.PalveluyksikkoRepository;
import fi.sotemindit.astori.repository.YhteyshenkiloRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class YhteyshenkiloControllerTest {

	@Mock
	private YhteyshenkiloRepository yhteyshenkiloRepository;

	@Mock
	private AsiakasRepository asiakasRepository;

	@Mock
	private LokiRepository lokiRepository;

	@Mock
	private PalveluyksikkoRepository palveluyksikkoRepository;

	@Mock
	private HttpSession session;

	private YhteyshenkiloController controller;

	@BeforeEach
	void setUp() {
		controller = new YhteyshenkiloController();
		ReflectionTestUtils.setField(controller, "yhteyshenkiloRepository", yhteyshenkiloRepository);
		ReflectionTestUtils.setField(controller, "asiakasRepository", asiakasRepository);
		ReflectionTestUtils.setField(controller, "lokiRepository", lokiRepository);
		ReflectionTestUtils.setField(controller, "palveluyksikkoRepository", palveluyksikkoRepository);
		when(session.getAttribute("kirjautunutKayttaja")).thenReturn("kayttaja");
	}

	@Test
	void createsFirstContactAsOrganizationPrimaryContactWhenSelected() {
		when(asiakasRepository.findById(7L)).thenReturn(Optional.of(luoAsiakas("kayttaja")));
		when(yhteyshenkiloRepository.findByAsiakasId(7L)).thenReturn(List.of());

		String result = controller.lisaaYhteyshenkilo(
				session, 7L, "Yhteyshenkilö", "Johtaja", "yhteys@example.fi", "0401234567",
				"ORGANISAATION_PAAYHTEYSHENKILO");

		assertEquals("redirect:/asiakas/7", result);
		verify(yhteyshenkiloRepository).save(argThat(henkilo ->
				Boolean.TRUE.equals(henkilo.getOrganisaationPaayhteyshenkilo())
						&& henkilo.getPalveluyksikko() == null));
		verify(yhteyshenkiloRepository).saveAll(anyList());
		verify(lokiRepository).save(any(Loki.class));
	}

	@Test
	void deletesContactOwnedBySignedInUserAndReturnsToCustomer() {
		Yhteyshenkilo yhteyshenkilo = luoYhteyshenkilo("kayttaja");
		when(yhteyshenkiloRepository.findById(12L)).thenReturn(Optional.of(yhteyshenkilo));

		String result = controller.poistaYhteyshenkilo(12L, session);

		assertEquals("redirect:/asiakas/7", result);
		verify(yhteyshenkiloRepository).delete(yhteyshenkilo);
		verify(lokiRepository).save(any(Loki.class));
	}

	@Test
	void doesNotDeleteContactOwnedByAnotherUser() {
		Yhteyshenkilo yhteyshenkilo = luoYhteyshenkilo("toinen-kayttaja");
		when(yhteyshenkiloRepository.findById(12L)).thenReturn(Optional.of(yhteyshenkilo));

		assertThrows(IllegalArgumentException.class,
				() -> controller.poistaYhteyshenkilo(12L, session));

		verify(yhteyshenkiloRepository, never()).delete(yhteyshenkilo);
		verify(lokiRepository, never()).save(any(Loki.class));
	}

	@Test
	void promotesSelectedContactAndDemotesPreviousPrimaryContact() {
		Asiakas asiakas = luoAsiakas("kayttaja");
		Yhteyshenkilo vanhaPaayhteyshenkilo = luoYhteyshenkilo("kayttaja");
		vanhaPaayhteyshenkilo.setId(11L);
		vanhaPaayhteyshenkilo.setOrganisaationPaayhteyshenkilo(true);
		Yhteyshenkilo uusiPaayhteyshenkilo = luoYhteyshenkilo("kayttaja");
		uusiPaayhteyshenkilo.setId(12L);
		when(asiakasRepository.findById(7L)).thenReturn(Optional.of(asiakas));
		when(yhteyshenkiloRepository.findById(12L)).thenReturn(Optional.of(uusiPaayhteyshenkilo));
		when(yhteyshenkiloRepository.findByAsiakasId(7L))
				.thenReturn(List.of(vanhaPaayhteyshenkilo, uusiPaayhteyshenkilo));

		String result = controller.muokkaaYhteyshenkilo(
				12L, "Uusi pääyhteyshenkilö", "Johtaja", "uusi@example.fi", "0401234567",
				7L, "ORGANISAATION_PAAYHTEYSHENKILO", session);

		assertEquals("redirect:/asiakas/7", result);
		assertEquals(false, vanhaPaayhteyshenkilo.getOrganisaationPaayhteyshenkilo());
		assertEquals(true, uusiPaayhteyshenkilo.getOrganisaationPaayhteyshenkilo());
		verify(yhteyshenkiloRepository).saveAll(anyList());
		verify(lokiRepository).save(any(Loki.class));
	}

	private Yhteyshenkilo luoYhteyshenkilo(String asiakasKayttaja) {
		Yhteyshenkilo yhteyshenkilo = new Yhteyshenkilo();
		yhteyshenkilo.setAsiakas(luoAsiakas(asiakasKayttaja));
		yhteyshenkilo.setNimi("Yhteyshenkilö");
		return yhteyshenkilo;
	}

	private Asiakas luoAsiakas(String asiakasKayttaja) {
		Kayttaja kayttaja = new Kayttaja();
		kayttaja.setKayttajatunnus(asiakasKayttaja);
		Asiakas asiakas = new Asiakas();
		asiakas.setId(7L);
		asiakas.setNimi("Asiakas");
		asiakas.setKayttaja(kayttaja);
		return asiakas;
	}
}
