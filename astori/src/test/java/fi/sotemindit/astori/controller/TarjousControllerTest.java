package fi.sotemindit.astori.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.Kayttaja;
import fi.sotemindit.astori.model.Tarjous;
import fi.sotemindit.astori.model.TuoteYksikko;
import fi.sotemindit.astori.repository.TarjousRepository;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class TarjousControllerTest {

	@Mock
	private TarjousRepository tarjousRepository;

	@Mock
	private HttpSession session;

	private TarjousController controller;

	@BeforeEach
	void setUp() {
		controller = new TarjousController();
		ReflectionTestUtils.setField(controller, "tarjousRepository", tarjousRepository);
		when(session.getAttribute("kirjautunutKayttaja")).thenReturn("admin");
	}

	@Test
	void acceptsOwnOfferAndReturnsToOfferDetails() {
		Tarjous tarjous = luoKayttajanTarjous();
		when(tarjousRepository.findById(12L)).thenReturn(Optional.of(tarjous));

		String result = controller.hyvaksyTarjous(12L, false, session);

		assertEquals("redirect:/tarjous/12", result);
		assertEquals(true, tarjous.isHyvaksytty());
		verify(tarjousRepository).save(tarjous);
	}

	@Test
	void acceptsOfferFromDashboardAndReturnsToDashboard() {
		Tarjous tarjous = luoKayttajanTarjous();
		when(tarjousRepository.findById(12L)).thenReturn(Optional.of(tarjous));

		String result = controller.hyvaksyTarjous(12L, true, session);

		assertEquals("redirect:/", result);
		assertEquals(true, tarjous.isHyvaksytty());
		verify(tarjousRepository).save(tarjous);
	}

	@Test
	void savesSelectedUnitOnOfferLine() {
		Tarjous tarjous = luoKayttajanTarjous();
		when(tarjousRepository.findById(12L)).thenReturn(Optional.of(tarjous));
		when(tarjousRepository.existsByTarjousNumeroAndIdNot("T-12", 12L)).thenReturn(false);

		String result = controller.tallennaMuokattuTarjous(
				12L,
				"T-12",
				"2026-12-31",
				null,
				List.of("Asiantuntijapalvelu"),
				List.of(BigDecimal.ONE),
				List.of(new BigDecimal("15")),
				List.of(TuoteYksikko.TUNTI),
				List.of(new BigDecimal("25.5")),
				session,
				new RedirectAttributesModelMap());

		assertEquals("redirect:/tarjous/12", result);
		assertEquals(TuoteYksikko.TUNTI, tarjous.getRivit().get(0).getYksikko());
		verify(tarjousRepository).save(tarjous);
	}

	private Tarjous luoKayttajanTarjous() {
		Kayttaja kayttaja = new Kayttaja();
		kayttaja.setKayttajatunnus("admin");
		Asiakas asiakas = new Asiakas();
		asiakas.setKayttaja(kayttaja);
		Tarjous tarjous = new Tarjous();
		tarjous.setAsiakas(asiakas);
		return tarjous;
	}
}
