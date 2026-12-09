package fi.sotemindit.astori.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import fi.sotemindit.astori.model.Asiakas;
import fi.sotemindit.astori.model.Kayttaja;
import fi.sotemindit.astori.model.Loki;
import fi.sotemindit.astori.model.Tehtava;
import fi.sotemindit.astori.repository.AsiakasRepository;
import fi.sotemindit.astori.repository.LokiRepository;
import fi.sotemindit.astori.repository.TehtavaRepository;
import jakarta.servlet.http.HttpSession;

@ExtendWith(MockitoExtension.class)
class TehtavaControllerTest {

	@Mock
	private TehtavaRepository tehtavaRepository;

	@Mock
	private AsiakasRepository asiakasRepository;

	@Mock
	private LokiRepository lokiRepository;

	@Mock
	private HttpSession session;

	@Mock
	private RedirectAttributes redirectAttributes;

	private TehtavaController controller;
	private Asiakas asiakas;

	@BeforeEach
	void setUp() {
		controller = new TehtavaController();
		ReflectionTestUtils.setField(controller, "tehtavaRepository", tehtavaRepository);
		ReflectionTestUtils.setField(controller, "asiakasRepository", asiakasRepository);
		ReflectionTestUtils.setField(controller, "lokiRepository", lokiRepository);

		when(session.getAttribute("kirjautunutKayttaja")).thenReturn("kayttaja");

		asiakas = new Asiakas();
		asiakas.setId(7L);
		asiakas.setNimi("Asiakas Oy");
		Kayttaja kayttaja = new Kayttaja();
		kayttaja.setKayttajatunnus("kayttaja");
		asiakas.setKayttaja(kayttaja);

		when(asiakasRepository.findById(7L)).thenReturn(Optional.of(asiakas));
		lenient().when(tehtavaRepository.save(any(Tehtava.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));
	}

	@Test
	void createsCustomerTaskWithDates() {
		String result = controller.lisaaTehtava(
				7L,
				"Ota yhteyttä",
				"Soita asiakkaalle asuntoasioista.",
				LocalDate.of(2026, 12, 2),
				LocalDate.of(2026, 12, 5),
				session,
				redirectAttributes);

		assertEquals("redirect:/asiakas/7", result);
		ArgumentCaptor<Tehtava> captor = ArgumentCaptor.forClass(Tehtava.class);
		verify(tehtavaRepository).save(captor.capture());
		assertEquals("Ota yhteyttä", captor.getValue().getOtsikko());
		assertEquals(LocalDate.of(2026, 12, 2), captor.getValue().getLuontipaivamaara());
		assertEquals(LocalDate.of(2026, 12, 5), captor.getValue().getMaarapaiva());
		assertEquals("kayttaja", captor.getValue().getLuojaKayttaja());
	}

	@Test
	void rejectsDueDateBeforeCreationDate() {
		String result = controller.lisaaTehtava(
				7L,
				"Ota yhteyttä",
				"Soita asiakkaalle.",
				LocalDate.of(2026, 12, 5),
				LocalDate.of(2026, 12, 2),
				session,
				redirectAttributes);

		assertEquals("redirect:/asiakas/7", result);
	}

	@Test
	void marksDashboardTaskCompleteLogsItAndReturnsToDashboard() {
		Tehtava tehtava = new Tehtava(
				"Soita asiakkaalle",
				"Sovi tapaaminen.",
				LocalDate.of(2026, 12, 1),
				LocalDate.of(2026, 12, 9),
				asiakas);
		tehtava.setId(3L);
		when(tehtavaRepository.findById(3L)).thenReturn(Optional.of(tehtava));

		String result = controller.muutaTehtavanTila(3L, 7L, true, "etusivu", session);

		assertEquals("redirect:/", result);
		assertEquals(true, tehtava.isValmis());
		verify(tehtavaRepository).save(tehtava);
		ArgumentCaptor<Loki> lokiCaptor = ArgumentCaptor.forClass(Loki.class);
		verify(lokiRepository, times(1)).save(lokiCaptor.capture());
		assertEquals("MUOKKAUS", lokiCaptor.getValue().getToiminto());
		assertEquals("Merkitty tehtävä 'Soita asiakkaalle' valmiiksi asiakkaalla (ID: 7).",
				lokiCaptor.getValue().getKuvaus());
	}
}
